package com.app.hushly.matching

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ChildMatchThresholdTest {

    @Test
    fun `keeps its value`() {
        assertEquals(2.5f, ChildMatchThreshold(2.5f).maxDistance, 0f)
    }

    @Test
    fun `zero is accepted`() {
        assertEquals(0f, ChildMatchThreshold(0f).maxDistance, 0f)
    }

    @Test
    fun `rejects a negative distance`() {
        assertThrows(IllegalArgumentException::class.java) { ChildMatchThreshold(-0.1f) }
    }

    @Test
    fun `rejects a distance that is not a number`() {
        assertThrows(IllegalArgumentException::class.java) { ChildMatchThreshold(Float.NaN) }
    }

    @Test
    fun `rejects an infinite distance`() {
        assertThrows(IllegalArgumentException::class.java) {
            ChildMatchThreshold(Float.POSITIVE_INFINITY)
        }
    }
}