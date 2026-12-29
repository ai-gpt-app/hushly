package com.app.hushly.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import com.app.hushly.HushlyApplication
import com.app.hushly.camera.CameraError
import com.app.hushly.camera.CameraFrame
import com.app.hushly.camera.CameraListener
import com.app.hushly.camera.FrameSource
import com.app.hushly.config.Config
import com.app.hushly.detection.GrayArgbConverter
import com.app.hushly.inference.FaceCheck
import com.app.hushly.matching.MatchResult
import com.app.hushly.matching.MatchWindowTracker
import com.app.hushly.monitoring.Probe
import com.app.hushly.monitoring.RecognitionProbe

/** Lets the parent check who is matched, without ever showing the broken screen. */
@SuppressLint("SetTextI18n")
internal class TestActivity : Activity() {

    private val container by lazy { (application as HushlyApplication).container }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val picture by lazy { ImageView(this) }
    private val result: TextView by lazy { label("Look at the phone", 18f) }
    private var source: FrameSource? = null

    @Volatile
    private var isCheckWanted = false
    private val recent = MatchWindowTracker()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val page = column()
        page.add(title("Test recognition"))
        page.add(label("Try your child, then other people. The picture is what gets compared."))
        page.addView(picture, picture.dp(PICTURE_DP), picture.dp(PICTURE_DP))
        page.add(result)
        page.add(
            button("Try new face finder") {
                isCheckWanted = true
                result.text = "Working. This takes a few seconds."
            },
        )
        showScreen(page)
    }

    override fun onResume() {
        super.onResume()
        val camera = container.frameSource(Config.FRAME_INTERVAL_MILLIS)
        source = camera
        camera.start(listener(container.recognitionProbe()))
    }

    /** Runs on the camera thread. Shows the next colour frame as the new models see it. */
    private fun checkNewModels(frame: CameraFrame) {
        val colour = frame.colour ?: return
        isCheckWanted = false
        val outcome = FaceCheck(read(DETECTOR), read(ENCODER)).use {
            it.check(colour.rotated(frame.uprightRotationDegrees))
        }
        mainHandler.post { showCheck(outcome) }
    }

    private fun showCheck(outcome: FaceCheck.Result) {
        source?.stop()
        source = null
        mainHandler.removeCallbacksAndMessages(null)
        picture.setImageBitmap(outcome.face?.let { face ->
            val pixels = IntArray(face.pixels.size) { face.pixels[it] or Color.BLACK }
            Bitmap.createBitmap(pixels, face.width, face.height, Bitmap.Config.ARGB_8888)
        })
        result.text = outcome.text
    }

    private fun read(model: String): ByteArray = assets.open(model).use { it.readBytes() }

    override fun onPause() {
        super.onPause()
        source?.stop()
        source = null
        mainHandler.removeCallbacksAndMessages(null)
    }

    private fun listener(probe: RecognitionProbe) = object : CameraListener {
        override fun onFrame(frame: CameraFrame) {
            if (isCheckWanted) return checkNewModels(frame)
            val seen = probe.probe(frame)
            mainHandler.post { show(seen) }
        }

        override fun onError(error: CameraError) {
            mainHandler.post { result.text = "The camera cannot be used: $error" }
        }
    }

    private fun show(seen: Probe) {
        val isConfirmed =
            recent.record(if (seen.isChild) MatchResult.Child else MatchResult.Unknown)
        picture.setImageBitmap(seen.face?.let { face ->
            val pixels = GrayArgbConverter.toOpaqueGray(face, face.width)
            Bitmap.createBitmap(pixels, face.width, face.height, Bitmap.Config.ARGB_8888)
        })
        val outcome = if (isConfirmed) "The screen would break now" else
            "${Config.REQUIRED_MATCHING_FRAMES} are needed to break the screen"
        result.text = "${seen.text}\n\nMatches in the last ${Config.MATCH_WINDOW_FRAMES} " +
            "frames: ${recent.matchCount}\n$outcome"
    }

    private companion object {
        const val PICTURE_DP = 220
        const val DETECTOR = "model/face_detection_yunet_2023mar.onnx"
        const val ENCODER = "model/face_recognition_sface_2021dec.onnx"
    }
}
