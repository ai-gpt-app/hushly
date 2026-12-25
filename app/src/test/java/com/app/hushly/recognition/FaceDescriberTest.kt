package com.app.hushly.recognition

import com.app.hushly.detection.DetectionResult
import com.app.hushly.detection.FaceDetector
import com.app.hushly.detection.cameraFrame
import com.app.hushly.features.UniformLbpExtractor
import com.app.hushly.model.FaceLocation
import com.app.hushly.preprocessing.FaceGeometryNormalizer
import com.app.hushly.preprocessing.PreprocessingPipeline
import com.app.hushly.preprocessing.buildImage
import org.junit.Assert.assertEquals
import org.junit.Test

class FaceDescriberTest {

    /** The left half is a lit pattern, the right half is black. */
    private val image = buildImage(200, 100) { x, y -> if (x < 100) 60 + (x + y) % 100 else 0 }
    private val lit = FaceLocation(0, 0, 100, 100)
    private val dark = FaceLocation(100, 0, 100, 100)

    private val describer = FaceDescriber(
        FaceDetector { DetectionResult.NoFace },
        PreprocessingPipeline(FaceGeometryNormalizer(), emptyList()),
        UniformLbpExtractor(),
        FaceQualityGate(),
    )

    private fun describe(vararg locations: FaceLocation) =
        describer.describeDetection(DetectionResult.Detected(image, locations.toList()))

    @Test
    fun `dark faces are left out but still counted`() {
        val result = describe(lit, dark) as DescribeResult.Described
        assertEquals(1, result.vectors.size)
        assertEquals(2, result.faceCount)
    }

    @Test
    fun `only dark faces give TooDark`() {
        assertEquals(DescribeResult.Rejected(RejectReason.TooDark), describe(dark))
    }

    @Test
    fun `failed detections give their reason`() {
        assertEquals(
            DescribeResult.Rejected(RejectReason.NoFace),
            describer.describe(cameraFrame()),
        )
        assertEquals(
            DescribeResult.Rejected(RejectReason.FaceUnusable),
            describer.describeDetection(DetectionResult.Unusable),
        )
    }
}
