package com.app.hushly.overlay

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrokenLookTest {

    @Test
    fun `all twelve looks appear and none twice in a row`() {
        val picker = LookPicker(Random(1))
        val seen = List(1_000) { picker.next() }.map { it.style to it.variant }
        assertEquals(12, seen.toSet().size)
        assertTrue(seen.zipWithNext().all { it.first != it.second })
    }

    @Test
    fun `the damage spreads once and then stays`() {
        assertEquals(0f, BreakTimeline.growth(0), 0f)
        assertEquals(1f, BreakTimeline.growth(5_000), 0f)
    }
}
