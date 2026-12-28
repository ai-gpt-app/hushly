package com.app.hushly.enrollment

import com.app.hushly.detection.cameraFrame
import com.app.hushly.logger.NoOpLogger
import com.app.hushly.recognition.RejectReason
import com.app.hushly.storage.blob.FakeBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.FakeSecretKeyProvider
import com.app.hushly.storage.crypto.testKey
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.templates.EncryptedTemplateRepository
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ManualScanTest {

    private val describer = FakeFrameDescriber()
    private val blobs = FakeBlobStorage()
    private val scan = ManualScan(
        describer,
        EncryptedTemplateRepository(
            blobs,
            AesGcmBlobCipher(FakeSecretKeyProvider(testKey(1)), NoOpLogger),
            NoOpLogger,
        ),
    )

    private fun capture(id: Int) = scan.capture(cameraFrame(), byteArrayOf(id.toByte()))

    @Test
    fun `saving needs eight samples`() {
        repeat(7) { assertNull(capture(it)) }
        assertEquals(StorageResult.Failure, scan.save())
        assertTrue(blobs.files.isEmpty())
        capture(7)
        assertTrue(scan.save() is StorageResult.Success)
    }

    @Test
    fun `removing drops the chosen picture`() {
        capture(1)
        capture(2)
        scan.remove(0)
        assertArrayEquals(byteArrayOf(2), scan.pictures.single())
    }

    @Test
    fun `two faces and poor frames are not taken`() {
        describer.result = oneFace(faceCount = 2)
        assertEquals(RejectReason.MultipleFaces, capture(1))
        describer.result = rejected(RejectReason.Blurry)
        assertEquals(RejectReason.Blurry, capture(1))
        assertTrue(scan.pictures.isEmpty())
    }
}
