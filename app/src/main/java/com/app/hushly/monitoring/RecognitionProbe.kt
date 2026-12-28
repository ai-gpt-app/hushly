package com.app.hushly.monitoring

import com.app.hushly.camera.CameraFrame
import com.app.hushly.config.Config
import com.app.hushly.detection.DetectionResult
import com.app.hushly.detection.FaceDetector
import com.app.hushly.features.FeatureExtractor
import com.app.hushly.matching.FaceMatcher
import com.app.hushly.matching.NearestDistanceFinder
import com.app.hushly.matching.ThresholdCalibrator
import com.app.hushly.model.FeatureVector
import com.app.hushly.model.GrayImage
import com.app.hushly.preprocessing.PreprocessingPipeline
import com.app.hushly.recognition.FaceQualityGate
import com.app.hushly.storage.children.ChildRepository
import com.app.hushly.storage.result.StorageResult

/** What recognition sees in one frame: the cropped [face] that is compared, and the verdict. */
internal class Probe(val face: GrayImage?, val text: String, val isChild: Boolean)

/** Shows the parent how the largest face of a frame compares with each child. */
internal class RecognitionProbe(
    private val detector: FaceDetector,
    private val pipeline: PreprocessingPipeline,
    private val extractor: FeatureExtractor,
    private val quality: FaceQualityGate,
    private val children: ChildRepository,
    private val finder: NearestDistanceFinder,
    private val calibrator: ThresholdCalibrator,
) {

    fun probe(frame: CameraFrame): Probe {
        val detected = detector.detect(frame) as? DetectionResult.Detected
            ?: return Probe(null, "No usable face", false)
        val prepared = pipeline.prepareWithStats(detected.image, detected.locations.first())
        val problem = quality.check(prepared.stats)
        if (problem != null) return Probe(prepared.face, "Not compared: $problem", false)
        val seen = compare(prepared.face, extractor.extract(prepared.face))
        val sharpness = "Sharpness %.1f".format(prepared.stats.sharpness)
        return Probe(seen.face, "${seen.text}\n$sharpness", seen.isChild)
    }

    private fun compare(face: GrayImage, vector: FeatureVector): Probe {
        val enrolled = (children.load() as? StorageResult.Success)?.value.orEmpty()
        var isAnyMatch = false
        val lines = enrolled
            .filter { it.templates.samples.size >= Config.MIN_CALIBRATION_SAMPLES }
            .map { child ->
                val threshold = calibrator.calibrate(child.templates).threshold
                val distance = FaceMatcher(finder, threshold).distanceTo(vector, child.templates)
                val isMatch = distance <= threshold.maxDistance
                isAnyMatch = isAnyMatch || isMatch
                val verdict = if (isMatch) "MATCH" else "no match"
                "%s: difference %.1f, limit %.1f, %s"
                    .format(child.name, distance, threshold.maxDistance, verdict)
            }
        return Probe(face, lines.joinToString("\n"), isAnyMatch)
    }
}
