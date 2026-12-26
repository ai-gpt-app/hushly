package com.app.hushly.ui.check

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.app.hushly.camera.CameraFrame
import com.app.hushly.enrollment.EnrollmentSession
import com.app.hushly.enrollment.EnrollmentState
import com.app.hushly.storage.result.StorageResult

/** TEMPORARY. The enroll and delete buttons and the enrollment status. */
@SuppressLint("ViewConstructor", "SetTextI18n")
internal class EnrollmentPanel(
    context: Context,
    private val objects: CheckObjects,
) : LinearLayout(context) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val status = TextView(context)
    private val enrollButton = Button(context)

    private val deleteButton = Button(context)

    @Volatile
    private var session: EnrollmentSession? = null

    init {
        orientation = VERTICAL
        status.setTextColor(Color.WHITE)
        status.textSize = STATUS_TEXT_SIZE
        enrollButton.text = ENROLL
        enrollButton.setOnClickListener { toggle() }
        deleteButton.text = DELETE
        deleteButton.setOnClickListener { confirmDelete() }
        addView(status)
        addView(enrollButton)
        addView(deleteButton)
        showStored()
    }

    /** Called on the camera thread. */
    fun onFrame(frame: CameraFrame) {
        session?.onFrame(frame)
    }

    fun cancel() {
        val current = session ?: return
        if (current.state !is EnrollmentState.Collecting) return
        current.cancel()
        show(current.state)
        session = null
    }

    private fun toggle() {
        if (session?.state is EnrollmentState.Collecting) cancel() else start()
    }

    private fun start() {
        var created: EnrollmentSession? = null
        created = objects.enrollment { state ->
            mainHandler.post { if (session === created) show(state) }
        }
        session = created
        show(created.state)
    }

    private fun show(state: EnrollmentState) {
        status.text = EnrollmentText.of(state)
        val isCollecting = state is EnrollmentState.Collecting
        enrollButton.text = if (isCollecting) CANCEL else ENROLL
        if (state is EnrollmentState.Saved) {
            Toast.makeText(context, "Child enrolled", Toast.LENGTH_LONG).show()
            showStored()
        }
    }

    private fun showStored() {
        val loaded = objects.repository.load()
        deleteButton.isEnabled = loaded != StorageResult.NotFound
        status.text = when (loaded) {
            is StorageResult.Success -> "Child enrolled: ${loaded.value.samples.size} face samples"
            StorageResult.NotFound -> "No child enrolled yet"
            StorageResult.Failure -> "Saved face data cannot be read. Delete it and enroll again."
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(context)
            .setMessage("Delete the child's face data?")
            .setPositiveButton("Delete") { _, _ -> delete() }
            .setNegativeButton("Keep", null)
            .show()
    }

    private fun delete() {
        cancel()
        val isDeleted = objects.repository.deleteAll() is StorageResult.Success
        val message = if (isDeleted) "Face data deleted" else "Could not delete face data"
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        showStored()
    }

    private companion object {
        const val ENROLL = "Enroll child"
        const val CANCEL = "Cancel enrollment"
        const val DELETE = "Delete face data"
        const val STATUS_TEXT_SIZE = 20f
    }
}
