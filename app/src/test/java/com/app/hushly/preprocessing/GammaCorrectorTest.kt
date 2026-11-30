package com.app.hushly.preprocessing

import com.app.hushly.config.Config
import com.app.hushly.model.GrayImage
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class GammaCorrectorTest {

    private fun correct(gamma: Float, vararg pixels: Int): IntArray =
        GammaCorrector(gamma).apply(GrayImage(pixels.size, 1, pixels)).pixelValues()

    @Test
    fun `gamma 1 leaves the image unchanged`() {
        assertArrayEquals(intArrayOf(0, 51, 128, 255), correct(1f, 0, 51, 128, 255))
    }

    @Test
    fun `gamma below 1 brightens, with hand-computed values`() {
        assertArrayEquals(intArrayOf(0, 114, 255), correct(0.5f, 0, 51, 255))
    }

    @Test
    fun `gamma above 1 darkens, with hand-computed values`() {
        assertArrayEquals(intArrayOf(10, 64), correct(2f, 51, 128))
    }

    @Test
    fun `keeps the image size`() {
        val image = GrayImage(4, 3, IntArray(12) { it * 20 })
        val result = GammaCorrector(0.5f).apply(image)
        assertEquals(4, result.width)
        assertEquals(3, result.height)
    }

    @Test
    fun `default gamma comes from Config`() {
        val image = GrayImage(3, 1, intArrayOf(10, 100, 200))
        val expected = GammaCorrector(Config.GAMMA_VALUE).apply(image).pixelValues()
        assertArrayEquals(expected, GammaCorrector().apply(image).pixelValues())
    }

    @Test
    fun `rejects gamma zero`() {
        assertThrows(IllegalArgumentException::class.java) { GammaCorrector(0f) }
    }

    @Test
    fun `rejects a negative gamma`() {
        assertThrows(IllegalArgumentException::class.java) { GammaCorrector(-1f) }
    }

    @Test
    fun `rejects gamma that is not a number`() {
        assertThrows(IllegalArgumentException::class.java) { GammaCorrector(Float.NaN) }
    }

    @Test
    fun `rejects infinite gamma`() {
        assertThrows(IllegalArgumentException::class.java) {
            GammaCorrector(Float.POSITIVE_INFINITY)
        }
    }
}