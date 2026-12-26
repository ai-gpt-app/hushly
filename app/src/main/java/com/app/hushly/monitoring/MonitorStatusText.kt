package com.app.hushly.monitoring

import com.app.hushly.policy.MonitorState

/** Says in words what the monitor is doing. */
internal object MonitorStatusText {

    fun of(state: MonitorState, report: CheckReport): String =
        "${describe(state)}. ${describe(report)}"

    private fun describe(state: MonitorState): String = when (state) {
        MonitorState.Idle -> "Screen is off"
        is MonitorState.Watching -> "Counting screen time"
        is MonitorState.Verifying -> "Checking now"
        MonitorState.Triggered -> "Time is up"
        is MonitorState.Cooldown -> "Taking a break"
        MonitorState.Paused -> "Paused"
    }

    private fun describe(report: CheckReport): String = when (report) {
        CheckReport.None -> "No camera check yet"
        CheckReport.Waiting -> "Last check: no picture yet"
        CheckReport.Working -> "Last check: camera worked"
        is CheckReport.Failed -> "Last check failed: ${report.error}"
    }
}
