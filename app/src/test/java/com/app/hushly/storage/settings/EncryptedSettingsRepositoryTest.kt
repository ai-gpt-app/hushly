package com.app.hushly.storage.settings

import com.app.hushly.config.Config
import com.app.hushly.logger.RecordingLogger
import com.app.hushly.policy.PolicySettings
import com.app.hushly.storage.blob.FakeBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.FakeSecretKeyProvider
import com.app.hushly.storage.crypto.testKey
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.successValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EncryptedSettingsRepositoryTest {

    private val blobs = FakeBlobStorage()
    private val logger = RecordingLogger()
    private val cipher = AesGcmBlobCipher(FakeSecretKeyProvider(testKey(1)), RecordingLogger())
    private val repository = EncryptedSettingsRepository(blobs, cipher, logger)
    private val defaults = PolicySettings(5, 10)

    private fun repositoryWithKey(fill: Int) = EncryptedSettingsRepository(
        blobs,
        AesGcmBlobCipher(FakeSecretKeyProvider(testKey(fill)), RecordingLogger()),
        logger,
    )

    @Test
    fun `defaults are returned when nothing is saved`() {
        assertEquals(defaults, repository.current())
    }

    @Test
    fun `saved settings are returned`() {
        repository.save(PolicySettings(30, 20))
        assertEquals(PolicySettings(30, 20), repository.current())
    }

    @Test
    fun `saved settings survive a new repository instance`() {
        repository.save(PolicySettings(30, 20))
        assertEquals(PolicySettings(30, 20), repositoryWithKey(1).current())
    }

    @Test
    fun `saving again replaces the earlier settings`() {
        repository.save(PolicySettings(30, 20))
        repository.save(PolicySettings(2, 0))
        assertEquals(PolicySettings(2, 0), repository.current())
    }

    @Test
    fun `the stored file is encrypted and has the expected size`() {
        repository.save(defaults)
        assertEquals(1 + 12 + 12 + 16, blobs.files.getValue(Config.SETTINGS_FILE_NAME).size)
    }

    @Test
    fun `altered stored bytes give the defaults`() {
        repository.save(PolicySettings(30, 20))
        val stored = blobs.files.getValue(Config.SETTINGS_FILE_NAME)
        stored[stored.size - 1] = (stored.last() + 1).toByte()
        assertEquals(defaults, repository.current())
    }

    @Test
    fun `settings saved with another key give the defaults`() {
        repositoryWithKey(2).save(PolicySettings(30, 20))
        assertEquals(defaults, repository.current())
    }

    @Test
    fun `valid encryption of garbage gives the defaults and logs only a fixed message`() {
        blobs.files[Config.SETTINGS_FILE_NAME] = cipher.encrypt(byteArrayOf(1, 2, 3)).successValue()
        assertEquals(defaults, repository.current())
        assertEquals(listOf("Stored settings are unreadable"), logger.debugMessages)
    }

    @Test
    fun `valid encryption of an invalid limit gives the defaults`() {
        val invalid = SettingsSerializer.serialize(defaults).also { it[7] = 0 }
        blobs.files[Config.SETTINGS_FILE_NAME] = cipher.encrypt(invalid).successValue()
        assertEquals(defaults, repository.current())
    }

    @Test
    fun `a failing blob storage gives the defaults and fails saving`() {
        blobs.isFailing = true
        assertEquals(defaults, repository.current())
        assertEquals(StorageResult.Failure, repository.save(PolicySettings(30, 20)))
    }

    @Test
    fun `a failing key stores nothing`() {
        val broken = EncryptedSettingsRepository(
            blobs,
            AesGcmBlobCipher(FakeSecretKeyProvider(null), RecordingLogger()),
            logger,
        )
        assertEquals(StorageResult.Failure, broken.save(PolicySettings(30, 20)))
        assertTrue(blobs.files.isEmpty())
    }
}