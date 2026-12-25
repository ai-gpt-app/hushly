package com.app.hushly.preprocessing

import com.app.hushly.model.FaceLocation
import com.app.hushly.model.GrayImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class PreprocessingPipelineTest {

    private val frame = buildImage(200, 200) { _, _ -> 77 }
    private val location = FaceLocation(20, 20, 100, 100)

    private fun pipelineOf(vararg steps: PhotometricStep) =
        PreprocessingPipeline(FaceGeometryNormalizer(), steps.toList())

    private fun PreprocessingPipeline.prepare(frame: GrayImage, location: FaceLocation) =
        prepareWithStats(frame, location).face

    @Test
    fun `with no steps the result is the normalised face`() {
        val result = pipelineOf().prepare(frame, location)
        assertEquals(128, result.width)
        assertTrue(result.pixelValues().all { it == 77 })
    }

    @Test
    fun `steps run in the given order`() {
        val calls = mutableListOf<String>()
        val first = PhotometricStep { face -> calls.add("first"); face }
        val second = PhotometricStep { face -> calls.add("second"); face }
        pipelineOf(first, second).prepare(frame, location)
        assertEquals(listOf("first", "second"), calls)
    }

    @Test
    fun `each step receives the output of the previous step`() {
        val setToOne = PhotometricStep { face -> face.mapPixels { 1 } }
        val addOne = PhotometricStep { face -> face.mapPixels { it + 1 } }
        val result = pipelineOf(setToOne, addOne).prepare(frame, location)
        assertTrue(result.pixelValues().all { it == 2 })
    }

    @Test
    fun `steps receive the normalised 128 by 128 face`() {
        var seenWidth = 0
        val spy = PhotometricStep { face -> seenWidth = face.width; face }
        pipelineOf(spy).prepare(frame, location)
        assertEquals(128, seenWidth)
    }

    @Test
    fun `changing the step list afterwards has no effect`() {
        val calls = mutableListOf<String>()
        val steps = mutableListOf(PhotometricStep { face -> calls.add("first"); face })
        val pipeline = PreprocessingPipeline(FaceGeometryNormalizer(), steps)
        steps.add(PhotometricStep { face -> calls.add("second"); face })
        pipeline.prepare(frame, location)
        assertEquals(listOf("first"), calls)
    }

    @Test
    fun `gamma then equalisation stretches a gradient to the full range`() {
        val gradient = buildImage(128, 128) { x, y -> (x + y * 3) % 256 }
        val pipeline = pipelineOf(GammaCorrector(), HistogramEqualizer())
        val values = pipeline.prepare(gradient, FaceLocation(0, 0, 128, 128)).pixelValues()
        assertEquals(0, values.min())
        assertEquals(255, values.max())
    }

    @Test
    fun `the light is measured before the steps`() {
        val whiten = PhotometricStep { face -> face.mapPixels { 255 } }
        val prepared = pipelineOf(whiten).prepareWithStats(frame, location)
        assertEquals(77f, prepared.stats.mean, 0f)
        assertEquals(255, prepared.face.pixelAt(0, 0))
    }

    @Test
    fun `a face outside the frame is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            pipelineOf().prepare(frame, FaceLocation(150, 150, 100, 100))
        }
    }
}