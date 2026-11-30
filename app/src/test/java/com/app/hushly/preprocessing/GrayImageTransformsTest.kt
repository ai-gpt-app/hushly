package com.app.hushly.preprocessing

import com.app.hushly.model.GrayImage
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GrayImageTransformsTest {

    private val image = GrayImage(3, 2, intArrayOf(1, 2, 3, 4, 5, 6))

    @Test
    fun `pixel values come row by row`() {
        assertArrayEquals(intArrayOf(1, 2, 3, 4, 5, 6), image.pixelValues())
    }

    @Test
    fun `changing the returned array does not change the image`() {
        image.pixelValues()[0] = 99
        assertEquals(1, image.pixelAt(0, 0))
    }

    @Test
    fun `mapPixels applies the function and keeps the size`() {
        val result = image.mapPixels { it * 10 }
        assertEquals(3, result.width)
        assertEquals(2, result.height)
        assertArrayEquals(intArrayOf(10, 20, 30, 40, 50, 60), result.pixelValues())
    }

    @Test
    fun `mapPixels leaves the original unchanged`() {
        image.mapPixels { 0 }
        assertEquals(6, image.pixelAt(2, 1))
    }

    @Test
    fun `mapPixels rejects a result above 255`() {
        assertThrows(IllegalArgumentException::class.java) { image.mapPixels { 256 } }
    }
}