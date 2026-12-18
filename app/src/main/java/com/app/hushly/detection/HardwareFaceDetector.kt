package com.app.hushly.detection

import com.app.hushly.camera.CameraFrame
import com.app.hushly.camera.HardwareFace
import com.app.hushly.config.Config
import com.app.hushly.preprocessing.GrayImageRotator

/**
 * Uses the faces the phone's camera reported. Use it only for frames where
 * [CameraFrame.hasUsableHardwareDetection] is true, because only then do the boxes map onto
 * the image. [CapabilityFaceDetector] takes care of that.
 */
internal class HardwareFaceDetector : FaceDetector {

    override fun detect(frame: CameraFrame): DetectionResult = detectSingleFace(
        frame.hardwareFaces,
        { it.score >= Config.MIN_HARDWARE_FACE_SCORE },
        { detectOne(frame, it) },
    )

    private fun detectOne(frame: CameraFrame, face: HardwareFace): DetectionResult {
        val source = frame.image.toImageSize()
        val degrees = frame.uprightRotationDegrees
        val mapped = SensorToImageMapper.map(face, frame.sensorSize, source)
        val upright = RotationMapper.rotateFace(mapped, source, degrees)
        val size = RotationMapper.rotatedSize(source, degrees)
        val location = FaceLocationBuilder.build(upright.box, upright.leftEye, upright.rightEye, size)
            ?: return DetectionResult.Unusable
        return DetectionResult.Detected(GrayImageRotator.rotate(frame.image, degrees), location)
    }
}