package com.app.hushly.overlay

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.random.Random

/**
 * Draws a [BrokenLook] in code. The same look always gives the same picture. [growth] runs from
 * 0 to 1 as the damage spreads.
 */
internal class DamagePainter(private val look: BrokenLook) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun paint(canvas: Canvas, growth: Float) {
        val random = Random(look.seed)
        canvas.drawColor(Color.BLACK)
        when (look.style) {
            BrokenStyle.ColourLines -> colourLines(canvas, random, growth)
            BrokenStyle.DeadPanel -> deadPanel(canvas, random, growth)
            BrokenStyle.Glitch -> glitch(canvas, random)
        }
    }

    private fun colourLines(canvas: Canvas, random: Random, growth: Float) {
        val count = ((30 + look.variant * 25) * growth).toInt()
        repeat(count) {
            val left = random.nextFloat() * canvas.width
            val width = 1f + random.nextFloat() * random.nextFloat() * 24f
            fill(canvas, COLOURS.random(random), left, 0f, left + width, canvas.height.toFloat())
        }
    }

    /** One part of the panel lights up white and the rest stays dead, with a fringe between. */
    private fun deadPanel(canvas: Canvas, random: Random, growth: Float) {
        val edge = canvas.width * (0.3f + look.variant * 0.13f) * growth
        val height = canvas.height.toFloat()
        val left = if (look.variant % 2 == 0) 0f else canvas.width - edge
        fill(canvas, Color.rgb(215, 222, 230), left, 0f, left + edge, height)
        val fringe = if (look.variant % 2 == 0) left + edge else left
        repeat(18) {
            val x = fringe + (random.nextFloat() - 0.5f) * canvas.width * 0.12f
            fill(canvas, COLOURS.random(random), x, 0f, x + 1f + random.nextFloat() * 6f, height)
        }
    }

    private fun glitch(canvas: Canvas, random: Random) {
        repeat(25 + look.variant * 12) {
            val top = random.nextFloat() * canvas.height
            val left = random.nextFloat() * canvas.width * 0.6f
            val right = left + random.nextFloat() * canvas.width
            val colour = COLOURS.random(random) and 0x00FFFFFF or (GLITCH_ALPHA shl 24)
            fill(canvas, colour, left, top, right, top + 2f + random.nextFloat() * 40f)
        }
    }

    private fun fill(canvas: Canvas, colour: Int, l: Float, t: Float, r: Float, b: Float) {
        paint.style = Paint.Style.FILL
        paint.color = colour
        canvas.drawRect(l, t, r, b, paint)
    }

    private companion object {
        const val GLITCH_ALPHA = 150
        val COLOURS = listOf(Color.GREEN, Color.MAGENTA, Color.CYAN, Color.WHITE, Color.RED)
    }
}
