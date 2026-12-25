package com.app.hushly.recognition

import com.app.hushly.camera.CameraFrame
import com.app.hushly.detection.DetectionResult
import com.app.hushly.detection.FaceDetector
import com.app.hushly.features.FeatureExtractor
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.GrayImage
import com.app.hushly.preprocessing.PreprocessingPipeline

/**
 * Detects, prepares and describes every usable face of a frame. Nothing is kept afterwards.
 * If no face passes the quality gate, the reason given is that of the largest face.
 */
internal class FaceDescriber(
    private val detector: FaceDetector,
    private val pipeline: PreprocessingPipeline,
    private val extractor: FeatureExtractor,
    private val quality: FaceQualityGate,
) : FrameDescriber {

    override fun describe(frame: CameraFrame): DescribeResult =
        describeDetection(detector.detect(frame))

    /** Describes the faces of an already finished detection. */
    fun describeDetection(result: DetectionResult): DescribeResult = when (result) {
        is DetectionResult.Detected -> describeFaces(result.image, result.locations)
        DetectionResult.NoFace -> DescribeResult.Rejected(RejectReason.NoFace)
        DetectionResult.Unusable -> DescribeResult.Rejected(RejectReason.FaceUnusable)
    }

    private fun describeFaces(image: GrayImage, locations: List<FaceLocation>): DescribeResult {
        val prepared = locations.map { pipeline.prepareWithStats(image, it) }
        val passing = prepared.filter { quality.check(it.stats) == null }
        if (passing.isEmpty()) {
            val reason = prepared.firstNotNullOf { quality.check(it.stats) }
            return DescribeResult.Rejected(reason)
        }
        val vectors = passing.map { extractor.extract(it.face) }
        return DescribeResult.Described(vectors, locations.size)
    }
}
