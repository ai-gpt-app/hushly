package com.app.hushly.ui.check

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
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

    @Volatile
    private var session: EnrollmentSession? = null

    init {
        orientation = VERTICAL
        enrollButton.text = ENROLL
        enrollButton.setOnClickListener { toggle() }
        addView(status)
        addView(enrollButton)
        addView(deleteButton())
    }

    /** Called on the camera thread. */
    fun onFrame(frame: CameraFrame) {
        session?.onFrame(frame)
    }

    fun cancel() {
        val current = session ?: return
        current.cancel()
        show(current.state)
        session = null
    }

    private fun toggle() {
        if (session?.state is EnrollmentState.Collecting) cancel() else start()
    }

    private fun start() {
        val next = objects.enrollment { state -> mainHandler.post { show(state) } }
        session = next
        show(next.state)
    }

    private fun show(state: EnrollmentState) {
        status.text = EnrollmentText.of(state)
        val isCollecting = state is EnrollmentState.Collecting
        enrollButton.text = if (isCollecting) CANCEL else ENROLL
    }

    private fun deleteButton() = Button(context).apply {
        text = DELETE
        setOnClickListener { delete() }
    }

    private fun delete() {
        cancel()
        val isDeleted = objects.repository.deleteAll() is StorageResult.Success
        status.text = if (isDeleted) "Face data deleted" else "Could not delete face data"
    }

    private companion object {
        const val ENROLL = "Enroll child"
        const val CANCEL = "Cancel enrollment"
        const val DELETE = "Delete face data"
    }
}
