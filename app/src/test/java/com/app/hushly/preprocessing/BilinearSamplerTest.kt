package com.app.hushly.preprocessing

import com.app.hushly.model.GrayImage
import org.junit.Assert.assertEquals
import org.junit.Test

class BilinearSamplerTest {

    /** Pixels are 0 and 100 on the top row, 200 and 40 on the bottom row. */
    private val image = GrayImage(2, 2, intArrayOf(0, 100, 200, 40))

    private fun sample(x: Float, y: Float) = BilinearSampler.sample(image, x, y)

    @Test
    fun `a pixel centre gives exactly that pixel`() {
        assertEquals(0, sample(0.5f, 0.5f))
        assertEquals(100, sample(1.5f, 0.5f))
        assertEquals(200, sample(0.5f, 1.5f))
        assertEquals(40, sample(1.5f, 1.5f))
    }

    @Test
    fun `halfway between two horizontal pixels gives their average`() {
        assertEquals(50, sample(1f, 0.5f))
    }

    @Test
    fun `halfway between two vertical pixels gives their average`() {
        assertEquals(100, sample(0.5f, 1f))
    }

    @Test
    fun `the middle of all four pixels gives their average`() {
        assertEquals(85, sample(1f, 1f))
    }

    @Test
    fun `positions at the image corner reuse the edge pixel`() {
        assertEquals(0, sample(0f, 0f))
        assertEquals(40, sample(2f, 2f))
    }

    @Test
    fun `positions at the right edge reuse the edge pixel`() {
        assertEquals(100, sample(2f, 0.5f))
    }
}