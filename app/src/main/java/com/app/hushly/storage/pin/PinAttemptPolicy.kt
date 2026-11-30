package com.app.hushly.storage.pin

import com.app.hushly.clock.Clock
import com.app.hushly.config.Config

/**
 * The lockout rules. The first 5 wrong PINs in a row are free. The 5th starts a 1-minute
 * lock, and each further wrong PIN doubles it, up to 15 minutes. A right PIN starts over.
 */
internal class PinAttemptPolicy(private val clock: Clock) {

    /**
     * Returns how long [state] still locks the PIN, or 0. Never more than the longest lock,
     * so a lock saved before a reboot, when the clock restarted, cannot last for hours.
     */
    fun remainingLockMillis(state: LockoutState): Long {
        val remaining = state.lockedUntilMillis - clock.elapsedRealtimeMillis()
        return remaining.coerceIn(0L, MAX_LOCK_MILLIS)
    }

    /** Returns how many more wrong PINs are free before a lock starts. */
    fun attemptsLeft(state: LockoutState): Int =
        (Config.LOCKOUT_FREE_ATTEMPTS - state.failedAttempts).coerceAtLeast(0)

    /** Returns [state] after one more wrong PIN, starting or lengthening the lock if due. */
    fun afterWrongPin(state: LockoutState): LockoutState {
        val failed = minOf(state.failedAttempts, MAX_TRACKED_FAILURES - 1) + 1
        val lockedUntil = if (failed >= Config.LOCKOUT_FREE_ATTEMPTS) {
            clock.elapsedRealtimeMillis() + lockMillisFor(failed)
        } else {
            state.lockedUntilMillis
        }
        return LockoutState(failed, lockedUntil)
    }

    private fun lockMillisFor(failed: Int): Long {
        val doublings = (failed - Config.LOCKOUT_FREE_ATTEMPTS)
            .coerceIn(0, Config.LOCKOUT_MAX_DOUBLINGS)
        val minutes = (Config.LOCKOUT_BASE_MINUTES.toLong() shl doublings)
            .coerceAtMost(Config.LOCKOUT_MAX_MINUTES.toLong())
        return minutes * Config.MILLIS_PER_MINUTE
    }

    private companion object {
        /** Counting further adds nothing, because the lock is already at its cap. */
        const val MAX_TRACKED_FAILURES =
            Config.LOCKOUT_FREE_ATTEMPTS + Config.LOCKOUT_MAX_DOUBLINGS

        const val MAX_LOCK_MILLIS = Config.LOCKOUT_MAX_MINUTES * Config.MILLIS_PER_MINUTE
    }
}