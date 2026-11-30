package com.app.hushly.matching

import com.app.hushly.model.FeatureVector

/**
 * Decides who is in one camera frame. A person is matched only when their distance is within
 * their limit and the other person is clearly further away. If both or neither qualify,
 * the result is [MatchResult.Unknown].
 */
internal class FaceMatcher(
    private val finder: NearestDistanceFinder,
    private val thresholds: MatchThresholds,
) {

    /** Compares [probe] with [templates] and returns who it is, or Unknown when unsure. */
    fun match(probe: FeatureVector, templates: EnrolledTemplates): MatchResult {
        val childDistance = finder.nearest(probe, templates.child)
        val parentDistance = finder.nearest(probe, templates.parent)
        val isChild = isClearMatch(childDistance, thresholds.childMaxDistance, parentDistance)
        val isParent = isClearMatch(parentDistance, thresholds.parentMaxDistance, childDistance)
        return when {
            isChild && !isParent -> MatchResult.Child
            isParent && !isChild -> MatchResult.Parent
            else -> MatchResult.Unknown
        }
    }

    private fun isClearMatch(own: Float, maxDistance: Float, other: Float): Boolean =
        own <= maxDistance && other >= own * thresholds.marginRatio
}