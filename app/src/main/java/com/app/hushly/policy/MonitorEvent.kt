package com.app.hushly.policy

import com.app.hushly.matching.MatchResult

/** Everything the outside world can tell the monitor. */
internal sealed interface MonitorEvent {

    /** The screen turned on. */
    data object ScreenTurnedOn : MonitorEvent

    /** The screen turned off. */
    data object ScreenTurnedOff : MonitorEvent

    /** A deadline from [MonitorStateMachine.nextDeadlineMillis] has probably passed. */
    data object Tick : MonitorEvent

    /** One camera frame was compared with the enrolled people. */
    data class FrameChecked(val result: MatchResult) : MonitorEvent

    /** The parent removed the overlay with the gesture and PIN. */
    data object ParentDismissedOverlay : MonitorEvent

    /** The parent paused the app with the PIN. */
    data object PauseRequested : MonitorEvent

    /** The parent resumed the app with the PIN. */
    data object ResumeRequested : MonitorEvent
}