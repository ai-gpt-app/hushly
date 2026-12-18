package com.app.hushly.detection

import com.app.hushly.camera.CameraFrame
import com.app.hushly.config.Config
import com.app.hushly.model.GrayImage
import com.app.hushly.preprocessing.GrayImageRotator

/**
 * Turns the frame upright and asks a [PlatformFaceFinder] to find the face. It is the fallback
 * for phones whose camera cannot detect faces. The box is estimated from the eye distance and
 * no eyes are passed on, so the face is cropped but not levelled.
 */
internal class PlatformFaceDetector(private val finder: PlatformFaceFinder) : FaceDetector {

    override fun detect(frame: CameraFrame): DetectionResult {
        val upright = GrayImageRotator.rotate(frame.image, frame.uprightRotationDegrees)
        return detectSingleFace(
            finder.find(upright),
            { it.confidence >= Config.MIN_PLATFORM_CONFIDENCE },
            { locate(upright, it) },
        )
    }

    private fun locate(upright: GrayImage, face: FoundFace): DetectionResult {
        val box = EyeBoxEstimator.boxFor(face)
        val location = FaceLocationBuilder.build(box, null, null, upright.toImageSize())
            ?: return DetectionResult.Unusable
        return DetectionResult.Detected(upright, location)
    }
}