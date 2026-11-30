package com.app.hushly.matching

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsecutiveMatchTrackerTest {

    private fun recordChildFrames(tracker: ConsecutiveMatchTracker, count: Int): Boolean =
            (1..count).map { tracker.record(MatchResult.Child) }.last()

    @Test
    fun `four child frames are not enough with the default count`() {
        assertFalse(recordChildFrames(ConsecutiveMatchTracker(), 4))
    }

    @Test
    fun `five child frames in a row confirm the child`() {
        assertTrue(recordChildFrames(ConsecutiveMatchTracker(), 5))
    }

    @Test
    fun `stays confirmed on further child frames`() {
        assertTrue(recordChildFrames(ConsecutiveMatchTracker(), 12))
    }

    @Test
    fun `one unknown frame breaks the streak`() {
        val tracker = ConsecutiveMatchTracker()
        recordChildFrames(tracker, 4)
        tracker.record(MatchResult.Unknown)
        assertFalse(recordChildFrames(tracker, 4))
    }

    @Test
    fun `a parent frame breaks the streak`() {
        val tracker = ConsecutiveMatchTracker()
        recordChildFrames(tracker, 4)
        tracker.record(MatchResult.Parent)
        assertFalse(tracker.record(MatchResult.Child))
    }

    @Test
    fun `losing the child after confirmation stops the confirmation`() {
        val tracker = ConsecutiveMatchTracker()
        recordChildFrames(tracker, 5)
        assertFalse(tracker.record(MatchResult.Unknown))
    }

    @Test
    fun `reset forgets earlier frames`() {
        val tracker = ConsecutiveMatchTracker()
        recordChildFrames(tracker, 4)
        tracker.reset()
        assertFalse(tracker.record(MatchResult.Child))
    }

    @Test
    fun `a custom required count is respected`() {
        assertTrue(recordChildFrames(ConsecutiveMatchTracker(2), 2))
    }

    @Test
    fun `rejects a required count below 1`() {
        assertThrows(IllegalArgumentException::class.java) { ConsecutiveMatchTracker(0) }
    }
}