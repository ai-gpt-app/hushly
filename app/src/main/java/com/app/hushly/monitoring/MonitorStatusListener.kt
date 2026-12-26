package com.app.hushly.monitoring

import com.app.hushly.policy.MonitorState

/** Told what the monitor is doing, so that it can be shown to the parent. */
internal fun interface MonitorStatusListener {

    /** Called on the main thread when the [state] or the latest camera [report] may differ. */
    fun onStatus(state: MonitorState, report: CheckReport)
}
