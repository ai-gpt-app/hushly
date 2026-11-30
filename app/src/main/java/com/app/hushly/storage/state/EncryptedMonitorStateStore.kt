package com.app.hushly.storage.state

import com.app.hushly.config.Config
import com.app.hushly.logger.Logger
import com.app.hushly.policy.MonitorState
import com.app.hushly.storage.blob.BlobStorage
import com.app.hushly.storage.crypto.BlobCipher
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.andThen

/** Stores the monitor state as one encrypted file. Unreadable data restores as Idle. */
internal class EncryptedMonitorStateStore(
    private val blobs: BlobStorage,
    private val cipher: BlobCipher,
    private val logger: Logger,
) : MonitorStateStore {

    override fun restore(): MonitorState = when (val loaded = load()) {
        is StorageResult.Success -> loaded.value
        else -> MonitorState.Idle
    }

    override fun remember(state: MonitorState): StorageResult<Unit> =
        cipher.encrypt(MonitorStateSerializer.serialize(state))
            .andThen { sealed -> blobs.write(Config.MONITOR_STATE_FILE_NAME, sealed) }

    private fun load(): StorageResult<MonitorState> =
        blobs.read(Config.MONITOR_STATE_FILE_NAME)
            .andThen { sealed -> cipher.decrypt(sealed) }
            .andThen { plain -> parse(plain) }

    private fun parse(plain: ByteArray): StorageResult<MonitorState> {
        val result = MonitorStateSerializer.deserialize(plain)
        if (result == StorageResult.Failure) logger.debug(TAG, UNREADABLE_MESSAGE)
        return result
    }

    private companion object {
        const val TAG = "MonitorStateStore"

        /** Fixed text, so nothing from the stored data can end up in the log. */
        const val UNREADABLE_MESSAGE = "Stored monitor state is unreadable"
    }
}