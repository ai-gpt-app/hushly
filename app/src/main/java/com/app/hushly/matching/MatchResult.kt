package com.app.hushly.matching

/** Outcome of comparing one face with the enrolled child. */
internal sealed interface MatchResult {

    /** The face is within the child's distance limit. */
    data object Child : MatchResult

    /** Anything else. The app does nothing for this result. */
    data object Unknown : MatchResult
}