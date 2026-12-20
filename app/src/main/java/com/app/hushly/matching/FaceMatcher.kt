package com.app.hushly.matching

import com.app.hushly.model.FeatureVector

/**
 * Decides whether a face is the enrolled child: its distance to the closest child sample must
 * be within the limit. Everything else is [MatchResult.Unknown], so doubt does nothing.
 */
internal class FaceMatcher(
    private val finder: NearestDistanceFinder,
    private val threshold: ChildMatchThreshold,
) {

    /** Returns Child if [probe] is within the limit of [templates], otherwise Unknown. */
    fun match(probe: FeatureVector, templates: ChildTemplates): MatchResult =
        if (distanceTo(probe, templates) <= threshold.maxDistance) {
            MatchResult.Child
        } else {
            MatchResult.Unknown
        }

    /** Returns the distance from [probe] to the closest child sample. Smaller means more alike. */
    fun distanceTo(probe: FeatureVector, templates: ChildTemplates): Float =
        finder.nearest(probe, templates.samples)
}