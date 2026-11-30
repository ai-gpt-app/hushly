package com.app.hushly.storage.pin

/**
 * How many wrong PINs came in a row, and until when the PIN is locked.
 *
 * @param failedAttempts wrong PINs in a row
 * @param lockedUntilMillis time on the app's [com.app.hushly.clock.Clock] when the lock ends,
 *     or 0 when there is none
 * @throws IllegalArgumentException if a value is negative
 */
internal data class LockoutState(val failedAttempts: Int, val lockedUntilMillis: Long) {

    init {
        require(failedAttempts >= 0) { "Failed attempts must not be negative" }
        require(lockedUntilMillis >= 0L) { "Lock end must not be negative" }
    }

    companion object {
        /** No wrong tries and no lock. */
        val NONE = LockoutState(0, 0L)
    }
}