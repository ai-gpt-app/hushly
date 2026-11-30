package com.app.hushly.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GrayImageTest {

    private val sixPixels = intArrayOf(1, 2, 3, 4, 5, 6)

    @Test
    fun `stores width and height`() {
        val image = GrayImage(3, 2, sixPixels)
        assertEquals(3, image.width)
        assertEquals(2, image.height)
    }

    @Test
    fun `reads pixels row by row`() {
        val image = GrayImage(3, 2, sixPixels)
        assertEquals(1, image.pixelAt(0, 0))
        assertEquals(3, image.pixelAt(2, 0))
        assertEquals(4, image.pixelAt(0, 1))
        assertEquals(6, image.pixelAt(2, 1))
    }

    @Test
    fun `accepts a single pixel image`() {
        assertEquals(255, GrayImage(1, 1, intArrayOf(255)).pixelAt(0, 0))
    }

    @Test
    fun `is not changed when the source array changes later`() {
        val source = intArrayOf(10, 20, 30, 40)
        val image = GrayImage(2, 2, source)
        source[0] = 99
        assertEquals(10, image.pixelAt(0, 0))
    }

    @Test
    fun `rejects zero width`() {
        assertThrows(IllegalArgumentException::class.java) {
            GrayImage(0, 1, IntArray(0))
        }
    }

    @Test
    fun `rejects zero height`() {
        assertThrows(IllegalArgumentException::class.java) {
            GrayImage(1, 0, IntArray(0))
        }
    }

    @Test
    fun `rejects a pixel count that does not match the size`() {
        assertThrows(IllegalArgumentException::class.java) {
            GrayImage(2, 2, intArrayOf(1, 2, 3))
        }
    }

    @Test
    fun `rejects a pixel value above 255`() {
        assertThrows(IllegalArgumentException::class.java) {
            GrayImage(1, 1, intArrayOf(256))
        }
    }

    @Test
    fun `rejects a negative pixel value`() {
        assertThrows(IllegalArgumentException::class.java) {
            GrayImage(1, 1, intArrayOf(-1))
        }
    }

    @Test
    fun `rejects x outside the image`() {
        val image = GrayImage(3, 2, sixPixels)
        assertThrows(IllegalArgumentException::class.java) { image.pixelAt(3, 0) }
    }

    @Test
    fun `rejects y outside the image`() {
        val image = GrayImage(3, 2, sixPixels)
        assertThrows(IllegalArgumentException::class.java) { image.pixelAt(0, -1) }
    }
}