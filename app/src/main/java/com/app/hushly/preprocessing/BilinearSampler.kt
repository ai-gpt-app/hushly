package com.app.hushly.preprocessing

import com.app.hushly.config.Config
import com.app.hushly.model.GrayImage
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Reads a brightness at a fractional position by blending the 4 nearest pixels.
 * Positions are in pixel units, where pixel (i, j) covers x from i to i + 1 and y from
 * j to j + 1. Within half a pixel of the edge, the edge pixel is reused.
 */
internal object BilinearSampler {

    /** Returns the brightness at ([x], [y]) in [image], rounded to a whole number 0..255. */
    fun sample(image: GrayImage, x: Float, y: Float): Int {
        val gridX = x - Config.PIXEL_CENTER_OFFSET
        val gridY = y - Config.PIXEL_CENTER_OFFSET
        val left = floor(gridX).toInt()
        val top = floor(gridY).toInt()
        val fractionX = gridX - left
        val upper = blendRow(image, left, top, fractionX)
        val lower = blendRow(image, left, top + 1, fractionX)
        return blend(upper, lower, gridY - top).roundToInt().coerceIn(0, Config.MAX_PIXEL_VALUE)
    }

    private fun blendRow(image: GrayImage, left: Int, row: Int, fraction: Float): Float =
        blend(pixel(image, left, row), pixel(image, left + 1, row), fraction)

    private fun blend(from: Float, to: Float, fraction: Float): Float =
        from + (to - from) * fraction

    private fun pixel(image: GrayImage, x: Int, y: Int): Float =
        image.pixelAt(x.coerceIn(0, image.width - 1), y.coerceIn(0, image.height - 1)).toFloat()
}