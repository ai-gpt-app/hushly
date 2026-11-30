package com.app.hushly.preprocessing

import com.app.hushly.config.Config
import com.app.hushly.model.GrayImage
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Applies gamma correction: new = 255 * (old / 255) ^ gamma. Black and white stay unchanged.
 *
 * @param gamma exponent, above 0. Below 1 brightens dark areas, above 1 darkens them.
 * @throws IllegalArgumentException if [gamma] is not a positive, finite number
 */
internal class GammaCorrector(private val gamma: Float = Config.GAMMA_VALUE) : PhotometricStep {

    init {
        require(gamma > 0f && gamma.isFinite()) { "Gamma must be a positive, finite number" }
    }

    private val table: IntArray = buildTable()

    override fun apply(face: GrayImage): GrayImage = face.mapPixels { table[it] }

    private fun buildTable(): IntArray = IntArray(Config.PIXEL_LEVEL_COUNT) { level ->
        val brightness = level.toFloat() / Config.MAX_PIXEL_VALUE
        (Config.MAX_PIXEL_VALUE * brightness.pow(gamma))
            .roundToInt()
            .coerceIn(0, Config.MAX_PIXEL_VALUE)
    }
}