package com.app.hushly.ui.check

import android.graphics.Bitmap
import com.app.hushly.camera.CameraFrame
import com.app.hushly.config.Config
import com.app.hushly.detection.DetectionResult
import com.app.hushly.detection.FaceDetector
import com.app.hushly.detection.GrayArgbConverter
import com.app.hushly.matching.ChildTemplates
import com.app.hushly.matching.FaceMatcher
import com.app.hushly.matching.MatchResult
import com.app.hushly.matching.NearestDistanceFinder
import com.app.hushly.matching.ThresholdCalibrator
import com.app.hushly.model.FeatureVector
import com.app.hushly.model.GrayImage
import com.app.hushly.preprocessing.GrayImageRotator
import com.app.hushly.preprocessing.PreprocessingPipeline
import com.app.hushly.recognition.DescribeResult
import com.app.hushly.recognition.FaceDescriber
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.templates.TemplateRepository

/** TEMPORARY. Turns a camera frame into the boxes and numbers shown on the check screen. */
internal class CheckSnapshotBuilder(
    private val detector: FaceDetector,
    private val pipeline: PreprocessingPipeline,
    private val describer: FaceDescriber,
    private val repository: TemplateRepository,
    private val finder: NearestDistanceFinder,
    private val calibrator: ThresholdCalibrator,
) {

    fun build(frame: CameraFrame): CheckSnapshot {
        val result = detector.detect(frame)
        val detected = result as? DetectionResult.Detected
        val image = detected?.image
            ?: GrayImageRotator.rotate(frame.image, frame.uprightRotationDegrees)
        val locations = detected?.locations.orEmpty()
        val lines = listOf("Faces: ${locations.size}") +
            listOfNotNull(detected?.let { lightLine(it) }) +
            matchLines(describer.describeDetection(result))
        return CheckSnapshot(toBitmap(image), locations, lines)
    }

    private fun lightLine(detected: DetectionResult.Detected): String {
        val face = pipeline.prepareWithStats(detected.image, detected.locations.first())
        return "First face light: mean ${face.stats.mean.toInt()}, " +
            "contrast ${face.stats.standardDeviation.toInt()}"
    }

    private fun matchLines(result: DescribeResult): List<String> = when (result) {
        is DescribeResult.Rejected -> listOf("Not compared: ${result.reason}")
        is DescribeResult.Described -> compare(result.vectors)
    }

    private fun compare(vectors: List<FeatureVector>): List<String> {
        val templates = enrolled() ?: return listOf("No child enrolled")
        val threshold = calibrator.calibrate(templates).threshold
        val matcher = FaceMatcher(finder, threshold)
        return listOf("Limit: ${threshold.maxDistance}") + vectors.mapIndexed { index, vector ->
            val distance = matcher.distanceTo(vector, templates)
            val isChild = matcher.match(vector, templates) == MatchResult.Child
            val label = if (isChild) "CHILD" else "not the child"
            "Compared face ${index + 1}: $distance, $label"
        }
    }

    private fun enrolled(): ChildTemplates? {
        val loaded = repository.load() as? StorageResult.Success ?: return null
        return loaded.value.takeIf { it.samples.size >= Config.MIN_CALIBRATION_SAMPLES }
    }

    private fun toBitmap(image: GrayImage): Bitmap = Bitmap.createBitmap(
        GrayArgbConverter.toOpaqueGray(image, image.width),
        image.width,
        image.height,
        Bitmap.Config.ARGB_8888,
    )
}
