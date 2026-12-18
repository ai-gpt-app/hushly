package com.app.hushly.detection

import com.app.hushly.model.GrayImage
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GrayArgbConverterTest {

    @Test
    fun `an even width stays and an odd width loses one`() {
        assertEquals(320, GrayArgbConverter.evenWidth(320))
        assertEquals(320, GrayArgbConverter.evenWidth(321))
        assertEquals(2, GrayArgbConverter.evenWidth(2))
        assertEquals(2, GrayArgbConverter.evenWidth(3))
    }

    @Test
    fun `a width of 1 or 0 gives 0`() {
        assertEquals(0, GrayArgbConverter.evenWidth(1))
        assertEquals(0, GrayArgbConverter.evenWidth(0))
    }

    @Test
    fun `gray values become opaque colours with equal red, green and blue`() {
        val image = GrayImage(2, 2, intArrayOf(0, 255, 128, 1))
        val expected = intArrayOf(
            0xFF000000.toInt(),
            0xFFFFFFFF.toInt(),
            0xFF808080.toInt(),
            0xFF010101.toInt(),
        )
        assertArrayEquals(expected, GrayArgbConverter.toOpaqueGray(image, 2))
    }

    @Test
    fun `a narrower width leaves out the right columns`() {
        val image = GrayImage(3, 2, intArrayOf(1, 2, 3, 4, 5, 6))
        val expected = intArrayOf(
            0xFF010101.toInt(),
            0xFF020202.toInt(),
            0xFF040404.toInt(),
            0xFF050505.toInt(),
        )
        assertArrayEquals(expected, GrayArgbConverter.toOpaqueGray(image, 2))
    }

    @Test
    fun `the result has width times height colours`() {
        val image = GrayImage(4, 3, IntArray(12))
        assertEquals(12, GrayArgbConverter.toOpaqueGray(image, 4).size)
    }

    @Test
    fun `a width of zero is rejected`() {
        val image = GrayImage(2, 2, IntArray(4))
        assertThrows(IllegalArgumentException::class.java) {
            GrayArgbConverter.toOpaqueGray(image, 0)
        }
    }

    @Test
    fun `a width wider than the image is rejected`() {
        val image = GrayImage(2, 2, IntArray(4))
        assertThrows(IllegalArgumentException::class.java) {
            GrayArgbConverter.toOpaqueGray(image, 3)
        }
    }
}