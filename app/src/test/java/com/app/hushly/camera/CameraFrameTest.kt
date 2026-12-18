package com.app.hushly.camera

import com.app.hushly.model.GrayImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraFrameTest {

    private val image = GrayImage(1, 1, intArrayOf(7))
    private val sensor = ImageSize(4000, 3000)
    private val face = HardwareFace(0, 0, 10, 10, null, null, 90)

    @Test
    fun `keeps the image, the rotation, the sensor size, the flag and the faces`() {
        val frame = CameraFrame(image, 90, sensor, true, listOf(face))
        assertSame(image, frame.image)
        assertEquals(90, frame.uprightRotationDegrees)
        assertEquals(sensor, frame.sensorSize)
        assertTrue(frame.hasUsableHardwareDetection)
        assertEquals(listOf(face), frame.hardwareFaces)
    }

    @Test
    fun `keeps the flag when it is false`() {
        assertFalse(CameraFrame(image, 0, sensor, false, emptyList()).hasUsableHardwareDetection)
    }

    @Test
    fun `is not changed when the source list changes later`() {
        val source = mutableListOf(face)
        val frame = CameraFrame(image, 0, sensor, true, source)
        source.clear()
        assertEquals(1, frame.hardwareFaces.size)
    }

    @Test
    fun `accepts every quarter turn`() {
        listOf(0, 90, 180, 270).forEach { CameraFrame(image, it, sensor, true, emptyList()) }
    }

    @Test
    fun `rejects angles that are not quarter turns`() {
        listOf(-90, 45, 360).forEach {
            assertThrows(IllegalArgumentException::class.java) {
                CameraFrame(image, it, sensor, true, emptyList())
            }
        }
    }
}