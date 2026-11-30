package com.app.hushly.storage.crypto

import com.app.hushly.storage.result.StorageResult
import javax.crypto.SecretKey
import javax.crypto.spec.SecretKeySpec

/** Test key provider with a fixed in-memory key. With a null [secret] it always fails. */
internal class FakeSecretKeyProvider(private val secret: SecretKey?) : SecretKeyProvider {

    override fun key(): StorageResult<SecretKey> =
        if (secret == null) StorageResult.Failure else StorageResult.Success(secret)
}

/** Builds a 256-bit AES key whose bytes all equal [fill]. Different fills give different keys. */
internal fun testKey(fill: Int): SecretKey = SecretKeySpec(ByteArray(32) { fill.toByte() }, "AES")