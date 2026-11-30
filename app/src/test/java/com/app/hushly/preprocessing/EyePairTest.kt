package com.app.hushly.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EyePairTest {

    @Test
    fun `keeps both positions`() {
        val pair = EyePair(Point(10f, 20f), Point(50f, 22f))
        assertEquals(10f, pair.left.x, 0f)
        assertEquals(22f, pair.right.y, 0f)
    }

    @Test
    fun `accepts eyes one above the other`() {
        EyePair(Point(30f, 10f), Point(30f, 50f))
    }

    @Test
    fun `rejects both eyes at the same position`() {
        assertThrows(IllegalArgumentException::class.java) {
            EyePair(Point(10f, 10f), Point(10f, 10f))
        }
    }

    @Test
    fun `rejects a right eye that lies left of the left eye`() {
        assertThrows(IllegalArgumentException::class.java) {
            EyePair(Point(50f, 20f), Point(10f, 20f))
        }
    }
}