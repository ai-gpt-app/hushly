package com.app.hushly.detection

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class BoxTest {

    @Test
    fun `width and height come from the edges`() {
        val box = Box(10f, 20f, 40f, 90f)
        assertEquals(30f, box.width, 0f)
        assertEquals(70f, box.height, 0f)
    }

    @Test
    fun `negative edges are allowed`() {
        assertEquals(15f, Box(-10f, -5f, 5f, 5f).width, 0f)
    }

    @Test
    fun `rejects zero width`() {
        assertThrows(IllegalArgumentException::class.java) { Box(5f, 0f, 5f, 10f) }
    }

    @Test
    fun `rejects zero height`() {
        assertThrows(IllegalArgumentException::class.java) { Box(0f, 5f, 10f, 5f) }
    }

    @Test
    fun `rejects edges the wrong way round`() {
        assertThrows(IllegalArgumentException::class.java) { Box(10f, 0f, 0f, 10f) }
    }

    @Test
    fun `rejects a number that is not a number`() {
        assertThrows(IllegalArgumentException::class.java) { Box(Float.NaN, 0f, 10f, 10f) }
    }

    @Test
    fun `rejects an infinite edge`() {
        assertThrows(IllegalArgumentException::class.java) {
            Box(0f, 0f, Float.POSITIVE_INFINITY, 10f)
        }
    }
}