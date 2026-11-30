package com.app.hushly.preprocessing

import com.app.hushly.config.Config
import com.app.hushly.model.GrayImage

/**
 * Spreads the brightness levels of the whole face over the full 0 to 255 range, so the
 * darkest level present becomes 0 and the brightest becomes 255. An image with only one
 * brightness level is returned unchanged, because there is nothing to spread.
 */
internal class HistogramEqualizer : PhotometricStep {

    override fun apply(face: GrayImage): GrayImage {
        val table = buildTable(face.pixelValues())
        return face.mapPixels { table[it] }
    }

    private fun buildTable(values: IntArray): IntArray {
        val cumulative = cumulativeCounts(values)
        val first = cumulative.first { it > 0 }
        val denominator = (values.size - first).toLong()
        return IntArray(Config.PIXEL_LEVEL_COUNT) { level ->
            if (denominator == 0L) level else stretch(cumulative[level] - first, denominator)
        }
    }

    private fun cumulativeCounts(values: IntArray): IntArray {
        val counts = IntArray(Config.PIXEL_LEVEL_COUNT)
        values.forEach { counts[it]++ }
        for (level in 1 until counts.size) counts[level] += counts[level - 1]
        return counts
    }

    /** Scales [offset] / [denominator] to 0..255, rounding halves up. Levels below the minimum give 0. */
    private fun stretch(offset: Int, denominator: Long): Int {
        val scaled = offset.coerceAtLeast(0) * Config.MAX_PIXEL_VALUE.toLong()
        return ((scaled + denominator / 2) / denominator).toInt()
    }
}