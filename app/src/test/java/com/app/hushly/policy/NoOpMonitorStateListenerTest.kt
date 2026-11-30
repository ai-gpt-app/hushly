package com.app.hushly.policy

import org.junit.Test

class NoOpMonitorStateListenerTest {

    @Test
    fun `accepts a state change without throwing`() {
        NoOpMonitorStateListener.onStateChanged(MonitorState.Triggered)
    }
}