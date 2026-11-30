package com.app.hushly.storage.pin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LockoutStateTest {

    @Test
    fun `NONE has no failures and no lock`() {
        assertEquals(0, LockoutState.NONE.failedAttempts)
        assertEquals(0L, LockoutState.NONE.lockedUntilMillis)
    }

    @Test
    fun `rejects negative failed attempts`() {
        assertThrows(IllegalArgumentException::class.java) { LockoutState(-1, 0L) }
    }

    @Test
    fun `rejects a negative lock end`() {
        assertThrows(IllegalArgumentException::class.java) { LockoutState(0, -1L) }
    }
}