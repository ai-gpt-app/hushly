package com.app.hushly.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import com.app.hushly.config.Config

/**
 * A broken screen. It takes every touch and shows no reaction. [onTap] receives the
 * corner touched, if any, and the event time. [onEmergency] is the emergency button.
 */
@SuppressLint("ViewConstructor", "ClickableViewAccessibility")
internal class BrokenScreenView(
    context: Context,
    look: BrokenLook,
    private val onTap: (ScreenCorner?, Long) -> Unit,
    private val onEmergency: () -> Unit,
) : View(context) {

    private val painter = DamagePainter(look)
    private val shownAtMillis = SystemClock.uptimeMillis()
    private val isGlitch = look.style == BrokenStyle.Glitch
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.LTGRAY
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
        val elapsed = SystemClock.uptimeMillis() - shownAtMillis
        val tick = (elapsed / Config.GLITCH_INTERVAL_MILLIS).toInt()
        painter.paint(canvas, BreakTimeline.growth(elapsed), tick)
        if (BreakTimeline.isFlash(elapsed)) canvas.drawColor(FLASH_COLOUR)
        textPaint.setShadowLayer(SHADOW, 0f, 0f, Color.BLACK)
        canvas.drawText(LABEL, emergencyArea.centerX(), emergencyArea.centerY(), textPaint)
        if (!BreakTimeline.isSettled(elapsed)) {
            postInvalidateOnAnimation()
        } else if (isGlitch) {
            postInvalidateDelayed(Config.GLITCH_INTERVAL_MILLIS)
        }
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

    private companion object {
        const val LABEL = "Emergency call"
        const val BUTTON_LEFT = 0.3f
        const val BUTTON_RIGHT = 0.7f
        const val BUTTON_TOP = 0.88f
        const val BUTTON_BOTTOM = 0.95f
        const val TEXT_SIZE = 0.035f
        const val SHADOW = 8f
        const val FLASH_COLOUR = 0xCCFFFFFF.toInt()
    }
}
