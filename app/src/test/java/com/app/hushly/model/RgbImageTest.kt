package com.app.hushly.model

import org.junit.Assert.assertArrayEquals
import org.junit.Test

class RgbImageTest {

    /** 1 2 3 over 4 5 6. */
    private val image = RgbImage(3, 2, intArrayOf(1, 2, 3, 4, 5, 6))

    @Test
    fun `quarter turns move the pixels clockwise`() {
        assertArrayEquals(intArrayOf(4, 1, 5, 2, 6, 3), image.rotated(90).pixels)
        assertArrayEquals(intArrayOf(6, 5, 4, 3, 2, 1), image.rotated(180).pixels)
        assertArrayEquals(intArrayOf(3, 6, 2, 5, 1, 4), image.rotated(270).pixels)
    }
}
