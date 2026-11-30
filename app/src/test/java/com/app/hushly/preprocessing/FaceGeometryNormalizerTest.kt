package com.app.hushly.preprocessing

import com.app.hushly.model.EyePair
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class FaceGeometryNormalizerTest {

    private val normalizer = FaceGeometryNormalizer()

    /** A 256 by 256 frame where every pixel's brightness equals its column. */
    private val columnGradient = buildImage(256, 256) { x, _ -> x }

    @Test
    fun `output is always 128 by 128`() {
        val frame = buildImage(200, 150) { _, _ -> 77 }
        val result = normalizer.normalize(frame, FaceLocation(20, 10, 90, 100))
        assertEquals(128, result.width)
        assertEquals(128, result.height)
    }

    @Test
    fun `a flat frame gives a flat face`() {
        val frame = buildImage(200, 150) { _, _ -> 77 }
        val result = normalizer.normalize(frame, FaceLocation(20, 10, 90, 100))
        assertTrue(result.pixelValues().all { it == 77 })
    }

    @Test
    fun `a box that is the whole 128 frame returns the frame unchanged`() {
        val frame = buildImage(128, 128) { x, y -> (x + y * 3) % 256 }
        assertSameImage(frame, normalizer.normalize(frame, FaceLocation(0, 0, 128, 128)))
    }

    @Test
    fun `cropping reads the pixels inside the box`() {
        val result = normalizer.normalize(columnGradient, FaceLocation(64, 0, 128, 128))
        assertEquals(64, result.pixelAt(0, 0))
        assertEquals(114, result.pixelAt(50, 90))
        assertEquals(191, result.pixelAt(127, 127))
    }

    @Test
    fun `a box twice the face size is scaled down by averaging pixel pairs`() {
        val result = normalizer.normalize(columnGradient, FaceLocation(0, 0, 256, 256))
        assertEquals(1, result.pixelAt(0, 0))
        assertEquals(3, result.pixelAt(1, 0))
        assertEquals(255, result.pixelAt(127, 0))
    }

    @Test
    fun `level eyes give the same face as no eyes`() {
        val level = EyePair(Point(80f, 100f), Point(160f, 100f))
        val withEyes = normalizer.normalize(columnGradient, FaceLocation(64, 64, 128, 128, level))
        val withoutEyes = normalizer.normalize(columnGradient, FaceLocation(64, 64, 128, 128))
        assertSameImage(withoutEyes, withEyes)
    }

    @Test
    fun `eyes one above the other turn the face a quarter turn`() {
        val eyes = EyePair(Point(100f, 100f), Point(100f, 200f))
        val result = normalizer.normalize(columnGradient, FaceLocation(64, 64, 128, 128, eyes))
        assertEquals(191, result.pixelAt(0, 0))
        assertEquals(191, result.pixelAt(127, 0))
        assertEquals(64, result.pixelAt(0, 127))
        assertEquals(64, result.pixelAt(100, 127))
    }

    @Test
    fun `rejects a box with a negative left edge`() {
        assertThrows(IllegalArgumentException::class.java) {
            normalizer.normalize(columnGradient, FaceLocation(-1, 0, 100, 100))
        }
    }

    @Test
    fun `rejects a box with a negative top edge`() {
        assertThrows(IllegalArgumentException::class.java) {
            normalizer.normalize(columnGradient, FaceLocation(0, -1, 100, 100))
        }
    }

    @Test
    fun `rejects a box that passes the right edge`() {
        assertThrows(IllegalArgumentException::class.java) {
            normalizer.normalize(columnGradient, FaceLocation(129, 0, 128, 128))
        }
    }

    @Test
    fun `rejects a box that passes the bottom edge`() {
        assertThrows(IllegalArgumentException::class.java) {
            normalizer.normalize(columnGradient, FaceLocation(0, 129, 128, 128))
        }
    }

    @Test
    fun `rejects a turned box whose corners leave the frame`() {
        val frame = buildImage(128, 128) { _, _ -> 10 }
        val eyes = EyePair(Point(0f, 0f), Point(10f, 10f))
        assertThrows(IllegalArgumentException::class.java) {
            normalizer.normalize(frame, FaceLocation(0, 0, 128, 128, eyes))
        }
    }
}