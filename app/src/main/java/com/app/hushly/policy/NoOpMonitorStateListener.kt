package com.app.hushly.policy

/** Listener that ignores every change. Used in tests and when nothing needs to react. */
internal object NoOpMonitorStateListener : MonitorStateListener {

    override fun onStateChanged(state: MonitorState) = Unit
}