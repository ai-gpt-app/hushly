package com.app.hushly.matching

import com.app.hushly.model.FeatureVector

/**
 * Chi-square distance: the sum of (a - b)^2 / (a + b) over all positions.
 * Positions where both values are 0 add nothing, which avoids dividing by zero.
 * Values must be non-negative, as histogram values are.
 */
internal object ChiSquareDistance : DistanceMetric {

    override fun distance(first: FeatureVector, second: FeatureVector): Float {
        require(first.size == second.size) { "Vectors must have the same size" }
        val total = (0 until first.size).sumOf { termAt(first, second, it) }
        return total.toFloat()
    }

    private fun termAt(first: FeatureVector, second: FeatureVector, index: Int): Double {
        val firstValue = first.valueAt(index).toDouble()
        val secondValue = second.valueAt(index).toDouble()
        val sum = firstValue + secondValue
        if (sum == 0.0) return 0.0
        val difference = firstValue - secondValue
        return difference * difference / sum
    }
}