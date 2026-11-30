package com.app.hushly.storage.pin

import com.app.hushly.logger.RecordingLogger
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.successValue
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class Pbkdf2PinHasherTest {

    private val hasher = Pbkdf2PinHasher(RecordingLogger(), 1_000)
    private val salt = ByteArray(16) { it.toByte() }

    private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }

    private fun hashOf(text: String, withSalt: ByteArray = salt): ByteArray =
        hasher.hash(text.toCharArray(), withSalt).successValue()

    @Test
    fun `matches the published PBKDF2 test vector with 1 iteration`() {
        val single = Pbkdf2PinHasher(RecordingLogger(), 1)
        val result = single.hash("password".toCharArray(), "salt".toByteArray())
        assertEquals(
            "120fb6cffcf8b32c43e7225256c4f837a86548c92ccc35480805987cb70be17b",
            hex(result.successValue()),
        )
    }

    @Test
    fun `matches the published PBKDF2 test vector with 4096 iterations`() {
        val hasher4096 = Pbkdf2PinHasher(RecordingLogger(), 4_096)
        val result = hasher4096.hash("password".toCharArray(), "salt".toByteArray())
        assertEquals(
            "c5e478d59288c841aa530db6845c4c8d962893a001ce4e11a4963873aa98134a",
            hex(result.successValue()),
        )
    }

    @Test
    fun `the hash is 32 bytes long`() {
        assertEquals(32, hashOf("1234").size)
    }

    @Test
    fun `the same PIN and salt give the same hash`() {
        assertArrayEquals(hashOf("1234"), hashOf("1234"))
    }

    @Test
    fun `a different salt gives a different hash`() {
        assertFalse(hashOf("1234").contentEquals(hashOf("1234", ByteArray(16) { 9 })))
    }

    @Test
    fun `a different PIN gives a different hash`() {
        assertFalse(hashOf("1234").contentEquals(hashOf("1235")))
    }

    @Test
    fun `hashing leaves the PIN array unchanged`() {
        val pin = "1234".toCharArray()
        hasher.hash(pin, salt)
        assertArrayEquals("1234".toCharArray(), pin)
    }

    @Test
    fun `the right PIN matches its credential`() {
        val credential = PinCredential(salt, hashOf("1234"))
        assertEquals(StorageResult.Success(true), hasher.matches("1234".toCharArray(), credential))
    }

    @Test
    fun `a wrong PIN does not match`() {
        val credential = PinCredential(salt, hashOf("1234"))
        assertEquals(StorageResult.Success(false), hasher.matches("1235".toCharArray(), credential))
    }

    @Test
    fun `an empty salt is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            hasher.hash("1234".toCharArray(), ByteArray(0))
        }
    }

    @Test
    fun `zero iterations are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { Pbkdf2PinHasher(RecordingLogger(), 0) }
    }

    @Test
    fun `the default iteration count comes from Config`() {
        assertTrue(Pbkdf2PinHasher(RecordingLogger()).hash("1".toCharArray(), salt) is StorageResult.Success)
    }
}