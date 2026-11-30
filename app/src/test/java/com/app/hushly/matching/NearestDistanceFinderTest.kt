package com.app.hushly.matching

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class NearestDistanceFinderTest {

    private val finder = NearestDistanceFinder(AbsoluteDifferenceMetric)

    @Test
    fun `returns the smallest distance`() {
        val templates = listOf(vectorOf(10f), vectorOf(4f), vectorOf(7f))
        assertEquals(1f, finder.nearest(vectorOf(5f), templates), 0f)
    }

    @Test
    fun `single template gives its distance`() {
        assertEquals(3f, finder.nearest(vectorOf(5f), listOf(vectorOf(2f))), 0f)
    }

    @Test
    fun `rejects an empty template list`() {
        assertThrows(IllegalArgumentException::class.java) {
            finder.nearest(vectorOf(5f), emptyList())
        }
    }
}