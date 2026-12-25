package com.app.hushly.detection

import com.app.hushly.model.FaceLocation
import com.app.hushly.preprocessing.buildImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class DetectionResultTest {

    private val image = buildImage(10, 10) { _, _ -> 0 }

    @Test
    fun `a detection without faces is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            DetectionResult.Detected(image, emptyList())
        }
    }

    @Test
    fun `changing the list afterwards has no effect`() {
        val locations = mutableListOf(FaceLocation(0, 0, 5, 5))
        val result = DetectionResult.Detected(image, locations)
        locations.clear()
        assertEquals(1, result.locations.size)
    }
}
