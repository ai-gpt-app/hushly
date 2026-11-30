package com.app.hushly.matching

import com.app.hushly.config.Config
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MatchThresholdsTest {

    @Test
    fun `uses the default margin ratio from Config`() {
        assertEquals(Config.MATCH_MARGIN_RATIO, MatchThresholds(1f, 1f).marginRatio, 0f)
    }

    @Test
    fun `accepts zero distances and a ratio of exactly 1`() {
        assertEquals(1f, MatchThresholds(0f, 0f, 1f).marginRatio, 0f)
    }

    @Test
    fun `rejects a negative child distance`() {
        assertThrows(IllegalArgumentException::class.java) { MatchThresholds(-0.1f, 1f) }
    }

    @Test
    fun `rejects a negative parent distance`() {
        assertThrows(IllegalArgumentException::class.java) { MatchThresholds(1f, -0.1f) }
    }

    @Test
    fun `rejects a distance that is not a number`() {
        assertThrows(IllegalArgumentException::class.java) { MatchThresholds(Float.NaN, 1f) }
    }

    @Test
    fun `rejects a margin ratio below 1`() {
        assertThrows(IllegalArgumentException::class.java) { MatchThresholds(1f, 1f, 0.9f) }
    }
}