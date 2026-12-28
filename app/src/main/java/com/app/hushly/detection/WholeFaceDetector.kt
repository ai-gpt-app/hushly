package com.app.hushly.detection

import com.app.hushly.camera.CameraFrame
import com.app.hushly.config.Config
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.GrayImage

/**
 * Accepts a detection for scanning only if the largest face is big enough and clear of every
 * edge. Otherwise the result is Unusable.
 */
internal class WholeFaceDetector(private val detector: FaceDetector) : FaceDetector {

    override fun detect(frame: CameraFrame): DetectionResult {
        val result = detector.detect(frame)
        if (result !is DetectionResult.Detected) return result
        val isGood = isWhole(result.image, result.locations.first())
        return if (isGood) result else DetectionResult.Unusable
    }

    private fun isWhole(image: GrayImage, face: FaceLocation): Boolean {
        val marginX = image.width * Config.SCAN_EDGE_MARGIN_RATIO
        val marginY = image.height * Config.SCAN_EDGE_MARGIN_RATIO
        return face.width >= image.width * Config.MIN_SCAN_FACE_WIDTH_RATIO &&
            face.left >= marginX &&
            face.top >= marginY &&
            face.left + face.width <= image.width - marginX &&
            face.top + face.height <= image.height - marginY
    }
}
