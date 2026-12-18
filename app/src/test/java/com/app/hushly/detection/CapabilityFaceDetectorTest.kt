package com.app.hushly.detection

import org.junit.Assert.assertEquals
import org.junit.Test

class CapabilityFaceDetectorTest {

    private var hardwareCalls = 0
    private var platformCalls = 0

    private val detector = CapabilityFaceDetector(
        FaceDetector {
            hardwareCalls++
            DetectionResult.NoFace
        },
        FaceDetector {
            platformCalls++
            DetectionResult.MultipleFaces
        },
    )

    @Test
    fun `a frame with usable hardware detection goes to the hardware detector`() {
        val result = detector.detect(cameraFrame(hasHardware = true))
        assertEquals(DetectionResult.NoFace, result)
        assertEquals(1, hardwareCalls)
        assertEquals(0, platformCalls)
    }

    @Test
    fun `a frame without usable hardware detection goes to the platform detector`() {
        val result = detector.detect(cameraFrame(hasHardware = false))
        assertEquals(DetectionResult.MultipleFaces, result)
        assertEquals(0, hardwareCalls)
        assertEquals(1, platformCalls)
    }

    @Test
    fun `the choice is made again for every frame`() {
        detector.detect(cameraFrame(hasHardware = true))
        detector.detect(cameraFrame(hasHardware = false))
        detector.detect(cameraFrame(hasHardware = true))
        assertEquals(2, hardwareCalls)
        assertEquals(1, platformCalls)
    }
}