package com.app.hushly.overlay

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrokenLookTest {

    @Test
    fun `all twenty looks appear and none twice in a row`() {
        val picker = LookPicker(Random(1))
        val seen = List(1_000) { picker.next() }.map { it.style to it.variant }
        assertEquals(20, seen.toSet().size)
        assertTrue(seen.zipWithNext().all { it.first != it.second })
    }

    @Test
    fun `no second holds three flashes`() {
        val starts = (0L..3_000L).filter {
            BreakTimeline.isFlash(it) && !BreakTimeline.isFlash(it - 1)
        }
        assertTrue(starts.all { from -> starts.count { it in from until from + 1_000 } < 3 })
    }

    @Test
    fun `the animation settles`() {
        assertEquals(1f, BreakTimeline.growth(800), 0f)
        assertFalse(BreakTimeline.isSettled(1_289))
        assertTrue(BreakTimeline.isSettled(1_290))
    }
}
