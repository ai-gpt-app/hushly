package com.app.hushly.storage.pin

import com.app.hushly.storage.result.StorageResult

/**
 * Keeps the parent PIN and counts wrong tries. The PIN itself is never stored, only a salted
 * hash. Both functions overwrite the array they are given with zeros before returning.
 */
internal interface PinRepository {

    /** Returns true if a PIN record exists. Storage that cannot be read counts as set. */
    fun isSet(): Boolean

    /**
     * Stores [pin] as the parent PIN and clears any lockout. The caller must have
     * authenticated the parent first, except during first-time setup.
     *
     * @throws IllegalArgumentException if [pin] is not [PinFormat] valid
     */
    fun setPin(pin: CharArray): StorageResult<Unit>

    /** Checks [pin]. A wrong PIN is counted, and too many in a row cause a lockout. */
    fun verify(pin: CharArray): PinCheckResult
}