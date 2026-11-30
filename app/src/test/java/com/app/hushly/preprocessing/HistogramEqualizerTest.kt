package com.app.hushly.preprocessing

import com.app.hushly.model.GrayImage
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class HistogramEqualizerTest {

    private val equalizer = HistogramEqualizer()

    private fun equalize(width: Int, height: Int, vararg pixels: Int): IntArray =
        equalizer.apply(GrayImage(width, height, pixels)).pixelValues()

    @Test
    fun `two by two image gives the hand-computed result`() {
        assertArrayEquals(intArrayOf(0, 0, 128, 255), equalize(2, 2, 0, 0, 100, 200))
    }

    @Test
    fun `repeated levels give the hand-computed result`() {
        val result = equalize(3, 2, 10, 10, 10, 20, 20, 30)
        assertArrayEquals(intArrayOf(0, 0, 0, 170, 170, 255), result)
    }

    @Test
    fun `a narrow range is spread over the full range`() {
        assertArrayEquals(intArrayOf(0, 85, 170, 255), equalize(4, 1, 100, 110, 120, 130))
    }

    @Test
    fun `a flat image is unchanged`() {
        assertArrayEquals(IntArray(9) { 80 }, equalize(3, 3, *IntArray(9) { 80 }))
    }

    @Test
    fun `a single pixel image is unchanged`() {
        assertArrayEquals(intArrayOf(42), equalize(1, 1, 42))
    }

    @Test
    fun `keeps the image size`() {
        val result = equalizer.apply(GrayImage(4, 1, intArrayOf(1, 2, 3, 4)))
        assertEquals(4, result.width)
        assertEquals(1, result.height)
    }

    @Test
    fun `darker pixels never become brighter than lighter ones`() {
        val result = equalize(5, 1, 30, 10, 50, 10, 40)
        assertEquals(true, result[1] <= result[0] && result[0] <= result[4] && result[4] <= result[2])
    }
}