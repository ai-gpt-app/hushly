package com.app.hushly.policy

/** Told whenever the monitor changes state. The service reacts by starting or stopping the camera and overlay. */
internal fun interface MonitorStateListener {

    /** Called once for each change, after [state] has been stored. Keep it short. */
    fun onStateChanged(state: MonitorState)
}