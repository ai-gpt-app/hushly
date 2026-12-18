package com.app.hushly.camera

import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class AspectRatioTest {

    private fun isSimilar(first: ImageSize, second: ImageSize, max: Float = 0.02f) =
        AspectRatio.isSimilar(first, second, max)

    @Test
    fun `the same shape at different sizes is similar`() {
        assertTrue(isSimilar(ImageSize(320, 240), ImageSize(4000, 3000)))
        assertTrue(isSimilar(ImageSize(320, 240), ImageSize(4032, 3024)))
    }

    @Test
    fun `a different shape is not similar`() {
        assertFalse(isSimilar(ImageSize(320, 240), ImageSize(4000, 2250)))
    }

    @Test
    fun `a small difference inside the limit is similar`() {
        assertTrue(isSimilar(ImageSize(100, 100), ImageSize(102, 100)))
    }

    @Test
    fun `a difference above the limit is not similar`() {
        assertFalse(isSimilar(ImageSize(100, 100), ImageSize(103, 100)))
    }

    @Test
    fun `a difference exactly at the limit is similar`() {
        assertTrue(isSimilar(ImageSize(100, 100), ImageSize(200, 100), 0.5f))
    }

    @Test
    fun `a difference just above the limit is not similar`() {
        assertFalse(isSimilar(ImageSize(100, 100), ImageSize(300, 100), 0.5f))
    }

    @Test
    fun `the order of the two sizes does not matter`() {
        val first = ImageSize(100, 100)
        val second = ImageSize(103, 100)
        assertTrue(isSimilar(first, second) == isSimilar(second, first))
    }

    @Test
    fun `a negative limit is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            isSimilar(ImageSize(1, 1), ImageSize(1, 1), -0.1f)
        }
    }
}