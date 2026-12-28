package com.app.hushly.matching

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchWindowTrackerTest {

    private val tracker = MatchWindowTracker()

    private fun record(pattern: String): Boolean =
        pattern.map { tracker.record(if (it == 'c') MatchResult.Child else MatchResult.Unknown) }
            .last()

    @Test
    fun `five of the last eight confirm the child`() {
        assertFalse(record("cccc"))
        assertTrue(record("uuuc"))
    }

    @Test
    fun `four matches among misses are not enough`() {
        assertFalse(record("cucucuuc"))
    }

    @Test
    fun `old matches leave the window`() {
        record("ccccuuuu")
        assertFalse(record("c"))
        assertEquals(4, tracker.matchCount)
    }

    @Test
    fun `a miss never confirms`() {
        assertFalse(record("cccccu"))
    }

    @Test
    fun `reset forgets earlier frames`() {
        record("cccc")
        tracker.reset()
        assertFalse(record("c"))
    }

    @Test
    fun `an impossible count is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { MatchWindowTracker(0) }
        assertThrows(IllegalArgumentException::class.java) { MatchWindowTracker(9, 8) }
    }
}
