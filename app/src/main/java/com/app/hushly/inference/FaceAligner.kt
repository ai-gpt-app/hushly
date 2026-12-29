package com.app.hushly.inference

import com.app.hushly.model.RgbImage

/**
 * Turns, scales and moves a face so that its five points land where SFace expects them, on a
 * 112 x 112 picture.
 */
internal object FaceAligner {

    const val SIDE = 112

    private val TARGET = floatArrayOf(
        38.2946f, 51.6963f, 73.5318f, 51.5014f, 56.0252f, 71.7366f,
        41.5493f, 92.3655f, 70.7299f, 92.2041f,
    )

    fun align(image: RgbImage, points: FloatArray): RgbImage {
        // The best fit maps output pixels back to the source: source = a*p + b*turn(p) + shift.
        val meanX = mean(TARGET, 0)
        val meanY = mean(TARGET, 1)
        val sourceX = mean(points, 0)
        val sourceY = mean(points, 1)
        var same = 0f
        var cross = 0f
        var spread = 0f
        for (i in TARGET.indices step 2) {
            val x = TARGET[i] - meanX
            val y = TARGET[i + 1] - meanY
            val u = points[i] - sourceX
            val v = points[i + 1] - sourceY
            same += x * u + y * v
            cross += x * v - y * u
            spread += x * x + y * y
        }
        val a = same / spread
        val b = cross / spread
        val pixels = IntArray(SIDE * SIDE) {
            val x = it % SIDE - meanX
            val y = it / SIDE - meanY
            sample(image, a * x - b * y + sourceX, b * x + a * y + sourceY)
        }
        return RgbImage(SIDE, SIDE, pixels)
    }

    private fun mean(points: FloatArray, start: Int): Float =
        (start until points.size step 2).map { points[it] }.average().toFloat()

    /** Blends the four nearest pixels. Outside the image is black. */
    private fun sample(image: RgbImage, x: Float, y: Float): Int {
        val left = kotlin.math.floor(x).toInt()
        val top = kotlin.math.floor(y).toInt()
        val right = x - left
        val down = y - top
        var colour = 0
        for (shift in 0..16 step 8) {
            val upper = channel(image, left, top, shift) * (1 - right) +
                channel(image, left + 1, top, shift) * right
            val lower = channel(image, left, top + 1, shift) * (1 - right) +
                channel(image, left + 1, top + 1, shift) * right
            val value = (upper * (1 - down) + lower * down + 0.5f).toInt()
            colour = colour or (value.coerceIn(0, 0xFF) shl shift)
        }
        return colour
    }

    private fun channel(image: RgbImage, x: Int, y: Int, shift: Int): Int {
        if (x !in 0 until image.width || y !in 0 until image.height) return 0
        return (image.pixels[y * image.width + x] shr shift) and 0xFF
    }
}
