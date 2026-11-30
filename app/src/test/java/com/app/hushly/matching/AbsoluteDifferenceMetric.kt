package com.app.hushly.matching

import com.app.hushly.model.FeatureVector
import kotlin.math.abs

/** Test metric: the distance is the difference between the first values of two vectors. */
internal object AbsoluteDifferenceMetric : DistanceMetric {

    override fun distance(first: FeatureVector, second: FeatureVector): Float =
        abs(first.valueAt(0) - second.valueAt(0))
}