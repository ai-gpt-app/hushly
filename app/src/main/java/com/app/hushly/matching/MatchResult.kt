package com.app.hushly.matching

/** Outcome of comparing one camera frame with the enrolled people. */
internal sealed interface MatchResult {

    /** The face clearly belongs to the enrolled child. */
    data object Child : MatchResult

    /** The face clearly belongs to the enrolled parent. */
    data object Parent : MatchResult

    /** Anything uncertain. The app does nothing for this result. */
    data object Unknown : MatchResult
}