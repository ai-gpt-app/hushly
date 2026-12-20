package com.app.hushly.matching

/**
 * The largest distance to a child sample that still counts as the child. A distance equal to
 * the limit still matches.
 *
 * @throws IllegalArgumentException if [maxDistance] is negative, infinite or not a number
 */
internal data class ChildMatchThreshold(val maxDistance: Float) {

    init {
        require(maxDistance >= 0f && maxDistance.isFinite()) {
            "Distance must be 0 or more and finite"
        }
    }
}