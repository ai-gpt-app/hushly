package com.app.hushly.camera

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FrontCameraTest {

    private fun camera(mode: Int, output: ImageSize, sensor: ImageSize) =
        FrontCamera("1", output, 270, sensor, mode, null)

    @Test
    fun `detection on and the same shape is usable`() {
        assertTrue(camera(2, ImageSize(320, 240), ImageSize(4000, 3000)).hasUsableHardwareDetection)
    }

    @Test
    fun `simple detection counts as on`() {
        assertTrue(camera(1, ImageSize(320, 240), ImageSize(4000, 3000)).hasUsableHardwareDetection)
    }

    @Test
    fun `detection off is not usable`() {
        assertFalse(camera(0, ImageSize(320, 240), ImageSize(4000, 3000)).hasUsableHardwareDetection)
    }

    @Test
    fun `a different shape is not usable`() {
        assertFalse(camera(2, ImageSize(320, 240), ImageSize(4000, 2250)).hasUsableHardwareDetection)
    }

    @Test
    fun `a shape within 2 percent is usable`() {
        assertTrue(camera(2, ImageSize(320, 240), ImageSize(4000, 2990)).hasUsableHardwareDetection)
    }
}