package com.app.hushly.matching

import com.app.hushly.model.FeatureVector

/** One minus the cosine similarity of two vectors of length 1. 0 means the same direction. */
internal object CosineDistance : DistanceMetric {

    override fun distance(first: FeatureVector, second: FeatureVector): Float {
        require(first.size == second.size) { "Sizes differ" }
        var similarity = 0f
        for (i in 0 until first.size) similarity += first.valueAt(i) * second.valueAt(i)
        return (1f - similarity).coerceAtLeast(0f)
    }
}
