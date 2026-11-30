package com.app.hushly.storage.crypto

import com.app.hushly.config.Config
import com.app.hushly.logger.NoOpLogger
import com.app.hushly.storage.result.StorageResult
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.security.KeyStore

class KeystoreSecretKeyProviderTest {

    private val alias = "hushly_instrumented_test_key"
    private val plain = byteArrayOf(1, 2, 3, 4, 5)

    private fun newCipher() =
        AesGcmBlobCipher(KeystoreSecretKeyProvider(alias, NoOpLogger), NoOpLogger)

    private fun deleteTestKey() {
        val store = KeyStore.getInstance(Config.KEYSTORE_PROVIDER)
        store.load(null)
        store.deleteEntry(alias)
    }

    @Before
    fun setUp() = deleteTestKey()

    @After
    fun tearDown() = deleteTestKey()

    @Test
    fun keyIsCreatedOnFirstUse() {
        val result = KeystoreSecretKeyProvider(alias, NoOpLogger).key()
        assertTrue(result is StorageResult.Success)
    }

    @Test
    fun dataRoundTripsOnTheDevice() {
        val cipher = newCipher()
        val sealed = cipher.encrypt(plain).valueOrFail()
        assertArrayEquals(plain, cipher.decrypt(sealed).valueOrFail())
    }

    @Test
    fun theSameKeyIsReusedByANewProvider() {
        val sealed = newCipher().encrypt(plain).valueOrFail()
        assertArrayEquals(plain, newCipher().decrypt(sealed).valueOrFail())
    }

    @Test
    fun twoEncryptionsOfTheSameDataDiffer() {
        val cipher = newCipher()
        val first = cipher.encrypt(plain).valueOrFail()
        val second = cipher.encrypt(plain).valueOrFail()
        assertFalse(first.contentEquals(second))
    }

    @Test
    fun alteredDataFailsToDecrypt() {
        val cipher = newCipher()
        val sealed = cipher.encrypt(plain).valueOrFail()
        sealed[sealed.size - 1] = (sealed.last() + 1).toByte()
        assertEquals(StorageResult.Failure, cipher.decrypt(sealed))
    }
}

/** Returns the value of a success, and fails the test if this is anything else. */
private fun <T> StorageResult<T>.valueOrFail(): T =
    (this as? StorageResult.Success)?.value
        ?: throw AssertionError("Expected Success but was $this")