package com.app.hushly.storage.state

import com.app.hushly.config.Config
import com.app.hushly.policy.MonitorState
import com.app.hushly.storage.result.StorageResult
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

/** Turns a [MonitorState] into bytes and back. Layout: format version, then a state code. */
internal object MonitorStateSerializer {

    private const val CODE_IDLE = 0
    private const val CODE_TRIGGERED = 1
    private const val CODE_PAUSED = 2

    /** Returns the bytes for [state]. States that are not kept are written as Idle. */
    fun serialize(state: MonitorState): ByteArray {
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use { output ->
            output.writeInt(Config.MONITOR_STATE_FORMAT_VERSION)
            output.writeInt(codeFor(state))
        }
        return buffer.toByteArray()
    }

    /** Returns the state stored in [bytes], or Failure if the bytes are not valid. */
    fun deserialize(bytes: ByteArray): StorageResult<MonitorState> = try {
        DataInputStream(ByteArrayInputStream(bytes)).use { readState(it) }
    } catch (error: IOException) {
        StorageResult.Failure
    }

    private fun readState(input: DataInputStream): StorageResult<MonitorState> {
        if (input.readInt() != Config.MONITOR_STATE_FORMAT_VERSION) return StorageResult.Failure
        val state = stateFor(input.readInt()) ?: return StorageResult.Failure
        if (input.available() != 0) return StorageResult.Failure
        return StorageResult.Success(state)
    }

    private fun codeFor(state: MonitorState): Int = when (state) {
        MonitorState.Triggered -> CODE_TRIGGERED
        MonitorState.Paused -> CODE_PAUSED
        MonitorState.Idle,
        is MonitorState.Watching,
        is MonitorState.Verifying,
        is MonitorState.Cooldown,
            -> CODE_IDLE
    }

    private fun stateFor(code: Int): MonitorState? = when (code) {
        CODE_IDLE -> MonitorState.Idle
        CODE_TRIGGERED -> MonitorState.Triggered
        CODE_PAUSED -> MonitorState.Paused
        else -> null
    }
}