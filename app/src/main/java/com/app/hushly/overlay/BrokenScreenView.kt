package com.app.hushly.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

/**
 * A black screen with cracks. It takes every touch and shows no reaction. [onTap] receives the
 * corner touched, if any, and the event time. [onEmergency] is the emergency button.
 */
@SuppressLint("ViewConstructor", "ClickableViewAccessibility")
internal class BrokenScreenView(
    context: Context,
    private val onTap: (ScreenCorner?, Long) -> Unit,
    private val onEmergency: () -> Unit,
) : View(context) {

    private val crackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.LTGRAY }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GRAY
        textAlign = Paint.Align.CENTER
    }
    private val emergencyArea = RectF()

    override fun onSizeChanged(width: Int, height: Int, oldWidth: Int, oldHeight: Int) {
        emergencyArea.set(
            width * BUTTON_LEFT,
            height * BUTTON_TOP,
            width * BUTTON_RIGHT,
            height * BUTTON_BOTTOM,
        )
        textPaint.textSize = width * TEXT_SIZE
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(Color.BLACK)
        CRACK_DEGREES.forEachIndexed { index, degrees -> drawCrack(canvas, index, degrees) }
        canvas.drawText(LABEL, emergencyArea.centerX(), emergencyArea.centerY(), textPaint)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_DOWN) return true
        if (emergencyArea.contains(event.x, event.y)) {
            onEmergency()
        } else {
            val corner = CornerLocator.cornerAt(event.x, event.y, width, height)
            onTap(corner, event.eventTime)
        }
        return true
    }

    /** A crack is a zigzag that runs outwards from the point of impact and gets thinner. */
    private fun drawCrack(canvas: Canvas, index: Int, degrees: Int) {
        var x = width * IMPACT_X
        var y = height * IMPACT_Y
        val step = height * SEGMENT_LENGTH
        for (segment in 0 until SEGMENTS) {
            val bend = if ((index + segment) % 2 == 0) BEND_DEGREES else -BEND_DEGREES
            val angle = Math.toRadians((degrees + bend).toDouble())
            val nextX = x + (cos(angle) * step).toFloat()
            val nextY = y + (sin(angle) * step).toFloat()
            crackPaint.strokeWidth = (SEGMENTS - segment).toFloat()
            canvas.drawLine(x, y, nextX, nextY, crackPaint)
            x = nextX
            y = nextY
        }
    }

    private companion object {
        const val LABEL = "Emergency call"
        const val IMPACT_X = 0.62f
        const val IMPACT_Y = 0.34f
        const val SEGMENT_LENGTH = 0.11f
        const val SEGMENTS = 7
        const val BEND_DEGREES = 14
        const val BUTTON_LEFT = 0.3f
        const val BUTTON_RIGHT = 0.7f
        const val BUTTON_TOP = 0.88f
        const val BUTTON_BOTTOM = 0.95f
        const val TEXT_SIZE = 0.035f
        val CRACK_DEGREES = listOf(8, 47, 82, 118, 161, 203, 251, 297, 334)
    }
}
