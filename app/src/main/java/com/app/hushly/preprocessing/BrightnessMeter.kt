package com.app.hushly.preprocessing

import com.app.hushly.model.GrayImage
import kotlin.math.abs
import kotlin.math.sqrt

/** Measures how light and how varied an image is. */
internal object BrightnessMeter {

    /** The mean strength of the edges: how far each pixel is from its four neighbours. */
    private fun sharpness(image: GrayImage): Float {
        var total = 0L
        var count = 0
        for (y in 1 until image.height - 1) {
            for (x in 1 until image.width - 1) {
                val around = image.pixelAt(x - 1, y) + image.pixelAt(x + 1, y) +
                    image.pixelAt(x, y - 1) + image.pixelAt(x, y + 1)
                total += abs(around - 4 * image.pixelAt(x, y))
                count++
            }
        }
        return if (count == 0) 0f else total / count.toFloat()
    }

    /** Returns the mean and the (population) standard deviation of the pixels of [image]. */
    fun measure(image: GrayImage): BrightnessStats {
        val values = IntArray(image.width * image.height) {
            image.pixelAt(it % image.width, it / image.width)
        }
        val mean = values.average()
        val variance = values.sumOf { (it - mean) * (it - mean) } / values.size
        return BrightnessStats(mean.toFloat(), sqrt(variance).toFloat(), sharpness(image))
    }
}
