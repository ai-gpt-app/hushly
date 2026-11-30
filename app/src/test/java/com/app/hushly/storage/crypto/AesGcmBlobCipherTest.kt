package com.app.hushly.storage.crypto

import com.app.hushly.logger.RecordingLogger
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.successValue
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AesGcmBlobCipherTest {

    private val logger = RecordingLogger()
    private val cipher = AesGcmBlobCipher(FakeSecretKeyProvider(testKey(1)), logger)
    private val plain = byteArrayOf(1, 2, 3, 4, 5)

    private fun seal(bytes: ByteArray = plain): ByteArray = cipher.encrypt(bytes).successValue()

    @Test
    fun `decrypting what was encrypted gives the original bytes`() {
        assertArrayEquals(plain, cipher.decrypt(seal()).successValue())
    }

    @Test
    fun `empty data round trips`() {
        val sealed = seal(ByteArray(0))
        assertArrayEquals(ByteArray(0), cipher.decrypt(sealed).successValue())
    }

    @Test
    fun `sealed data is version byte plus IV plus ciphertext plus tag`() {
        val sealed = seal()
        assertEquals(1 + 12 + 5 + 16, sealed.size)
        assertEquals(1.toByte(), sealed[0])
    }

    @Test
    fun `every encryption uses a fresh IV`() {
        val first = seal().copyOfRange(1, 13)
        val second = seal().copyOfRange(1, 13)
        assertFalse(first.contentEquals(second))
    }

    @Test
    fun `a changed ciphertext byte fails and logs one error`() {
        val sealed = seal()
        sealed[sealed.size - 1] = (sealed.last() + 1).toByte()
        assertEquals(StorageResult.Failure, cipher.decrypt(sealed))
        assertEquals(1, logger.errorTypes.size)
    }

    @Test
    fun `a changed IV byte fails`() {
        val sealed = seal()
        sealed[1] = (sealed[1] + 1).toByte()
        assertEquals(StorageResult.Failure, cipher.decrypt(sealed))
    }

    @Test
    fun `a different key fails`() {
        val other = AesGcmBlobCipher(FakeSecretKeyProvider(testKey(2)), RecordingLogger())
        assertEquals(StorageResult.Failure, other.decrypt(seal()))
    }

    @Test
    fun `empty input fails without throwing`() {
        assertEquals(StorageResult.Failure, cipher.decrypt(ByteArray(0)))
    }

    @Test
    fun `input one byte too short is rejected`() {
        val tooShort = ByteArray(28).also { it[0] = 1 }
        assertEquals(StorageResult.Failure, cipher.decrypt(tooShort))
    }

    @Test
    fun `input of the smallest valid size is accepted structurally but fails authentication`() {
        val smallest = ByteArray(29).also { it[0] = 1 }
        assertEquals(StorageResult.Failure, cipher.decrypt(smallest))
        assertEquals(1, logger.errorTypes.size)
    }

    @Test
    fun `an unknown version byte fails`() {
        val sealed = seal()
        sealed[0] = 2
        assertEquals(StorageResult.Failure, cipher.decrypt(sealed))
    }

    @Test
    fun `a failing key provider makes both directions fail`() {
        val broken = AesGcmBlobCipher(FakeSecretKeyProvider(null), RecordingLogger())
        assertEquals(StorageResult.Failure, broken.encrypt(plain))
        assertEquals(StorageResult.Failure, broken.decrypt(seal()))
    }
}