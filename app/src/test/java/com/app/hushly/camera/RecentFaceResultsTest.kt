package com.app.hushly.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentFaceResultsTest {

    private val faceA = HardwareFace(0, 0, 10, 10, null, null, 90)
    private val faceB = HardwareFace(5, 5, 20, 20, null, null, 80)
    private val results = RecentFaceResults(capacity = 3, maxGapNanos = 100L)

    @Test
    fun `an empty buffer gives no faces`() {
        assertTrue(results.nearest(5L).isEmpty())
    }

    @Test
    fun `an exact timestamp returns its faces`() {
        results.add(1_000L, listOf(faceA))
        assertEquals(listOf(faceA), results.nearest(1_000L))
    }

    @Test
    fun `the closest of two results wins`() {
        results.add(1_000L, listOf(faceA))
        results.add(1_200L, listOf(faceB))
        assertEquals(listOf(faceA), results.nearest(1_080L))
        assertEquals(listOf(faceB), results.nearest(1_130L))
    }

    @Test
    fun `a gap exactly at the limit is accepted`() {
        results.add(1_000L, listOf(faceA))
        assertEquals(listOf(faceA), results.nearest(1_100L))
        assertEquals(listOf(faceA), results.nearest(900L))
    }

    @Test
    fun `a gap one over the limit gives no faces`() {
        results.add(1_000L, listOf(faceA))
        assertTrue(results.nearest(1_101L).isEmpty())
    }

    @Test
    fun `a tie goes to the older result`() {
        results.add(1_000L, listOf(faceA))
        results.add(1_100L, listOf(faceB))
        assertEquals(listOf(faceA), results.nearest(1_050L))
    }

    @Test
    fun `the oldest result is dropped when full`() {
        listOf(1_000L, 2_000L, 3_000L, 4_000L).forEachIndexed { index, time ->
            results.add(time, listOf(if (index % 2 == 0) faceA else faceB))
        }
        assertTrue(results.nearest(1_000L).isEmpty())
        assertEquals(listOf(faceB), results.nearest(2_000L))
    }

    @Test
    fun `a result without faces gives no faces`() {
        results.add(1_000L, emptyList())
        assertTrue(results.nearest(1_000L).isEmpty())
    }

    @Test
    fun `clearing forgets everything`() {
        results.add(1_000L, listOf(faceA))
        results.clear()
        assertTrue(results.nearest(1_000L).isEmpty())
    }

    @Test
    fun `the stored list is a copy`() {
        val source = mutableListOf(faceA)
        results.add(1_000L, source)
        source.clear()
        assertEquals(listOf(faceA), results.nearest(1_000L))
    }

    @Test
    fun `the default settings work`() {
        val defaults = RecentFaceResults()
        defaults.add(1L, listOf(faceA))
        assertEquals(listOf(faceA), defaults.nearest(1L))
    }

    @Test
    fun `a capacity below 1 is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { RecentFaceResults(0, 100L) }
    }

    @Test
    fun `a negative gap is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { RecentFaceResults(3, -1L) }
    }
}