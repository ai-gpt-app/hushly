package com.app.hushly.detection

import com.app.hushly.model.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class FoundFaceTest {

    private val middle = Point(10f, 20f)

    @Test
    fun `keeps its values`() {
        val face = FoundFace(middle, 30f, 0.8f)
        assertEquals(middle, face.midPoint)
        assertEquals(30f, face.eyesDistance, 0f)
        assertEquals(0.8f, face.confidence, 0f)
    }

    @Test
    fun `confidence of exactly 0 and 1 is accepted`() {
        FoundFace(middle, 1f, 0f)
        FoundFace(middle, 1f, 1f)
    }

    @Test
    fun `rejects a zero eye distance`() {
        assertThrows(IllegalArgumentException::class.java) { FoundFace(middle, 0f, 0.5f) }
    }

    @Test
    fun `rejects a negative eye distance`() {
        assertThrows(IllegalArgumentException::class.java) { FoundFace(middle, -1f, 0.5f) }
    }

    @Test
    fun `rejects an eye distance that is not a number`() {
        assertThrows(IllegalArgumentException::class.java) { FoundFace(middle, Float.NaN, 0.5f) }
    }

    @Test
    fun `rejects an infinite eye distance`() {
        assertThrows(IllegalArgumentException::class.java) {
            FoundFace(middle, Float.POSITIVE_INFINITY, 0.5f)
        }
    }

    @Test
    fun `rejects confidence below 0`() {
        assertThrows(IllegalArgumentException::class.java) { FoundFace(middle, 1f, -0.1f) }
    }

    @Test
    fun `rejects confidence above 1`() {
        assertThrows(IllegalArgumentException::class.java) { FoundFace(middle, 1f, 1.1f) }
    }

    @Test
    fun `rejects confidence that is not a number`() {
        assertThrows(IllegalArgumentException::class.java) { FoundFace(middle, 1f, Float.NaN) }
    }

    @Test
    fun `rejects a midpoint that is not a number`() {
        assertThrows(IllegalArgumentException::class.java) {
            FoundFace(Point(Float.NaN, 20f), 1f, 0.5f)
        }
        assertThrows(IllegalArgumentException::class.java) {
            FoundFace(Point(10f, Float.NaN), 1f, 0.5f)
        }
    }

    @Test
    fun `rejects an infinite midpoint`() {
        assertThrows(IllegalArgumentException::class.java) {
            FoundFace(Point(Float.NEGATIVE_INFINITY, 20f), 1f, 0.5f)
        }
    }

    @Test
    fun `orNull returns the face for valid values`() {
        assertEquals(FoundFace(middle, 30f, 0.8f), FoundFace.orNull(middle, 30f, 0.8f))
    }

    @Test
    fun `orNull returns null instead of throwing for invalid values`() {
        assertNull(FoundFace.orNull(middle, 0f, 0.5f))
        assertNull(FoundFace.orNull(middle, Float.NaN, 0.5f))
        assertNull(FoundFace.orNull(middle, 10f, 1.1f))
        assertNull(FoundFace.orNull(middle, 10f, Float.NaN))
        assertNull(FoundFace.orNull(Point(Float.NaN, 0f), 10f, 0.5f))
    }
}