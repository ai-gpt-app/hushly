package com.app.hushly.matching

import com.app.hushly.model.FeatureVector

/** Measures how different two face descriptions are. Other metrics can implement this. */
internal interface DistanceMetric {

    /**
     * Returns a distance of 0 or more, where 0 means identical.
     *
     * @throws IllegalArgumentException if the vectors differ in size
     */
    fun distance(first: FeatureVector, second: FeatureVector): Float
}