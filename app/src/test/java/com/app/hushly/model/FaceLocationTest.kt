package com.app.hushly.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Test

class FaceLocationTest {

    @Test
    fun `keeps the box`() {
        val location = FaceLocation(5, 6, 70, 80)
        assertEquals(5, location.left)
        assertEquals(6, location.top)
        assertEquals(70, location.width)
        assertEquals(80, location.height)
    }

    @Test
    fun `eyes default to not detected`() {
        assertNull(FaceLocation(0, 0, 10, 10).eyes)
    }

    @Test
    fun `keeps the eyes when given`() {
        val eyes = EyePair(Point(1f, 1f), Point(5f, 1f))
        assertSame(eyes, FaceLocation(0, 0, 10, 10, eyes).eyes)
    }

    @Test
    fun `rejects zero width`() {
        assertThrows(IllegalArgumentException::class.java) { FaceLocation(0, 0, 0, 10) }
    }

    @Test
    fun `rejects zero height`() {
        assertThrows(IllegalArgumentException::class.java) { FaceLocation(0, 0, 10, 0) }
    }

    @Test
    fun `rejects a negative size`() {
        assertThrows(IllegalArgumentException::class.java) { FaceLocation(0, 0, -5, 10) }
    }
}