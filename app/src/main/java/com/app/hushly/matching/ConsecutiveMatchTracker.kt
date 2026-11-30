package com.app.hushly.matching

import com.app.hushly.config.Config

/**
 * Counts child matches in a row. Any other result, including Unknown, starts the count again.
 * Not thread-safe: use it from one thread only.
 *
 * @param requiredCount how many child frames in a row confirm the child, at least 1
 * @throws IllegalArgumentException if [requiredCount] is below 1
 */
internal class ConsecutiveMatchTracker(
    private val requiredCount: Int = Config.REQUIRED_CONSECUTIVE_FRAMES,
) {
    private var childStreak = 0

    init {
        require(requiredCount >= 1) { "Required count must be at least 1" }
    }

    /** Records [result] and returns true while the child has matched enough frames in a row. */
    fun record(result: MatchResult): Boolean {
        childStreak = when (result) {
            MatchResult.Child -> minOf(childStreak + 1, requiredCount)
            MatchResult.Parent, MatchResult.Unknown -> 0
        }
        return childStreak >= requiredCount
    }

    /** Forgets all earlier frames. */
    fun reset() {
        childStreak = 0
    }
}