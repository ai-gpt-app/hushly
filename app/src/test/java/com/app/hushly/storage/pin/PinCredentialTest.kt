package com.app.hushly.storage.pin

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PinCredentialTest {

    private fun salt() = ByteArray(16) { it.toByte() }
    private fun hash() = ByteArray(32) { (it + 100).toByte() }

    @Test
    fun `keeps the salt and the hash`() {
        val credential = PinCredential(salt(), hash())
        assertArrayEquals(salt(), credential.salt)
        assertArrayEquals(hash(), credential.hash)
    }

    @Test
    fun `is not changed when the source arrays change later`() {
        val saltSource = salt()
        val credential = PinCredential(saltSource, hash())
        saltSource[0] = 99
        assertArrayEquals(salt(), credential.salt)
    }

    @Test
    fun `is not changed when a returned array is changed`() {
        val credential = PinCredential(salt(), hash())
        credential.hash[0] = 99
        assertArrayEquals(hash(), credential.hash)
    }

    @Test
    fun `rejects a salt of the wrong length`() {
        assertThrows(IllegalArgumentException::class.java) { PinCredential(ByteArray(15), hash()) }
    }

    @Test
    fun `rejects a hash of the wrong length`() {
        assertThrows(IllegalArgumentException::class.java) { PinCredential(salt(), ByteArray(31)) }
    }
}