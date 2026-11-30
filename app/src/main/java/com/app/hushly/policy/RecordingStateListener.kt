package com.app.hushly.policy

/** Test listener that remembers every state it was told about, in order. */
internal class RecordingStateListener : MonitorStateListener {

    val states: MutableList<MonitorState> = mutableListOf()

    override fun onStateChanged(state: MonitorState) {
        states.add(state)
    }
}