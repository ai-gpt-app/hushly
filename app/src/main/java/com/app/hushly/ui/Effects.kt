package com.app.hushly.ui

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import android.graphics.drawable.Drawable
import android.view.View
import android.view.ViewGroup
import android.view.animation.LinearInterpolator
import android.widget.TextView

private val SPECTRUM = intArrayOf(
    0xFF2F6BFF.toInt(),
    0xFF7B5CF0.toInt(),
    0xFFE0679B.toInt(),
    0xFF2F6BFF.toInt(),
)

/** The page colour with two soft glows of light in the corners. */
internal class GlowBackground(private val base: Int) : Drawable() {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        canvas.drawColor(base)
        val width = bounds.width().toFloat()
        glow(canvas, 0f, 0f, width, SPECTRUM[0])
        glow(canvas, width, bounds.height() * 0.3f, width * 0.8f, SPECTRUM[2])
    }

    private fun glow(canvas: Canvas, x: Float, y: Float, radius: Float, colour: Int) {
        val faint = colour and 0x00FFFFFF or (GLOW_ALPHA shl 24)
        paint.shader = RadialGradient(x, y, radius, faint, 0, Shader.TileMode.CLAMP)
        canvas.drawCircle(x, y, radius, paint)
    }

    override fun setAlpha(alpha: Int) = Unit

    override fun setColorFilter(filter: ColorFilter?) = Unit

    @Deprecated("Required by Drawable")
    override fun getOpacity(): Int = PixelFormat.OPAQUE

    private companion object {
        const val GLOW_ALPHA = 0x40
    }
}

/** A ring of colour that turns slowly while [isActive]. */
internal class OrbView(context: Context, private val isActive: Boolean) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val turn = Matrix()
    private val animator = ValueAnimator.ofFloat(0f, FULL_TURN).apply {
        duration = TURN_MILLIS
        repeatCount = ValueAnimator.INFINITE
        interpolator = LinearInterpolator()
        addUpdateListener { invalidate() }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (isActive) animator.start()
    }

    override fun onDetachedFromWindow() {
        animator.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        val centre = width / 2f
        val middle = height / 2f
        val radius = minOf(centre, middle) * 0.7f
        val shader = SweepGradient(centre, middle, SPECTRUM, null)
        turn.setRotate(animator.animatedValue as Float, centre, middle)
        shader.setLocalMatrix(turn)
        paint.shader = shader
        paint.alpha = if (isActive) HALO_ALPHA else 0
        paint.strokeWidth = radius * 0.5f
        canvas.drawCircle(centre, middle, radius, paint)
        paint.alpha = if (isActive) OPAQUE else IDLE_ALPHA
        paint.strokeWidth = radius * 0.2f
        canvas.drawCircle(centre, middle, radius, paint)
    }

    private companion object {
        const val FULL_TURN = 360f
        const val TURN_MILLIS = 8_000L
        const val HALO_ALPHA = 60
        const val IDLE_ALPHA = 80
        const val OPAQUE = 255
    }
}

/** Paints the letters with the app's colours. */
internal fun TextView.colourful() {
    val width = paint.measureText(text.toString())
    paint.shader = LinearGradient(0f, 0f, width, 0f, SPECTRUM, null, Shader.TileMode.CLAMP)
}

/** Lets the parts of a screen rise into place one after another. */
internal fun ViewGroup.riseIn() {
    for (index in 0 until childCount) {
        val child = getChildAt(index)
        child.alpha = 0f
        child.translationY = child.dp(24).toFloat()
        child.animate().alpha(1f).translationY(0f)
            .setStartDelay(index * 60L).setDuration(350L).start()
    }
}
