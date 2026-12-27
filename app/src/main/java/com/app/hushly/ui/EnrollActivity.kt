package com.app.hushly.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.app.hushly.HushlyApplication
import com.app.hushly.camera.CameraError
import com.app.hushly.camera.CameraFrame
import com.app.hushly.camera.CameraListener
import com.app.hushly.camera.FrameSource
import com.app.hushly.config.Config
import com.app.hushly.detection.GrayArgbConverter
import com.app.hushly.enrollment.EnrollmentSession
import com.app.hushly.enrollment.EnrollmentState
import com.app.hushly.preprocessing.GrayImageRotator
import java.io.ByteArrayOutputStream

/** Enrolls the child named in the intent, with a mirrored preview. */
internal class EnrollActivity : Activity() {

    private val container by lazy { (application as HushlyApplication).container }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val picture by lazy { ImageView(this).apply { scaleX = -1f } }
    private val status: TextView by lazy { label("Starting the camera") }
    private var source: FrameSource? = null
    private val kept = mutableListOf<ByteArray>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.keepClearOfSystemBars()
        val name = intent.getStringExtra(MainActivity.EXTRA_NAME).orEmpty()
        layout.addView(title("Scanning $name"))
        layout.addView(status)
        layout.addView(picture, LinearLayout.LayoutParams(FILL, 0, 1f))
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        val name = intent.getStringExtra(MainActivity.EXTRA_NAME) ?: return finish()
        val session = container.enrollment(name) { state -> mainHandler.post { show(state) } }
        kept.clear()
        val camera = container.frameSource(0L)
        source = camera
        camera.start(listener(session))
    }

    override fun onPause() {
        super.onPause()
        source?.stop()
        source = null
        mainHandler.removeCallbacksAndMessages(null)
    }

    private fun listener(session: EnrollmentSession) = object : CameraListener {
        override fun onFrame(frame: CameraFrame) {
            val before = accepted(session.state)
            session.onFrame(frame)
            val preview = preview(frame)
            keepIfAccepted(before, session.state, preview)
            mainHandler.post { picture.setImageBitmap(preview) }
        }

        override fun onError(error: CameraError) {
            mainHandler.post { showError(error) }
        }
    }

    private fun accepted(state: EnrollmentState): Int = when (state) {
        is EnrollmentState.Collecting -> state.accepted
        is EnrollmentState.Saved -> Int.MAX_VALUE
        else -> -1
    }

    /** Keeps a small copy of each accepted frame, and stores them once the child is saved. */
    private fun keepIfAccepted(before: Int, state: EnrollmentState, frame: Bitmap) {
        if (accepted(state) <= before) return
        kept.add(compress(frame))
        val name = intent.getStringExtra(MainActivity.EXTRA_NAME) ?: return
        if (state is EnrollmentState.Saved) container.pictures.save(name, kept)
    }

    private fun compress(frame: Bitmap): ByteArray {
        val height = frame.height * Config.PICTURE_WIDTH / frame.width
        val small = Bitmap.createScaledBitmap(frame, Config.PICTURE_WIDTH, height, true)
        val output = ByteArrayOutputStream()
        small.compress(Bitmap.CompressFormat.JPEG, Config.PICTURE_QUALITY, output)
        return output.toByteArray()
    }

    private fun preview(frame: CameraFrame): Bitmap {
        val image = GrayImageRotator.rotate(frame.image, frame.uprightRotationDegrees)
        val pixels = GrayArgbConverter.toOpaqueGray(image, image.width)
        return Bitmap.createBitmap(pixels, image.width, image.height, Bitmap.Config.ARGB_8888)
    }

    @SuppressLint("SetTextI18n")
    private fun showError(error: CameraError) {
        status.text = "The camera cannot be used: $error"
    }

    private fun show(state: EnrollmentState) {
        status.text = EnrollmentText.of(state)
        if (state is EnrollmentState.Saved) {
            val name = intent.getStringExtra(MainActivity.EXTRA_NAME)
            Toast.makeText(this, "$name enrolled", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private companion object {
        const val FILL = LinearLayout.LayoutParams.MATCH_PARENT
    }
}
