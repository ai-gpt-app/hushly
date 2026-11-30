package com.app.hushly.storage.pin

import com.app.hushly.clock.FakeClock
import org.junit.Assert.assertEquals
import org.junit.Test

class PinAttemptPolicyTest {

    private val clock = FakeClock(1_000_000L)
    private val policy = PinAttemptPolicy(clock)

    private fun wrongTimes(count: Int): LockoutState =
        (1..count).fold(LockoutState.NONE) { state, _ -> policy.afterWrongPin(state) }

    @Test
    fun `a fresh state is not locked and has five free attempts`() {
        assertEquals(0L, policy.remainingLockMillis(LockoutState.NONE))
        assertEquals(5, policy.attemptsLeft(LockoutState.NONE))
    }

    @Test
    fun `the first four wrong PINs count but do not lock`() {
        assertEquals(LockoutState(1, 0L), wrongTimes(1))
        assertEquals(LockoutState(4, 0L), wrongTimes(4))
        assertEquals(0L, policy.remainingLockMillis(wrongTimes(4)))
    }

    @Test
    fun `attempts left count down to zero`() {
        assertEquals(3, policy.attemptsLeft(wrongTimes(2)))
        assertEquals(1, policy.attemptsLeft(wrongTimes(4)))
        assertEquals(0, policy.attemptsLeft(wrongTimes(5)))
        assertEquals(0, policy.attemptsLeft(wrongTimes(9)))
    }

    @Test
    fun `the fifth wrong PIN locks for one minute`() {
        assertEquals(LockoutState(5, 1_060_000L), wrongTimes(5))
    }

    @Test
    fun `each further wrong PIN doubles the lock`() {
        assertEquals(LockoutState(6, 1_120_000L), wrongTimes(6))
        assertEquals(LockoutState(7, 1_240_000L), wrongTimes(7))
        assertEquals(LockoutState(8, 1_480_000L), wrongTimes(8))
    }

    @Test
    fun `the lock is capped at fifteen minutes`() {
        assertEquals(LockoutState(9, 1_900_000L), wrongTimes(9))
        assertEquals(LockoutState(10, 1_900_000L), wrongTimes(10))
    }

    @Test
    fun `endless wrong PINs neither overflow nor lock longer than the cap`() {
        assertEquals(LockoutState(15, 1_900_000L), wrongTimes(100))
    }

    @Test
    fun `the remaining lock shrinks as time passes`() {
        val locked = wrongTimes(5)
        assertEquals(60_000L, policy.remainingLockMillis(locked))
        clock.advanceMillis(30_000L)
        assertEquals(30_000L, policy.remainingLockMillis(locked))
    }

    @Test
    fun `one millisecond before the end the lock still holds`() {
        val locked = wrongTimes(5)
        clock.advanceMillis(59_999L)
        assertEquals(1L, policy.remainingLockMillis(locked))
    }

    @Test
    fun `exactly at the end the lock is over`() {
        val locked = wrongTimes(5)
        clock.advanceMillis(60_000L)
        assertEquals(0L, policy.remainingLockMillis(locked))
    }

    @Test
    fun `a lock far in the future is cut to fifteen minutes`() {
        val remote = LockoutState(5, 37_000_000L)
        assertEquals(900_000L, policy.remainingLockMillis(remote))
    }
}