package com.app.hushly.matching

import com.app.hushly.model.FeatureVector

/** Finds how close a face is to the closest of several stored faces. */
internal class NearestDistanceFinder(private val metric: DistanceMetric) {

    /**
     * Returns the smallest distance between [probe] and any of [templates].
     *
     * @throws IllegalArgumentException if [templates] is empty
     */
    fun nearest(probe: FeatureVector, templates: List<FeatureVector>): Float {
        require(templates.isNotEmpty()) { "At least one template is required" }
        return templates.minOf { metric.distance(probe, it) }
    }
}