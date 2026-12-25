package com.app.hushly.preprocessing

import com.app.hushly.model.GrayImage
import kotlin.math.sqrt

/** Measures how light and how varied an image is. */
internal object BrightnessMeter {

    /** Returns the mean and the (population) standard deviation of the pixels of [image]. */
    fun measure(image: GrayImage): BrightnessStats {
        val values = image.pixelValues()
        val mean = values.average()
        val variance = values.sumOf { (it - mean) * (it - mean) } / values.size
        return BrightnessStats(mean.toFloat(), sqrt(variance).toFloat())
    }
}
