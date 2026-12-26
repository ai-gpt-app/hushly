package com.app.hushly.overlay

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

/**
 * Draws a [BrokenLook] in code. The same look and [tick] always give the same picture, and only
 * the glitch style changes with the tick. [growth] runs from 0 to 1 as the damage spreads.
 */
internal class DamagePainter(private val look: BrokenLook) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    fun paint(canvas: Canvas, growth: Float, tick: Int) {
        val random = Random(look.seed)
        canvas.drawColor(Color.BLACK)
        when (look.style) {
            BrokenStyle.Shattered -> cracks(canvas, random, growth, 14 + look.variant * 3)
            BrokenStyle.InkLeak -> inkLeak(canvas, random, growth)
            BrokenStyle.ColourLines -> colourLines(canvas, random, growth)
            BrokenStyle.DeadPanel -> deadPanel(canvas, random, growth)
            BrokenStyle.Glitch -> glitch(canvas, Random(look.seed + tick))
        }
        if (look.style != BrokenStyle.Shattered) cracks(canvas, random, growth, 7)
    }

    /** A spider web: jagged rays from the point of impact, joined by rings. */
    private fun cracks(canvas: Canvas, random: Random, growth: Float, rays: Int) {
        val x = canvas.width * (0.2f + random.nextFloat() * 0.6f)
        val y = canvas.height * (0.2f + random.nextFloat() * 0.6f)
        val reach = hypot(canvas.width.toFloat(), canvas.height.toFloat()) * growth
        val angles = List(rays) { (it + random.nextFloat() * 0.7f) * FULL_TURN / rays }
        angles.forEach { ray(canvas, random, x, y, it, reach) }
        listOf(0.04f, 0.09f, 0.17f).forEach { ring(canvas, random, x, y, angles, reach * it) }
    }

    private fun ray(
        canvas: Canvas,
        random: Random,
        x: Float,
        y: Float,
        angle: Float,
        reach: Float,
    ) {
        val path = Path().apply { moveTo(x, y) }
        for (step in 1..SEGMENTS) {
            val bent = angle + (random.nextFloat() - 0.5f) * 0.25f
            val length = reach * step / SEGMENTS
            path.lineTo(x + cos(bent) * length, y + sin(bent) * length)
        }
        stroke(canvas, path, Color.argb(90, 255, 255, 255), 7f)
        stroke(canvas, path, Color.argb(230, 235, 245, 255), 2f)
    }

    private fun ring(
        canvas: Canvas,
        random: Random,
        x: Float,
        y: Float,
        angles: List<Float>,
        radius: Float,
    ) {
        val path = Path()
        angles.forEachIndexed { index, angle ->
            val length = radius * (0.7f + random.nextFloat() * 0.6f)
            val nextX = x + cos(angle) * length
            val nextY = y + sin(angle) * length
            if (index == 0) path.moveTo(nextX, nextY) else path.lineTo(nextX, nextY)
        }
        path.close()
        stroke(canvas, path, Color.argb(170, 220, 230, 255), 2f)
    }

    private fun inkLeak(canvas: Canvas, random: Random, growth: Float) {
        canvas.drawColor(Color.rgb(150 + look.variant * 20, 160 + look.variant * 15, 185))
        repeat(5 + look.variant) {
            val x = random.nextFloat() * canvas.width
            val y = random.nextFloat() * canvas.height
            val radius = canvas.width * (0.25f + random.nextFloat() * 0.45f) * growth
            if (radius > 0f) blot(canvas, x, y, radius)
        }
    }

    private fun blot(canvas: Canvas, x: Float, y: Float, radius: Float) {
        val colours = intArrayOf(Color.BLACK, Color.BLACK, Color.rgb(70, 0, 130), Color.TRANSPARENT)
        val stops = floatArrayOf(0f, 0.7f, 0.85f, 1f)
        paint.style = Paint.Style.FILL
        paint.shader = RadialGradient(x, y, radius, colours, stops, Shader.TileMode.CLAMP)
        canvas.drawCircle(x, y, radius, paint)
        paint.shader = null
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

    private fun stroke(canvas: Canvas, path: Path, colour: Int, width: Float) {
        paint.style = Paint.Style.STROKE
        paint.color = colour
        paint.strokeWidth = width
        canvas.drawPath(path, paint)
    }

    private fun fill(canvas: Canvas, colour: Int, l: Float, t: Float, r: Float, b: Float) {
        paint.style = Paint.Style.FILL
        paint.color = colour
        canvas.drawRect(l, t, r, b, paint)
    }

    private companion object {
        const val FULL_TURN = 6.2831855f
        const val SEGMENTS = 9
        const val GLITCH_ALPHA = 150
        val COLOURS = listOf(Color.GREEN, Color.MAGENTA, Color.CYAN, Color.WHITE, Color.RED)
    }
}
