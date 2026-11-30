package com.app.hushly.storage.state

import com.app.hushly.policy.MonitorState
import com.app.hushly.storage.result.StorageResult

/** Test store that records what it was asked to remember and answers with [saveResult]. */
internal class FakeMonitorStateStore(
    var saveResult: StorageResult<Unit> = StorageResult.Success(Unit),
) : MonitorStateStore {

    val remembered: MutableList<MonitorState> = mutableListOf()

    override fun restore(): MonitorState = MonitorState.Idle

    override fun remember(state: MonitorState): StorageResult<Unit> {
        remembered.add(state)
        return saveResult
    }
}