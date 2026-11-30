package com.app.hushly.policy

/** Where the monitor is in its life cycle. Exactly one state applies at any time. */
internal sealed interface MonitorState {

    /** The screen is off and nothing is being timed. The camera is off. */
    data object Idle : MonitorState

    /** The screen is on and use is being timed since [startedAtMillis]. The camera is off. */
    data class Watching(val startedAtMillis: Long) : MonitorState

    /** The limit was reached at [startedAtMillis]. The camera is on and checking faces. */
    data class Verifying(val startedAtMillis: Long) : MonitorState

    /** The child was confirmed. The overlay is shown until the parent removes it. */
    data object Triggered : MonitorState

    /** The parent removed the overlay. The camera stays off until [endsAtMillis]. */
    data class Cooldown(val endsAtMillis: Long) : MonitorState

    /** The parent paused the app. The camera is off and no overlay can appear. */
    data object Paused : MonitorState
}