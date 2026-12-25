package com.app.hushly.ui.check

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.app.hushly.camera.CameraError
import com.app.hushly.camera.CameraFrame
import com.app.hushly.camera.CameraListener
import com.app.hushly.camera.FrameSource
import com.app.hushly.config.Config

/** TEMPORARY. Shows what detection and matching see. Never part of the real app. */
@SuppressLint("SetTextI18n")
internal class DetectionCheckActivity : Activity() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val objects by lazy { CheckObjects(this) }
    private val pictureView by lazy { DetectionOverlayView(this) }
    private val infoText by lazy { TextView(this).apply { setTextColor(Color.WHITE) } }
    private val panel by lazy { EnrollmentPanel(this, objects) }
    private val source: FrameSource by lazy { objects.frameSource() }
    private var isCameraOn = false
    private var hasAskedForPermission = false

    @Volatile
    private var extraTurnDegrees = 0

    private val frameListener = object : CameraListener {
        override fun onFrame(frame: CameraFrame) {
            val turned = withExtraTurn(frame)
            panel.onFrame(turned)
            val snapshot = objects.snapshots.build(turned)
            mainHandler.post { showSnapshot(snapshot) }
        }

        override fun onError(error: CameraError) {
            mainHandler.post { showError(error) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(buildLayout())
    }

    override fun onResume() {
        super.onResume()
        if (checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else {
            askForPermission()
        }
    }

    override fun onPause() {
        super.onPause()
        source.stop()
        isCameraOn = false
        panel.cancel()
        mainHandler.removeCallbacksAndMessages(null)
        pictureView.clear()
    }

    private fun startCamera() {
        if (isCameraOn) return
        isCameraOn = true
        infoText.text = WAITING
        source.start(frameListener)
    }

    private fun askForPermission() {
        if (hasAskedForPermission) {
            infoText.text = DENIED
            return
        }
        hasAskedForPermission = true
        infoText.text = RATIONALE
        requestPermissions(arrayOf(Manifest.permission.CAMERA), REQUEST_CAMERA)
    }

    private fun withExtraTurn(frame: CameraFrame): CameraFrame = CameraFrame(
        frame.image,
        (frame.uprightRotationDegrees + extraTurnDegrees) % Config.FULL_TURN_DEGREES,
        frame.sensorSize,
        frame.hasUsableHardwareDetection,
        frame.hardwareFaces,
    )

    private fun cycleExtraTurn() {
        extraTurnDegrees =
            (extraTurnDegrees + Config.QUARTER_TURN_DEGREES) % Config.FULL_TURN_DEGREES
    }

    private fun showSnapshot(snapshot: CheckSnapshot) {
        if (!isCameraOn) return
        pictureView.show(snapshot)
        infoText.text = snapshot.lines.joinToString("\n")
    }

    private fun showError(error: CameraError) {
        isCameraOn = false
        panel.cancel()
        infoText.text = "Camera error: $error"
    }

    private fun buildLayout(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        fitsSystemWindows = true
        setBackgroundColor(Color.BLACK)
        pictureView.setOnClickListener { cycleExtraTurn() }
        addView(pictureView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        addView(infoText)
        addView(panel)
    }

    private companion object {
        const val REQUEST_CAMERA = 1
        const val RATIONALE = "The camera is used only while this screen is open. " +
            "Enrollment stores encrypted face numbers on this phone, never photos."
        const val DENIED = "Camera permission is denied. Allow it in the app settings."
        const val WAITING = "Waiting for the first frame..."
    }
}
