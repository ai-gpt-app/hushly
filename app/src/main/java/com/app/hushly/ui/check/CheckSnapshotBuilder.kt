package com.app.hushly.ui.check

import android.graphics.Bitmap
import com.app.hushly.camera.CameraFrame
import com.app.hushly.config.Config
import com.app.hushly.detection.Box
import com.app.hushly.detection.DetectionResult
import com.app.hushly.detection.FaceDetector
import com.app.hushly.detection.GrayArgbConverter
import com.app.hushly.detection.PlatformFaceFinder
import com.app.hushly.detection.RotationMapper
import com.app.hushly.detection.SensorToImageMapper
import com.app.hushly.detection.toImageSize
import com.app.hushly.model.GrayImage
import com.app.hushly.preprocessing.GrayImageRotator

/** TEMPORARY. Runs the detector on a frame and prepares what the check screen draws. */
internal class CheckSnapshotBuilder(
    private val detector: FaceDetector,
    private val finder: PlatformFaceFinder,
) {
    private var frameCount = 0

    /** Builds the snapshot for [frame]. Call it from one thread only. */
    fun build(frame: CameraFrame): CheckSnapshot {
        frameCount++
        val result = detector.detect(frame)
        val upright = GrayImageRotator.rotate(frame.image, frame.uprightRotationDegrees)
        return CheckSnapshot(
            toBitmap(upright),
            (result as? DetectionResult.Detected)?.location,
            candidateBoxes(frame),
            describe(frame, result, upright),
        )
    }

    /**
     * Tries all four quarter turns of [frame] on the platform detector and returns the turn at
     * which it is most sure of a face, or null if it is never sure enough. The frame's own
     * rotation hint is ignored.
     */
    fun probeRotation(frame: CameraFrame): Int? {
        val scored = QUARTER_TURNS.map { it to bestConfidence(frame, it) }
        val best = scored.maxByOrNull { it.second } ?: return null
        return if (best.second >= Config.MIN_PLATFORM_CONFIDENCE) best.first else null
    }

    private fun bestConfidence(frame: CameraFrame, degrees: Int): Float {
        val turned = GrayImageRotator.rotate(frame.image, degrees)
        return finder.find(turned).maxOfOrNull { it.confidence } ?: 0f
    }

    private fun toBitmap(image: GrayImage): Bitmap = Bitmap.createBitmap(
        GrayArgbConverter.toOpaqueGray(image, image.width),
        image.width,
        image.height,
        Bitmap.Config.ARGB_8888,
    )

    private fun candidateBoxes(frame: CameraFrame): List<Box> {
        if (!frame.hasUsableHardwareDetection) return emptyList()
        val source = frame.image.toImageSize()
        return frame.hardwareFaces.map { face ->
            val mapped = SensorToImageMapper.map(face, frame.sensorSize, source)
            RotationMapper.rotateBox(mapped.box, source, frame.uprightRotationDegrees)
        }
    }

    private fun describe(frame: CameraFrame, result: DetectionResult, upright: GrayImage) = listOf(
        "Detector: ${detectorName(frame)}",
        "Result: ${resultName(result)}",
        "Rotation used: ${frame.uprightRotationDegrees} degrees " +
                "(${frame.image.width}x${frame.image.height} -> ${upright.width}x${upright.height})",
        "Phone faces: ${frame.hardwareFaces.size}, scores ${frame.hardwareFaces.map { it.score }}",
        locationLine(result),
        "Frames seen: $frameCount",
    )

    private fun detectorName(frame: CameraFrame): String =
        if (frame.hasUsableHardwareDetection) "hardware (phone face boxes)" else "platform (android.media)"

    private fun resultName(result: DetectionResult): String = when (result) {
        is DetectionResult.Detected -> "Detected"
        DetectionResult.NoFace -> "NoFace"
        DetectionResult.MultipleFaces -> "MultipleFaces"
        DetectionResult.Unusable -> "Unusable"
    }

    private fun locationLine(result: DetectionResult): String {
        val location = (result as? DetectionResult.Detected)?.location ?: return "Location: none"
        val eyes = if (location.eyes != null) "eyes found" else "no eyes"
        return "Location: x=${location.left} y=${location.top} " +
                "${location.width}x${location.height}, $eyes"
    }

    private companion object {
        val QUARTER_TURNS = listOf(
            0,
            Config.QUARTER_TURN_DEGREES,
            Config.HALF_TURN_DEGREES,
            Config.THREE_QUARTER_TURN_DEGREES,
        )
    }
}