package com.app.hushly.detection

import com.app.hushly.model.EyePair
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HardwareFaceDetectorTest {

    private val detector = HardwareFaceDetector()

    /** Becomes the image box (80, 40, 160, 120), because the sensor is twice the image. */
    private val goodFace = hardwareFace(160, 80, 320, 240)

    private fun detect(vararg faces: com.app.hushly.camera.HardwareFace, rotation: Int = 0) =
        detector.detect(cameraFrame(rotation = rotation, faces = faces.toList()))

    @Test
    fun `a frame without faces gives NoFace`() {
        assertEquals(DetectionResult.NoFace, detect())
    }

    @Test
    fun `one good face gives its location and the frame image`() {
        val result = assertDetected(detect(goodFace))
        assertEquals(FaceLocation(80, 40, 80, 80), result.locations.single())
        assertEquals(320, result.image.width)
        assertEquals(240, result.image.height)
    }

    @Test
    fun `a quarter turn moves the box and turns the image`() {
        val result = assertDetected(detect(goodFace, rotation = 90))
        assertEquals(FaceLocation(120, 80, 80, 80), result.locations.single())
        assertEquals(240, result.image.width)
        assertEquals(320, result.image.height)
    }

    @Test
    fun `a half turn moves the box`() {
        val result = assertDetected(detect(goodFace, rotation = 180))
        assertEquals(FaceLocation(160, 120, 80, 80), result.locations.single())
    }

    @Test
    fun `three quarter turns move the box and turn the image`() {
        val result = assertDetected(detect(goodFace, rotation = 270))
        assertEquals(FaceLocation(40, 160, 80, 80), result.locations.single())
        assertEquals(240, result.image.width)
    }

    @Test
    fun `the returned image is the frame turned the same way as the box`() {
        val frame = cameraFrame(rotation = 90, faces = listOf(goodFace))
        val result = assertDetected(detector.detect(frame))
        assertEquals(frame.image.pixelAt(0, 239), result.image.pixelAt(0, 0))
    }

    @Test
    fun `a score of 49 is not trusted and 50 is`() {
        assertEquals(DetectionResult.Unusable, detect(hardwareFace(160, 80, 320, 240, score = 49)))
        assertEquals(
            FaceLocation(80, 40, 80, 80),
            assertDetected(detect(hardwareFace(160, 80, 320, 240, score = 50))).locations.single(),
        )
    }

    @Test
    fun `a weak face next to a strong one is ignored`() {
        val weak = hardwareFace(0, 0, 120, 120, score = 10)
        val result = assertDetected(detect(goodFace, weak))
        assertEquals(FaceLocation(80, 40, 80, 80), result.locations.single())
    }

    @Test
    fun `two strong faces are both returned, largest first`() {
        val larger = hardwareFace(0, 0, 240, 240)
        val result = assertDetected(detect(goodFace, larger))
        val expected = listOf(FaceLocation(0, 0, 120, 120), FaceLocation(80, 40, 80, 80))
        assertEquals(expected, result.locations)
    }

    @Test
    fun `an unusable face does not hide a usable one`() {
        val tiny = hardwareFace(160, 80, 180, 100)
        val result = assertDetected(detect(tiny, goodFace))
        assertEquals(listOf(FaceLocation(80, 40, 80, 80)), result.locations)
    }

    @Test
    fun `only the four largest faces are kept`() {
        val sides = listOf(130, 140, 150, 160, 170)
        val faces = sides.map { hardwareFace(0, 0, it, it) }
        val result = assertDetected(detect(*faces.toTypedArray()))
        assertEquals(listOf(85, 80, 75, 70), result.locations.map { it.width })
    }

    @Test
    fun `a face narrower than a fifth of the image is Unusable`() {
        assertEquals(DetectionResult.Unusable, detect(hardwareFace(160, 80, 180, 100)))
    }

    @Test
    fun `a face exactly a fifth of the image wide is accepted`() {
        val result = assertDetected(detect(hardwareFace(160, 80, 288, 208)))
        assertEquals(FaceLocation(80, 40, 64, 64), result.locations.single())
    }

    @Test
    fun `a face reaching outside the frame is Unusable`() {
        assertEquals(DetectionResult.Unusable, detect(hardwareFace(-20, 80, 140, 240)))
    }

    @Test
    fun `a face filling the whole frame is accepted`() {
        val result = assertDetected(detect(hardwareFace(0, 0, 640, 480)))
        assertEquals(FaceLocation(0, 0, 320, 240), result.locations.single())
    }

    @Test
    fun `valid eyes are scaled and passed on`() {
        val face = hardwareFace(160, 80, 320, 240, leftEye = Point(200f, 120f), rightEye = Point(280f, 120f))
        val expected = EyePair(Point(100f, 60f), Point(140f, 60f))
        assertEquals(expected, assertDetected(detect(face)).locations.single().eyes)
    }

    @Test
    fun `eyes the phone lists the other way round are put in order`() {
        val face = hardwareFace(160, 80, 320, 240, leftEye = Point(280f, 120f), rightEye = Point(200f, 120f))
        val expected = EyePair(Point(100f, 60f), Point(140f, 60f))
        assertEquals(expected, assertDetected(detect(face)).locations.single().eyes)
    }

    @Test
    fun `eyes are turned with the image`() {
        val face = hardwareFace(160, 80, 320, 240, leftEye = Point(200f, 120f), rightEye = Point(280f, 120f))
        val result = assertDetected(detect(face, rotation = 90))
        assertEquals(EyePair(Point(180f, 100f), Point(180f, 140f)), result.locations.single().eyes)
    }

    @Test
    fun `a face without eyes has none in the location`() {
        assertNull(assertDetected(detect(goodFace)).locations.single().eyes)
    }
}