package com.app.hushly.config

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfigTest {

    /** Verifies that the default remains at or above the allowed minimum. */
    @Test
    fun `default child limit is not below the minimum`() {
        assertTrue(Config.DEFAULT_CHILD_LIMIT_MINUTES >= Config.MIN_CHILD_LIMIT_MINUTES)
    }

    /** Verifies the default child limit. */
    @Test
    fun `default child limit is five minutes`() {
        assertEquals(5, Config.DEFAULT_CHILD_LIMIT_MINUTES)
    }

    /** Verifies the default cooldown. */
    @Test
    fun `default cooldown is ten minutes`() {
        assertEquals(10, Config.DEFAULT_COOLDOWN_MINUTES)
    }

    /** Verifies the minute-to-millisecond conversion. */
    @Test
    fun `one minute is sixty thousand milliseconds`() {
        assertEquals(60_000L, Config.MILLIS_PER_MINUTE)
    }
}