package com.app.hushly.matching

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ChiSquareDistanceTest {

    private fun distance(first: FloatArray, second: FloatArray) =
        ChiSquareDistance.distance(vectorOf(*first), vectorOf(*second))

    @Test
    fun `identical vectors are at distance zero`() {
        assertEquals(0f, distance(floatArrayOf(0.2f, 0.8f), floatArrayOf(0.2f, 0.8f)), 0f)
    }

    @Test
    fun `completely different histograms give the hand-computed distance 2`() {
        assertEquals(2f, distance(floatArrayOf(1f, 0f), floatArrayOf(0f, 1f)), 0f)
    }

    @Test
    fun `mixed values give the hand-computed distance`() {
        val result = distance(floatArrayOf(0.5f, 0.5f), floatArrayOf(0.25f, 0.75f))
        assertEquals(0.1333333f, result, 1e-6f)
    }

    @Test
    fun `positions where both values are zero are skipped`() {
        val result = distance(floatArrayOf(0f, 1f), floatArrayOf(0f, 0.5f))
        assertEquals(0.1666667f, result, 1e-6f)
    }

    @Test
    fun `all-zero vectors are at distance zero and not NaN`() {
        assertEquals(0f, distance(floatArrayOf(0f, 0f), floatArrayOf(0f, 0f)), 0f)
    }

    @Test
    fun `distance is the same in both directions`() {
        val first = floatArrayOf(0.1f, 0.6f, 0.3f)
        val second = floatArrayOf(0.4f, 0.4f, 0.2f)
        assertEquals(distance(first, second), distance(second, first), 0f)
    }

    @Test
    fun `rejects vectors of different sizes`() {
        assertThrows(IllegalArgumentException::class.java) {
            distance(floatArrayOf(1f), floatArrayOf(1f, 2f))
        }
    }
}