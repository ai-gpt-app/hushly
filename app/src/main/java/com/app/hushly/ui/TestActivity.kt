package com.app.hushly.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Bitmap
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
import com.app.hushly.inference.SpeedTest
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
    private val recent = MatchWindowTracker()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val page = column()
        page.add(title("Test recognition"))
        page.add(label("Try your child, then other people. The picture is what gets compared."))
        page.addView(picture, picture.dp(PICTURE_DP), picture.dp(PICTURE_DP))
        page.add(result)
        page.add(button("Time SFace") { timeModel() })
        showScreen(page)
    }

    override fun onResume() {
        super.onResume()
        val camera = container.frameSource(Config.FRAME_INTERVAL_MILLIS)
        source = camera
        camera.start(listener(container.recognitionProbe()))
    }

    /** The camera stops first, so that it does not slow the measurement. */
    private fun timeModel() {
        source?.stop()
        source = null
        mainHandler.removeCallbacksAndMessages(null)
        result.text = "Timing SFace. This can take a minute."
        Thread {
            val report = SpeedTest.run(assets.open(MODEL).use { it.readBytes() })
            runOnUiThread { result.text = report }
        }.start()
    }

    override fun onPause() {
        super.onPause()
        source?.stop()
        source = null
        mainHandler.removeCallbacksAndMessages(null)
    }

    private fun listener(probe: RecognitionProbe) = object : CameraListener {
        override fun onFrame(frame: CameraFrame) {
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
        const val MODEL = "model/face_recognition_sface_2021dec.onnx"
    }
}
