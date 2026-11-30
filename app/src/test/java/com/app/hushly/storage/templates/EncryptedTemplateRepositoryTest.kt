package com.app.hushly.storage.templates

import com.app.hushly.config.Config
import com.app.hushly.logger.RecordingLogger
import com.app.hushly.matching.EnrolledTemplates
import com.app.hushly.model.FeatureVector
import com.app.hushly.storage.blob.FakeBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.FakeSecretKeyProvider
import com.app.hushly.storage.crypto.testKey
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.successValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class EncryptedTemplateRepositoryTest {

    private val blobs = FakeBlobStorage()
    private val logger = RecordingLogger()
    private val cipher = AesGcmBlobCipher(FakeSecretKeyProvider(testKey(1)), RecordingLogger())
    private val repository = EncryptedTemplateRepository(blobs, cipher, logger)
    private val templates = EnrolledTemplates(
        listOf(fullVector(1f), fullVector(2f)),
        listOf(fullVector(3f)),
    )

    private fun repositoryWithKey(fill: Int) = EncryptedTemplateRepository(
        blobs,
        AesGcmBlobCipher(FakeSecretKeyProvider(testKey(fill)), RecordingLogger()),
        logger,
    )

    @Test
    fun `loading before anything was saved gives NotFound`() {
        assertEquals(StorageResult.NotFound, repository.load())
    }

    @Test
    fun `saved templates load back unchanged`() {
        repository.save(templates)
        assertSameTemplates(templates, repository.load().successValue())
    }

    @Test
    fun `the stored file is encrypted and has the expected size`() {
        repository.save(templates)
        val stored = blobs.files.getValue(Config.TEMPLATES_FILE_NAME)
        assertEquals(1 + 12 + 45_336 + 16, stored.size)
        assertTrue(!stored.contentEquals(TemplateSerializer.serialize(templates)))
    }

    @Test
    fun `saving again replaces the earlier templates`() {
        repository.save(templates)
        repository.save(EnrolledTemplates(listOf(fullVector(5f)), listOf(fullVector(6f))))
        assertEquals(1, repository.load().successValue().child.size)
    }

    @Test
    fun `after deleting everything nothing can be loaded`() {
        repository.save(templates)
        assertEquals(StorageResult.Success(Unit), repository.deleteAll())
        assertEquals(StorageResult.NotFound, repository.load())
    }

    @Test
    fun `deleting when nothing is stored succeeds`() {
        assertEquals(StorageResult.Success(Unit), repository.deleteAll())
    }

    @Test
    fun `altered stored bytes fail to load`() {
        repository.save(templates)
        val stored = blobs.files.getValue(Config.TEMPLATES_FILE_NAME)
        stored[stored.size - 1] = (stored.last() + 1).toByte()
        assertEquals(StorageResult.Failure, repository.load())
    }

    @Test
    fun `templates saved with another key fail to load`() {
        repositoryWithKey(2).save(templates)
        assertEquals(StorageResult.Failure, repository.load())
    }

    @Test
    fun `valid encryption of garbage fails to load and logs only a fixed message`() {
        blobs.files[Config.TEMPLATES_FILE_NAME] = cipher.encrypt(byteArrayOf(1, 2, 3)).successValue()
        assertEquals(StorageResult.Failure, repository.load())
        assertEquals(listOf("Stored templates are unreadable"), logger.debugMessages)
    }

    @Test
    fun `a failing blob storage fails every operation`() {
        blobs.isFailing = true
        assertEquals(StorageResult.Failure, repository.save(templates))
        assertEquals(StorageResult.Failure, repository.load())
        assertEquals(StorageResult.Failure, repository.deleteAll())
    }

    @Test
    fun `a failing key stores nothing`() {
        val broken = EncryptedTemplateRepository(
            blobs,
            AesGcmBlobCipher(FakeSecretKeyProvider(null), RecordingLogger()),
            logger,
        )
        assertEquals(StorageResult.Failure, broken.save(templates))
        assertTrue(blobs.files.isEmpty())
    }

    @Test
    fun `saving a vector of the wrong size is rejected`() {
        val wrongSize = EnrolledTemplates(
            listOf(FeatureVector(floatArrayOf(1f))),
            listOf(fullVector(1f)),
        )
        assertThrows(IllegalArgumentException::class.java) { repository.save(wrongSize) }
    }
}