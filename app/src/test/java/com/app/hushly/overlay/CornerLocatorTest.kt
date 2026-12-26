package com.app.hushly.overlay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CornerLocatorTest {

    private fun at(x: Float, y: Float) = CornerLocator.cornerAt(x, y, 100, 200)

    @Test
    fun `each corner is found, edges included`() {
        assertEquals(ScreenCorner.TopLeft, at(25f, 50f))
        assertEquals(ScreenCorner.TopRight, at(75f, 0f))
        assertEquals(ScreenCorner.BottomRight, at(99f, 150f))
        assertEquals(ScreenCorner.BottomLeft, at(0f, 199f))
    }

    @Test
    fun `the middle and the edges between corners are not corners`() {
        assertNull(at(50f, 100f))
        assertNull(at(50f, 0f))
        assertNull(at(0f, 100f))
    }
}
