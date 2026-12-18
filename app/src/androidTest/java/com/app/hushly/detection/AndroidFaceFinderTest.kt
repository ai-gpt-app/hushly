package com.app.hushly.detection

import com.app.hushly.camera.CameraFrame
import com.app.hushly.camera.ImageSize
import com.app.hushly.logger.NoOpLogger
import com.app.hushly.model.GrayImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Random

class AndroidFaceFinderTest {

    private val finder = AndroidFaceFinder(NoOpLogger)

    private fun flat(width: Int, height: Int): GrayImage =
        GrayImage(width, height, IntArray(width * height) { FLAT_VALUE })

    private fun noisy(width: Int, height: Int): GrayImage {
        val random = Random(SEED)
        return GrayImage(width, height, IntArray(width * height) { random.nextInt(LEVELS) })
    }

    @Test
    fun aFlatImageHasNoFaces() {
        assertTrue(finder.find(flat(240, 320)).isEmpty())
    }

    @Test
    fun aLandscapeImageIsHandled() {
        assertTrue(finder.find(flat(320, 240)).isEmpty())
    }

    @Test
    fun anImageWithAnOddWidthIsHandled() {
        assertTrue(finder.find(flat(241, 320)).isEmpty())
    }

    @Test
    fun noiseNeverGivesMoreFacesThanAskedFor() {
        assertTrue(finder.find(noisy(240, 320)).size <= 2)
    }

    @Test
    fun repeatedSearchesKeepWorking() {
        repeat(REPEATS) { assertTrue(finder.find(flat(240, 320)).isEmpty()) }
    }

    @Test
    fun theWholePlatformDetectorRunsOnADeviceFrame() {
        val frame = CameraFrame(flat(320, 240), 90, ImageSize(640, 480), false, emptyList())
        assertEquals(DetectionResult.NoFace, PlatformFaceDetector(finder).detect(frame))
    }

    @Test
    fun searchingForNoFacesIsRejected() {
        assertThrows(IllegalArgumentException::class.java) { AndroidFaceFinder(NoOpLogger, 0) }
    }

    private companion object {
        const val FLAT_VALUE = 128
        const val LEVELS = 256
        const val SEED = 42L
        const val REPEATS = 10
    }
}