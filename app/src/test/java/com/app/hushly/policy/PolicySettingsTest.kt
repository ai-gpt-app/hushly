package com.app.hushly.policy

import com.app.hushly.config.Config
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PolicySettingsTest {

    @Test
    fun `keeps both values`() {
        val settings = PolicySettings(7, 15)
        assertEquals(7, settings.childLimitMinutes)
        assertEquals(15, settings.cooldownMinutes)
    }

    @Test
    fun `the Config defaults are valid settings`() {
        PolicySettings(Config.DEFAULT_CHILD_LIMIT_MINUTES, Config.DEFAULT_COOLDOWN_MINUTES)
    }

    @Test
    fun `a limit of exactly the minimum is accepted`() {
        assertEquals(1, PolicySettings(1, 10).childLimitMinutes)
    }

    @Test
    fun `a very large limit is accepted because there is no upper cap`() {
        assertEquals(Int.MAX_VALUE, PolicySettings(Int.MAX_VALUE, 10).childLimitMinutes)
    }

    @Test
    fun `a cooldown of zero is accepted`() {
        assertEquals(0, PolicySettings(5, 0).cooldownMinutes)
    }

    @Test
    fun `rejects a limit below the minimum`() {
        assertThrows(IllegalArgumentException::class.java) { PolicySettings(0, 10) }
    }

    @Test
    fun `rejects a negative cooldown`() {
        assertThrows(IllegalArgumentException::class.java) { PolicySettings(5, -1) }
    }
}