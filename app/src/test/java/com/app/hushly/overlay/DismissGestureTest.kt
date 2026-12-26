package com.app.hushly.overlay

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DismissGestureTest {

    private val gesture = DismissGesture()

    private fun tap(corner: ScreenCorner?, at: Long = 0L) = gesture.onTap(corner, at)

    private fun tapFirstThree() {
        tap(ScreenCorner.TopLeft)
        tap(ScreenCorner.TopRight)
        tap(ScreenCorner.BottomRight)
    }

    @Test
    fun `four corners clockwise complete the gesture`() {
        tapFirstThree()
        assertTrue(tap(ScreenCorner.BottomLeft, 5_000L))
    }

    @Test
    fun `a late last tap does not complete it`() {
        tapFirstThree()
        assertFalse(tap(ScreenCorner.BottomLeft, 5_001L))
    }

    @Test
    fun `a tap elsewhere starts over`() {
        tapFirstThree()
        tap(null)
        assertFalse(tap(ScreenCorner.BottomLeft))
    }

    @Test
    fun `the top left corner restarts a broken sequence`() {
        tap(ScreenCorner.TopLeft)
        val results = ScreenCorner.entries.map { tap(it) }
        assertEquals(listOf(false, false, false, true), results)
    }

    @Test
    fun `it works again after completing`() {
        ScreenCorner.entries.forEach { tap(it) }
        tapFirstThree()
        assertTrue(tap(ScreenCorner.BottomLeft))
    }
}
