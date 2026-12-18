package com.app.hushly.detection

import com.app.hushly.camera.HardwareFace
import com.app.hushly.camera.ImageSize
import com.app.hushly.model.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SensorToImageMapperTest {

    private val delta = 1e-3f

    private fun assertBox(expected: Box, actual: Box) {
        assertEquals(expected.left, actual.left, delta)
        assertEquals(expected.top, actual.top, delta)
        assertEquals(expected.right, actual.right, delta)
        assertEquals(expected.bottom, actual.bottom, delta)
    }

    @Test
    fun `a box is scaled by the size ratio`() {
        val face = HardwareFace(1000, 500, 2000, 1500, null, null, 90)
        val mapped = SensorToImageMapper.map(face, ImageSize(4000, 3000), ImageSize(320, 240))
        assertBox(Box(80f, 40f, 160f, 120f), mapped.box)
    }

    @Test
    fun `eyes are scaled the same way`() {
        val face = HardwareFace(0, 0, 2000, 1500, Point(1200f, 700f), Point(1800f, 700f), 90)
        val mapped = SensorToImageMapper.map(face, ImageSize(4000, 3000), ImageSize(320, 240))
        assertEquals(96f, mapped.leftEye?.x ?: Float.NaN, delta)
        assertEquals(56f, mapped.leftEye?.y ?: Float.NaN, delta)
        assertEquals(144f, mapped.rightEye?.x ?: Float.NaN, delta)
    }

    @Test
    fun `missing eyes stay missing`() {
        val face = HardwareFace(0, 0, 10, 10, null, null, 90)
        val mapped = SensorToImageMapper.map(face, ImageSize(100, 100), ImageSize(50, 50))
        assertNull(mapped.leftEye)
        assertNull(mapped.rightEye)
    }

    @Test
    fun `the two axes are scaled separately`() {
        val face = HardwareFace(1000, 1000, 2000, 2000, null, null, 90)
        val mapped = SensorToImageMapper.map(face, ImageSize(4000, 4000), ImageSize(400, 200))
        assertBox(Box(100f, 50f, 200f, 100f), mapped.box)
    }

    @Test
    fun `the same size keeps the numbers`() {
        val face = HardwareFace(10, 20, 30, 40, null, null, 90)
        val mapped = SensorToImageMapper.map(face, ImageSize(100, 100), ImageSize(100, 100))
        assertBox(Box(10f, 20f, 30f, 40f), mapped.box)
    }
}