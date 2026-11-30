package com.app.hushly.storage.pin

import com.app.hushly.config.Config
import com.app.hushly.logger.Logger
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.andThen
import java.security.GeneralSecurityException
import java.security.MessageDigest
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Hashes PINs with salted PBKDF2 (HMAC-SHA256) and compares hashes in constant time.
 *
 * @param iterations rounds of hashing, at least 1. More rounds make guessing slower.
 * @throws IllegalArgumentException if [iterations] is below 1
 */
internal class Pbkdf2PinHasher(
    private val logger: Logger,
    private val iterations: Int = Config.PIN_ITERATIONS,
) {
    init {
        require(iterations >= 1) { "Iterations must be at least 1" }
    }

    /**
     * Returns the hash of [pin] with [salt], or Failure. [pin] is not changed.
     *
     * @throws IllegalArgumentException if [salt] is empty
     */
    fun hash(pin: CharArray, salt: ByteArray): StorageResult<ByteArray> {
        val spec = PBEKeySpec(pin, salt, iterations, Config.PIN_HASH_BITS)
        return try {
            val factory = SecretKeyFactory.getInstance(Config.PIN_HASH_ALGORITHM)
            StorageResult.Success(factory.generateSecret(spec).encoded)
        } catch (error: GeneralSecurityException) {
            logger.error(TAG, error)
            StorageResult.Failure
        } finally {
            spec.clearPassword()
        }
    }

    /** Returns whether [pin] matches [credential], or Failure if hashing failed. */
    fun matches(pin: CharArray, credential: PinCredential): StorageResult<Boolean> =
        hash(pin, credential.salt).andThen { computed ->
            StorageResult.Success(MessageDigest.isEqual(computed, credential.hash))
        }

    private companion object {
        const val TAG = "Pbkdf2PinHasher"
    }
}