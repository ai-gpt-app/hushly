package com.app.hushly.storage.state

import com.app.hushly.logger.Logger
import com.app.hushly.policy.MonitorState
import com.app.hushly.policy.MonitorStateListener
import com.app.hushly.storage.result.StorageResult

/** Saves every state change, so a Triggered or Paused state survives a reboot. */
internal class StatePersistingListener(
    private val store: MonitorStateStore,
    private val logger: Logger,
) : MonitorStateListener {

    override fun onStateChanged(state: MonitorState) {
        if (store.remember(state) == StorageResult.Failure) logger.debug(TAG, SAVE_FAILED_MESSAGE)
    }

    private companion object {
        const val TAG = "StatePersistingListener"
        const val SAVE_FAILED_MESSAGE = "Monitor state could not be saved"
    }
}