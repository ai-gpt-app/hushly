package com.app.hushly.storage.pin

import com.app.hushly.config.Config

/**
 * A salt and the hash of the PIN made with it. Both arrays are copied in and copied out.
 *
 * @throws IllegalArgumentException if either array has the wrong length
 */
internal class PinCredential(saltSource: ByteArray, hashSource: ByteArray) {

    private val saltBytes: ByteArray = saltSource.copyOf()
    private val hashBytes: ByteArray = hashSource.copyOf()

    init {
        require(saltBytes.size == Config.PIN_SALT_BYTES) { "Unexpected salt length" }
        require(hashBytes.size == Config.PIN_HASH_BYTES) { "Unexpected hash length" }
    }

    /** A copy of the salt. */
    val salt: ByteArray
        get() = saltBytes.copyOf()

    /** A copy of the hash. */
    val hash: ByteArray
        get() = hashBytes.copyOf()
}