package com.app.hushly.ui.check

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import com.app.hushly.config.Config
import com.app.hushly.detection.Box
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.Point

/** TEMPORARY. Draws the upright camera picture with the detection boxes on top of it. */
@Suppress("ViewConstructor")
internal class DetectionOverlayView(context: Context) : View(context) {

    private var snapshot: CheckSnapshot? = null
    private val bitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val facePaint = strokePaint(Color.GREEN)
    private val candidatePaint = strokePaint(Color.YELLOW)
    private val eyePaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.FILL
    }

    /** Shows [next] instead of the picture shown before. Call it on the main thread. */
    fun show(next: CheckSnapshot) {
        snapshot = next
        invalidate()
    }

    /** Removes the picture, so no face stays in memory while the screen is not in front. */
    fun clear() {
        snapshot = null
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val current = snapshot ?: return
        val scale = minOf(
            width.toFloat() / current.bitmap.width,
            height.toFloat() / current.bitmap.height,
        )
        canvas.save()
        canvas.translate(
            (width - current.bitmap.width * scale) * Config.HALF,
            (height - current.bitmap.height * scale) * Config.HALF,
        )
        canvas.scale(scale, scale)
        drawSnapshot(canvas, current, 1f / scale)
        canvas.restore()
    }

    private fun drawSnapshot(canvas: Canvas, current: CheckSnapshot, pixel: Float) {
        canvas.drawBitmap(current.bitmap, 0f, 0f, bitmapPaint)
        drawBoxes(canvas, current.candidates, pixel)
        current.location?.let { drawLocation(canvas, it, pixel) }
    }

    private fun drawBoxes(canvas: Canvas, boxes: List<Box>, pixel: Float) {
        candidatePaint.strokeWidth = STROKE_WIDTH * pixel
        boxes.forEach { canvas.drawRect(it.left, it.top, it.right, it.bottom, candidatePaint) }
    }

    private fun drawLocation(canvas: Canvas, location: FaceLocation, pixel: Float) {
        facePaint.strokeWidth = STROKE_WIDTH * pixel
        val left = location.left.toFloat()
        val top = location.top.toFloat()
        canvas.drawRect(left, top, left + location.width, top + location.height, facePaint)
        location.eyes?.let {
            drawEye(canvas, it.left, pixel)
            drawEye(canvas, it.right, pixel)
        }
    }

    private fun drawEye(canvas: Canvas, point: Point, pixel: Float) {
        canvas.drawCircle(point.x, point.y, EYE_RADIUS * pixel, eyePaint)
    }

    private fun strokePaint(colour: Int) = Paint().apply {
        color = colour
        style = Paint.Style.STROKE
    }

    private companion object {
        /** Line width and dot radius, in screen pixels. */
        const val STROKE_WIDTH = 3f
        const val EYE_RADIUS = 5f
    }
}