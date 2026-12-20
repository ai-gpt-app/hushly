package com.app.hushly.ui.check

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.app.hushly.camera.Camera2FrameSource
import com.app.hushly.camera.CameraError
import com.app.hushly.camera.CameraFrame
import com.app.hushly.camera.CameraListener
import com.app.hushly.camera.CameraLookup
import com.app.hushly.camera.DisplayManagerRotationProvider
import com.app.hushly.camera.FrameSource
import com.app.hushly.camera.FrontCameraLocator
import com.app.hushly.camera.UprightRotation
import com.app.hushly.clock.AndroidClock
import com.app.hushly.config.Config
import com.app.hushly.detection.AndroidFaceFinder
import com.app.hushly.detection.CapabilityFaceDetector
import com.app.hushly.detection.HardwareFaceDetector
import com.app.hushly.detection.PlatformFaceDetector
import com.app.hushly.logger.NoOpLogger

/**
 * TEMPORARY screen for checking face detection by eye. It builds its own objects, which the
 * real app will not do. The camera runs only between onResume and onPause. When no face is
 * detected it tries all four quarter turns and keeps the best one, and tapping the picture adds
 * another quarter turn by hand.
 */
internal class DetectionCheckActivity : Activity() {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val pictureView by lazy { DetectionOverlayView(this) }
    private val infoText by lazy { createInfoText() }
    private val rotation by lazy { DisplayManagerRotationProvider(displayManager()) }
    private val source: FrameSource by lazy { createSource() }
    private val finder by lazy { AndroidFaceFinder(NoOpLogger) }
    private val snapshots by lazy { CheckSnapshotBuilder(createDetector(), finder) }
    private var cameraFacts = ""
    @Volatile
    private var lastHint = 0
    private var sensorOrientation = 0
    private var isCameraOn = false
    private var hasAskedForPermission = false

    @Volatile
    private var extraTurnDegrees = 0

    @Volatile
    private var probeLine = "Auto-check: waiting for a face"

    private val frameListener = object : CameraListener {
        override fun onFrame(frame: CameraFrame) {
            lastHint = frame.uprightRotationDegrees
            val snapshot = snapshots.build(withExtraTurn(frame))
            if (snapshot.location == null) adjustExtraTurn(frame)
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
        mainHandler.removeCallbacksAndMessages(null)
        pictureView.clear()
    }

    private fun startCamera() {
        if (isCameraOn) return
        isCameraOn = true
        cameraFacts = describeCamera()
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

    /** Looks for the turn that finds a face, using the formula's own answer as the baseline. */
    private fun adjustExtraTurn(frame: CameraFrame) {
        val best = snapshots.probeRotation(frame)
        if (best == null) {
            probeLine = "Auto-check: no face found at any turn (too far, covered or too dark?)"
            return
        }
        extraTurnDegrees = (best - frame.uprightRotationDegrees).mod(Config.FULL_TURN_DEGREES)
        probeLine = "Auto-check: face found at $best degrees. The formula said " +
                "${frame.uprightRotationDegrees}, so the extra turn is $extraTurnDegrees"
    }

    private fun showSnapshot(snapshot: CheckSnapshot) {
        if (!isCameraOn) return
        pictureView.show(snapshot)
        val formulaNow = UprightRotation.degrees(
            sensorOrientation,
            rotation.degrees(),
            isFrontFacing = true,
        )
        val lines = snapshot.lines + cameraFacts +
            "Display rotation now: ${rotation.degrees()}" +
            "Hint given by the camera code: $lastHint" +
            "Formula run here, now: $formulaNow" +
            "Extra turn applied: $extraTurnDegrees (tap the picture to add 90)" +
            probeLine
        infoText.text = lines.joinToString("\n")
    }

    private fun showError(error: CameraError) {
        isCameraOn = false
        infoText.text = "Camera error: $error"
    }

    private fun describeCamera(): String {
        val manager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val lookup = FrontCameraLocator(manager, NoOpLogger).locate()
        val camera = (lookup as? CameraLookup.Found)?.camera ?: return "Camera lookup: $lookup"
        sensorOrientation = camera.sensorOrientationDegrees
        return "Sensor orientation: ${camera.sensorOrientationDegrees}\n" +
                "Output ${camera.outputSize.width}x${camera.outputSize.height}, " +
                "sensor area ${camera.sensorArea.width}x${camera.sensorArea.height}\n" +
                "Face detect mode: ${camera.faceDetectMode}, " +
                "hardware usable: ${camera.hasUsableHardwareDetection}"
    }

    private fun cycleExtraTurn() {
        extraTurnDegrees = (extraTurnDegrees + Config.QUARTER_TURN_DEGREES) % Config.FULL_TURN_DEGREES
    }

    private fun buildLayout(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        fitsSystemWindows = true
        setBackgroundColor(Color.BLACK)
        pictureView.setOnClickListener { cycleExtraTurn() }
        addView(pictureView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        addView(
            infoText,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            ),
        )
    }

    private fun createInfoText() = TextView(this).apply {
        setTextColor(Color.WHITE)
        val padding = (PADDING_DP * resources.displayMetrics.density).toInt()
        setPadding(padding, padding, padding, padding)
        text = INTRO
    }

    private fun displayManager() = getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    private fun createSource(): FrameSource {
        val manager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        return Camera2FrameSource(
            manager,
            FrontCameraLocator(manager, NoOpLogger),
            rotation,
            AndroidClock,
            NoOpLogger,
            frameIntervalMillis = 0L,
        )
    }

    private fun createDetector() = CapabilityFaceDetector(
        HardwareFaceDetector(),
        PlatformFaceDetector(finder),
    )

    private companion object {
        const val REQUEST_CAMERA = 1
        const val PADDING_DP = 8
        const val INTRO = "Hold the phone upright and look at the camera. " +
                "The picture is NOT mirrored like a selfie view."
        const val RATIONALE = "The camera is used only while this screen is open. " +
                "Nothing is saved or sent."
        const val DENIED = "Camera permission is denied. Allow it in the app settings."
        const val WAITING = "Waiting for the first frame..."
    }
}