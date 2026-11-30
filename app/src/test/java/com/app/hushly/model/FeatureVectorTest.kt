package com.app.hushly.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class FeatureVectorTest {

    @Test
    fun `size equals the number of values`() {
        assertEquals(3, FeatureVector(floatArrayOf(0.1f, 0.2f, 0.3f)).size)
    }

    @Test
    fun `returns values by index`() {
        val vector = FeatureVector(floatArrayOf(0.5f, 0.25f))
        assertEquals(0.5f, vector.valueAt(0), 0f)
        assertEquals(0.25f, vector.valueAt(1), 0f)
    }

    @Test
    fun `is not changed when the source array changes later`() {
        val source = floatArrayOf(1f, 2f)
        val vector = FeatureVector(source)
        source[0] = 9f
        assertEquals(1f, vector.valueAt(0), 0f)
    }

    @Test
    fun `rejects an empty vector`() {
        assertThrows(IllegalArgumentException::class.java) {
            FeatureVector(FloatArray(0))
        }
    }

    @Test
    fun `rejects a negative index`() {
        val vector = FeatureVector(floatArrayOf(1f))
        assertThrows(IllegalArgumentException::class.java) { vector.valueAt(-1) }
    }

    @Test
    fun `rejects an index equal to the size`() {
        val vector = FeatureVector(floatArrayOf(1f))
        assertThrows(IllegalArgumentException::class.java) { vector.valueAt(1) }
    }
}