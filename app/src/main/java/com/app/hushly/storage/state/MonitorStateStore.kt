package com.app.hushly.storage.state

import com.app.hushly.policy.MonitorState
import com.app.hushly.storage.result.StorageResult

/**
 * Keeps the monitor state across a restart or reboot. Only [MonitorState.Idle],
 * [MonitorState.Triggered] and [MonitorState.Paused] are kept. Every other state holds times
 * that mean nothing after a reboot, so it is stored as Idle.
 */
internal interface MonitorStateStore {

    /** Returns the saved state. If none is saved, or it cannot be read, returns Idle. */
    fun restore(): MonitorState

    /** Saves [state], or Idle if [state] is one that is not kept. */
    fun remember(state: MonitorState): StorageResult<Unit>
}