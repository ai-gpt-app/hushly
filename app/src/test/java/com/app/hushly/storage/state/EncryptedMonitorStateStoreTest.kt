package com.app.hushly.storage.state

import com.app.hushly.config.Config
import com.app.hushly.logger.RecordingLogger
import com.app.hushly.policy.MonitorState
import com.app.hushly.storage.blob.FakeBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.FakeSecretKeyProvider
import com.app.hushly.storage.crypto.testKey
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.successValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EncryptedMonitorStateStoreTest {

    private val blobs = FakeBlobStorage()
    private val logger = RecordingLogger()
    private val cipher = AesGcmBlobCipher(FakeSecretKeyProvider(testKey(1)), RecordingLogger())
    private val store = EncryptedMonitorStateStore(blobs, cipher, logger)

    private fun storeWithKey(fill: Int) = EncryptedMonitorStateStore(
        blobs,
        AesGcmBlobCipher(FakeSecretKeyProvider(testKey(fill)), RecordingLogger()),
        logger,
    )

    @Test
    fun `idle is restored when nothing is saved`() {
        assertEquals(MonitorState.Idle, store.restore())
    }

    @Test
    fun `triggered is restored`() {
        store.remember(MonitorState.Triggered)
        assertEquals(MonitorState.Triggered, store.restore())
    }

    @Test
    fun `paused is restored`() {
        store.remember(MonitorState.Paused)
        assertEquals(MonitorState.Paused, store.restore())
    }

    @Test
    fun `a state that holds times is restored as idle`() {
        store.remember(MonitorState.Triggered)
        store.remember(MonitorState.Watching(100L))
        assertEquals(MonitorState.Idle, store.restore())
    }

    @Test
    fun `the saved state survives a new store instance`() {
        store.remember(MonitorState.Triggered)
        assertEquals(MonitorState.Triggered, storeWithKey(1).restore())
    }

    @Test
    fun `saving again replaces the earlier state`() {
        store.remember(MonitorState.Triggered)
        store.remember(MonitorState.Paused)
        assertEquals(MonitorState.Paused, store.restore())
    }

    @Test
    fun `the stored file is encrypted and has the expected size`() {
        store.remember(MonitorState.Triggered)
        assertEquals(1 + 12 + 8 + 16, blobs.files.getValue(Config.MONITOR_STATE_FILE_NAME).size)
    }

    @Test
    fun `altered stored bytes restore as idle`() {
        store.remember(MonitorState.Triggered)
        val stored = blobs.files.getValue(Config.MONITOR_STATE_FILE_NAME)
        stored[stored.size - 1] = (stored.last() + 1).toByte()
        assertEquals(MonitorState.Idle, store.restore())
    }

    @Test
    fun `a state saved with another key restores as idle`() {
        storeWithKey(2).remember(MonitorState.Triggered)
        assertEquals(MonitorState.Idle, store.restore())
    }

    @Test
    fun `valid encryption of garbage restores as idle and logs only a fixed message`() {
        val garbage = cipher.encrypt(byteArrayOf(1, 2, 3)).successValue()
        blobs.files[Config.MONITOR_STATE_FILE_NAME] = garbage
        assertEquals(MonitorState.Idle, store.restore())
        assertEquals(listOf("Stored monitor state is unreadable"), logger.debugMessages)
    }

    @Test
    fun `a failing blob storage restores idle and fails saving`() {
        blobs.isFailing = true
        assertEquals(MonitorState.Idle, store.restore())
        assertEquals(StorageResult.Failure, store.remember(MonitorState.Triggered))
    }

    @Test
    fun `a failing key stores nothing`() {
        val broken = EncryptedMonitorStateStore(
            blobs,
            AesGcmBlobCipher(FakeSecretKeyProvider(null), RecordingLogger()),
            logger,
        )
        assertEquals(StorageResult.Failure, broken.remember(MonitorState.Triggered))
        assertTrue(blobs.files.isEmpty())
    }
}