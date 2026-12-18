package com.app.hushly.detection

import com.app.hushly.camera.CameraFrame

/**
 * Chooses the detector for each frame: the phone's own face boxes when they can be trusted,
 * otherwise the platform detector. It does not try the second one when the first finds
 * nothing, because a missed face is acceptable.
 */
internal class CapabilityFaceDetector(
    private val hardware: FaceDetector,
    private val platform: FaceDetector,
) : FaceDetector {

    override fun detect(frame: CameraFrame): DetectionResult =
        if (frame.hasUsableHardwareDetection) hardware.detect(frame) else platform.detect(frame)
}