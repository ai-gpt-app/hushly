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
    private var streak = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val page = column()
        page.add(title("Test recognition"))
        page.add(label("Try your child, then other people. The picture is what gets compared."))
        page.addView(picture, picture.dp(PICTURE_DP), picture.dp(PICTURE_DP))
        page.add(result)
        showScreen(page)
    }

    override fun onResume() {
        super.onResume()
        val camera = container.frameSource(Config.FRAME_INTERVAL_MILLIS)
        source = camera
        camera.start(listener(container.recognitionProbe()))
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
        streak = if (seen.isChild) streak + 1 else 0
        picture.setImageBitmap(seen.face?.let { face ->
            val pixels = GrayArgbConverter.toOpaqueGray(face, face.width)
            Bitmap.createBitmap(pixels, face.width, face.height, Bitmap.Config.ARGB_8888)
        })
        result.text = "${seen.text}\n\nMatches in a row: $streak " +
            "(${Config.REQUIRED_CONSECUTIVE_FRAMES} would break the screen)"
    }

    private companion object {
        const val PICTURE_DP = 220
    }
}
