package com.app.hushly.camera

import kotlin.math.abs

/** Compares the shapes of two images. */
internal object AspectRatio {

    /**
     * Returns true if the width-to-height ratios of [first] and [second] differ by at most
     * [maxDifference], measured as a share of the larger ratio. 0.02 means within 2%.
     *
     * @throws IllegalArgumentException if [maxDifference] is negative
     */
    fun isSimilar(first: ImageSize, second: ImageSize, maxDifference: Float): Boolean {
        require(maxDifference >= 0f) { "Difference must not be negative" }
        val firstRatio = first.width.toDouble() / first.height
        val secondRatio = second.width.toDouble() / second.height
        return abs(firstRatio - secondRatio) / maxOf(firstRatio, secondRatio) <= maxDifference
    }
}