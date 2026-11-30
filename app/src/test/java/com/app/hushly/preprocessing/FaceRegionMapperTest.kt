package com.app.hushly.preprocessing

import com.app.hushly.model.EyePair
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FaceRegionMapperTest {

    private val delta = 1e-3f
    private val box = FaceLocation(64, 0, 128, 128)
    private val quarterTurn =
        FaceLocation(64, 64, 128, 128, EyePair(Point(100f, 100f), Point(100f, 200f)))
    private val diagonal =
        FaceLocation(0, 0, 128, 128, EyePair(Point(0f, 0f), Point(10f, 10f)))

    private fun assertPoint(x: Float, y: Float, actual: Point) {
        assertEquals(x, actual.x, delta)
        assertEquals(y, actual.y, delta)
    }

    @Test
    fun `first output pixel maps to just inside the top-left of the box`() {
        assertPoint(64.5f, 0.5f, FaceRegionMapper(box).sourcePointFor(0, 0))
    }

    @Test
    fun `last output pixel maps to just inside the bottom-right of the box`() {
        assertPoint(191.5f, 127.5f, FaceRegionMapper(box).sourcePointFor(127, 127))
    }

    @Test
    fun `a box twice the face size maps with a step of 2`() {
        val mapper = FaceRegionMapper(FaceLocation(0, 0, 256, 256))
        assertPoint(1f, 1f, mapper.sourcePointFor(0, 0))
        assertPoint(3f, 1f, mapper.sourcePointFor(1, 0))
    }

    @Test
    fun `eyes one above the other turn the face a quarter turn`() {
        assertPoint(191.5f, 64.5f, FaceRegionMapper(quarterTurn).sourcePointFor(0, 0))
    }

    @Test
    fun `corners of an unturned box are the box corners`() {
        val corners = FaceRegionMapper(box).corners()
        assertPoint(64f, 0f, corners[0])
        assertPoint(192f, 0f, corners[1])
        assertPoint(192f, 128f, corners[2])
        assertPoint(64f, 128f, corners[3])
    }

    @Test
    fun `a box exactly filling the frame fits`() {
        assertTrue(FaceRegionMapper(FaceLocation(0, 0, 128, 128)).fitsInside(128, 128))
    }

    @Test
    fun `a box one pixel too wide does not fit`() {
        assertFalse(FaceRegionMapper(FaceLocation(0, 0, 129, 128)).fitsInside(128, 128))
    }

    @Test
    fun `a box with a negative left edge does not fit`() {
        assertFalse(FaceRegionMapper(FaceLocation(-1, 0, 100, 100)).fitsInside(200, 200))
    }

    @Test
    fun `a turned box whose corners leave the frame does not fit`() {
        assertFalse(FaceRegionMapper(diagonal).fitsInside(128, 128))
    }
}