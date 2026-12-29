package com.app.hushly.ui

import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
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
import com.app.hushly.enrollment.ManualScan
import com.app.hushly.enrollment.PoseGuide
import com.app.hushly.enrollment.PoseHint
import com.app.hushly.preprocessing.GrayImageRotator
import com.app.hushly.recognition.RejectReason
import com.app.hushly.storage.result.StorageResult
import java.io.ByteArrayOutputStream

/**
 * Scans the child named in the intent. The child follows a star, and the parent taps to take
 * each picture, removes poor ones by tapping them, and saves.
 */
@SuppressLint("SetTextI18n")
internal class EnrollActivity : Activity() {

    private val container by lazy { (application as HushlyApplication).container }
    private val name by lazy { intent.getStringExtra(MainActivity.EXTRA_NAME).orEmpty() }
    private val scan: ManualScan by lazy { container.scan(name) }
    private val mainHandler = Handler(Looper.getMainLooper())
    private val preview by lazy { ImageView(this).apply { scaleX = -1f } }
    private val star by lazy { label("\u2B50", STAR_SIZE) }
    private val status: TextView by lazy { label("Tap Start when your child is ready") }
    private val taken by lazy { LinearLayout(this) }
    private val main by lazy { button("Start the game") { onMainButton() } }
    private val save by lazy { button("Save") { saveChild() } }
    private var source: FrameSource? = null
    private var isPlaying = false

    @Volatile
    private var isCaptureWanted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(createLayout())
        showPictures()
    }

    override fun onResume() {
        super.onResume()
        val camera = container.frameSource(PREVIEW_INTERVAL_MILLIS)
        source = camera
        camera.start(listener)
    }

    override fun onPause() {
        super.onPause()
        source?.stop()
        source = null
        isCaptureWanted = false
        mainHandler.removeCallbacksAndMessages(null)
    }

    private val listener = object : CameraListener {
        override fun onFrame(frame: CameraFrame) {
            val picture = toBitmap(frame)
            mainHandler.post { preview.setImageBitmap(picture) }
            if (!isCaptureWanted) return
            isCaptureWanted = false
            val problem = scan.capture(frame, compress(picture)) { portrait ->
                compress(portrait.toBitmap())
            }
            mainHandler.post { onCaptured(problem) }
        }

        override fun onError(error: CameraError) {
            mainHandler.post { status.text = "The camera cannot be used: $error" }
        }
    }

    private fun createLayout(): View {
        val page = column()
        page.setPadding(page.dp(16), page.dp(8), page.dp(16), page.dp(8))
        page.setBackgroundColor(Palette(this).page)
        page.keepClearOfSystemBars()
        page.addView(label("Scanning $name", 22f))
        val stage = FrameLayout(this)
        stage.addView(preview)
        star.visibility = View.GONE
        stage.addView(star, starPlace(PoseHint.Straight))
        page.addView(stage, LinearLayout.LayoutParams(FILL, 0, 1f))
        page.add(status)
        page.addView(HorizontalScrollView(this).apply { addView(taken) })
        page.add(main)
        page.add(save)
        return page
    }

    private fun onMainButton() {
        if (!isPlaying) {
            isPlaying = true
            main.text = "Take picture"
            star.visibility = View.VISIBLE
            pulse(star)
            showStep()
        } else {
            isCaptureWanted = true
        }
    }

    private fun onCaptured(problem: RejectReason?) {
        if (problem != null) {
            status.text = ScanText.advice(problem)
            return
        }
        showPictures()
        showStep()
    }

    /** Moves the star to the next place and says what the child should do. */
    private fun showStep() {
        val count = scan.pictures.size
        val hint = PoseGuide.hintFor(count)
        star.layoutParams = starPlace(hint)
        status.text = "${ScanText.pose(hint)}\n$count stars collected. " +
            "Tap a picture to remove it."
    }

    private fun showPictures() {
        val pictures = scan.pictures
        taken.removeAllViews()
        pictures.forEachIndexed { index, bytes ->
            taken.addView(thumbnail(bytes, index), taken.dp(THUMB_DP), taken.dp(THUMB_DP))
        }
        save.isEnabled = pictures.size >= Config.MIN_SCAN_SAMPLES
        save.alpha = if (save.isEnabled) 1f else DISABLED_ALPHA
        save.text = "Save (${pictures.size} of at least ${Config.MIN_SCAN_SAMPLES})"
    }

    private fun thumbnail(bytes: ByteArray, index: Int) = ImageView(this).apply {
        setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
        contentDescription = "Remove picture ${index + 1}"
        setOnClickListener {
            scan.remove(index)
            showPictures()
        }
    }

    private fun saveChild() {
        val isSaved = scan.save() is StorageResult.Success &&
            container.pictures.save(name, scan.pictures) is StorageResult.Success
        if (!isSaved) {
            status.text = "Could not save"
            return
        }
        Toast.makeText(this, "$name enrolled", Toast.LENGTH_LONG).show()
        finish()
    }

    private fun starPlace(hint: PoseHint): FrameLayout.LayoutParams {
        val place = when (hint) {
            PoseHint.Straight -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
            PoseHint.TurnLeft -> Gravity.CENTER_VERTICAL or Gravity.START
            PoseHint.TurnRight -> Gravity.CENTER_VERTICAL or Gravity.END
            PoseHint.LookUp -> Gravity.TOP or Gravity.END
            PoseHint.LookDown -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        }
        val wrap = FrameLayout.LayoutParams.WRAP_CONTENT
        return FrameLayout.LayoutParams(wrap, wrap, place)
    }

    /** A slow, gentle swelling that draws the child's eye. */
    private fun pulse(view: View) {
        val wide = PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, PULSE_SCALE)
        val tall = PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, PULSE_SCALE)
        ObjectAnimator.ofPropertyValuesHolder(view, wide, tall).apply {
            duration = PULSE_MILLIS
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            start()
        }
    }

    private fun toBitmap(frame: CameraFrame): Bitmap {
        val image = GrayImageRotator.rotate(frame.image, frame.uprightRotationDegrees)
        val pixels = GrayArgbConverter.toOpaqueGray(image, image.width)
        return Bitmap.createBitmap(pixels, image.width, image.height, Bitmap.Config.ARGB_8888)
    }

    private fun compress(frame: Bitmap): ByteArray {
        val height = frame.height * Config.PICTURE_WIDTH / frame.width
        val small = Bitmap.createScaledBitmap(frame, Config.PICTURE_WIDTH, height, true)
        val output = ByteArrayOutputStream()
        small.compress(Bitmap.CompressFormat.JPEG, Config.PICTURE_QUALITY, output)
        return output.toByteArray()
    }

    private companion object {
        const val FILL = LinearLayout.LayoutParams.MATCH_PARENT
        const val PREVIEW_INTERVAL_MILLIS = 100L
        const val STAR_SIZE = 56f
        const val THUMB_DP = 64
        const val PULSE_SCALE = 1.3f
        const val PULSE_MILLIS = 900L
        const val DISABLED_ALPHA = 0.4f
    }
}
