package com.app.hushly.detection

import com.app.hushly.model.Point
import org.junit.Assert.assertEquals
import org.junit.Test

class EyeBoxEstimatorTest {

    private val delta = 1e-4f

    private fun assertBox(expected: Box, actual: Box) {
        assertEquals(expected.left, actual.left, delta)
        assertEquals(expected.top, actual.top, delta)
        assertEquals(expected.right, actual.right, delta)
        assertEquals(expected.bottom, actual.bottom, delta)
    }

    @Test
    fun `the box is a square 2 and a half eye distances wide`() {
        assertBox(Box(25f, 40f, 75f, 90f), EyeBoxEstimator.boxFor(FoundFace(Point(50f, 60f), 20f, 0.9f)))
    }

    @Test
    fun `the eye line sits two fifths from the top`() {
        assertBox(
            Box(87.5f, 90f, 112.5f, 115f),
            EyeBoxEstimator.boxFor(FoundFace(Point(100f, 100f), 10f, 0.9f)),
        )
    }

    @Test
    fun `the box is centred on the middle between the eyes`() {
        val box = EyeBoxEstimator.boxFor(FoundFace(Point(30f, 70f), 8f, 0.5f))
        assertEquals(30f, (box.left + box.right) / 2f, delta)
        assertEquals(box.width, box.height, delta)
    }
}