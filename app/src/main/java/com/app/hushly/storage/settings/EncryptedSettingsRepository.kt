package com.app.hushly.storage.settings

import com.app.hushly.config.Config
import com.app.hushly.logger.Logger
import com.app.hushly.policy.PolicySettings
import com.app.hushly.storage.blob.BlobStorage
import com.app.hushly.storage.crypto.BlobCipher
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.andThen

/**
 * Stores the settings as one encrypted file, read fresh on every call so a change made by
 * the parent applies at once. Nothing is cached, so no state is shared between threads.
 */
internal class EncryptedSettingsRepository(
    private val blobs: BlobStorage,
    private val cipher: BlobCipher,
    private val logger: Logger,
) : SettingsRepository {

    override fun current(): PolicySettings = when (val loaded = load()) {
        is StorageResult.Success -> loaded.value
        else -> defaults()
    }

    override fun save(settings: PolicySettings): StorageResult<Unit> =
        cipher.encrypt(SettingsSerializer.serialize(settings))
            .andThen { sealed -> blobs.write(Config.SETTINGS_FILE_NAME, sealed) }

    private fun load(): StorageResult<PolicySettings> =
        blobs.read(Config.SETTINGS_FILE_NAME)
            .andThen { sealed -> cipher.decrypt(sealed) }
            .andThen { plain -> parse(plain) }

    private fun parse(plain: ByteArray): StorageResult<PolicySettings> {
        val result = SettingsSerializer.deserialize(plain)
        if (result == StorageResult.Failure) logger.debug(TAG, UNREADABLE_MESSAGE)
        return result
    }

    private fun defaults() = PolicySettings(
        Config.DEFAULT_CHILD_LIMIT_MINUTES,
        Config.DEFAULT_COOLDOWN_MINUTES,
    )

    private companion object {
        const val TAG = "SettingsRepository"

        /** Fixed text, so nothing from the stored data can end up in the log. */
        const val UNREADABLE_MESSAGE = "Stored settings are unreadable"
    }
}