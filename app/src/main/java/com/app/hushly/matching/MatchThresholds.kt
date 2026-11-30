package com.app.hushly.matching

import com.app.hushly.config.Config

/**
 * Limits used to decide a match. A distance equal to a limit still counts as a match.
 *
 * @param childMaxDistance largest distance to a child template that counts as the child
 * @param parentMaxDistance largest distance to a parent template that counts as the parent
 * @param marginRatio how many times larger the other person's distance must be, at least 1
 * @throws IllegalArgumentException if a distance is negative or not a number, or the ratio is below 1
 */
internal class MatchThresholds(
    val childMaxDistance: Float,
    val parentMaxDistance: Float,
    val marginRatio: Float = Config.MATCH_MARGIN_RATIO,
) {
    init {
        require(childMaxDistance >= 0f && parentMaxDistance >= 0f) { "Distances must be 0 or more" }
        require(marginRatio >= 1f) { "Margin ratio must be at least 1" }
    }
}