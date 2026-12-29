package com.app.hushly.camera

import android.media.Image
import com.app.hushly.model.RgbImage

/** Turns a YUV camera image into colour, with the usual full range formulas. */
internal object YuvColourConverter {

    fun convert(image: Image): RgbImage {
        val width = image.width
        val (luma, blue, red) = image.planes
        val pixels = IntArray(width * image.height) { index ->
            val x = index % width
            val y = index / width
            val chroma = (y / 2) * blue.rowStride + (x / 2) * blue.pixelStride
            val redChroma = (y / 2) * red.rowStride + (x / 2) * red.pixelStride
            colourOf(
                luma.buffer.get(y * luma.rowStride + x * luma.pixelStride).toInt() and BYTE,
                (blue.buffer.get(chroma).toInt() and BYTE) - MIDDLE,
                (red.buffer.get(redChroma).toInt() and BYTE) - MIDDLE,
            )
        }
        return RgbImage(width, image.height, pixels)
    }

    private fun colourOf(light: Int, blue: Int, red: Int): Int {
        val r = (light + RED_FROM_RED * red).toInt().coerceIn(0, BYTE)
        val g = (light - GREEN_FROM_BLUE * blue - GREEN_FROM_RED * red).toInt().coerceIn(0, BYTE)
        val b = (light + BLUE_FROM_BLUE * blue).toInt().coerceIn(0, BYTE)
        return (r shl 16) or (g shl 8) or b
    }

    private const val BYTE = 0xFF
    private const val MIDDLE = 128
    private const val RED_FROM_RED = 1.402f
    private const val GREEN_FROM_BLUE = 0.344f
    private const val GREEN_FROM_RED = 0.714f
    private const val BLUE_FROM_BLUE = 1.772f
}
