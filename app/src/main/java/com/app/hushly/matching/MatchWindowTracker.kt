package com.app.hushly.matching

import com.app.hushly.config.Config

/**
 * Confirms the child once enough of the latest frames matched, so that one blink or turn of
 * the head does not start the count again.
 *
 * @throws IllegalArgumentException if [requiredCount] is below 1 or above [windowSize]
 */
internal class MatchWindowTracker(
    private val requiredCount: Int = Config.REQUIRED_MATCHING_FRAMES,
    private val windowSize: Int = Config.MATCH_WINDOW_FRAMES,
) {

    private val recent = ArrayDeque<MatchResult>()

    /** Matching frames among the latest [windowSize]. */
    val matchCount: Int
        get() = recent.count { it == MatchResult.Child }

    init {
        require(requiredCount in 1..windowSize) { "Required count must fit in the window" }
    }

    /** Adds a frame. Returns true if it matched and confirms the child. */
    fun record(result: MatchResult): Boolean {
        recent.addLast(result)
        if (recent.size > windowSize) recent.removeFirst()
        return result == MatchResult.Child && matchCount >= requiredCount
    }

    /** Forgets every frame. */
    fun reset() {
        recent.clear()
    }
}
