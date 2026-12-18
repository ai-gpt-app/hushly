package com.app.hushly.detection

import com.app.hushly.model.FaceLocation
import com.app.hushly.model.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PlatformFaceDetectorTest {

    private val finder = FakePlatformFaceFinder()
    private val detector = PlatformFaceDetector(finder)

    private fun face(x: Float = 120f, y: Float = 160f, distance: Float = 20f, confidence: Float = 0.9f) =
        FoundFace(Point(x, y), distance, confidence)

    private fun detect(vararg faces: FoundFace, rotation: Int = 90): DetectionResult {
        finder.faces = faces.toList()
        return detector.detect(cameraFrame(rotation = rotation))
    }

    @Test
    fun `no faces gives NoFace`() {
        assertEquals(DetectionResult.NoFace, detect())
    }

    @Test
    fun `the finder is given the upright image`() {
        val frame = cameraFrame(rotation = 90)
        detector.detect(frame)
        val searched = finder.received.single()
        assertEquals(240, searched.width)
        assertEquals(320, searched.height)
        assertEquals(frame.image.pixelAt(0, 239), searched.pixelAt(0, 0))
    }

    @Test
    fun `one face gives the estimated box and the upright image`() {
        val result = assertDetected(detect(face()))
        assertEquals(FaceLocation(95, 140, 50, 50), result.location)
        assertEquals(240, result.image.width)
        assertEquals(320, result.image.height)
    }

    @Test
    fun `no eyes are passed on`() {
        assertNull(assertDetected(detect(face())).location.eyes)
    }

    @Test
    fun `a confidence of 0_39 is not trusted and 0_4 is`() {
        assertEquals(DetectionResult.Unusable, detect(face(confidence = 0.39f)))
        assertEquals(
            FaceLocation(95, 140, 50, 50),
            assertDetected(detect(face(confidence = 0.4f))).location,
        )
    }

    @Test
    fun `a weak face next to a strong one is ignored`() {
        val weak = face(x = 50f, y = 60f, confidence = 0.1f)
        assertEquals(FaceLocation(95, 140, 50, 50), assertDetected(detect(face(), weak)).location)
    }

    @Test
    fun `two strong faces give MultipleFaces`() {
        assertEquals(DetectionResult.MultipleFaces, detect(face(), face(x = 50f, y = 60f)))
    }

    @Test
    fun `a face that is too small is Unusable`() {
        assertEquals(DetectionResult.Unusable, detect(face(distance = 10f)))
    }

    @Test
    fun `a face reaching outside the image is Unusable`() {
        assertEquals(DetectionResult.Unusable, detect(face(x = 20f)))
    }

    @Test
    fun `without a turn the image keeps its shape`() {
        val result = assertDetected(detect(face(distance = 26f), rotation = 0))
        assertEquals(320, result.image.width)
        assertEquals(FaceLocation(87, 134, 66, 65), result.location)
    }
}