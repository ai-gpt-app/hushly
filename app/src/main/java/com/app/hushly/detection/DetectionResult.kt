package com.app.hushly.detection

import com.app.hushly.model.FaceLocation
import com.app.hushly.model.GrayImage

/** What a [FaceDetector] found in one frame. Everything except Detected means "do nothing". */
internal sealed interface DetectionResult {

    /**
     * Exactly one usable face. [image] is the frame turned upright, and [location] refers to
     * that image, which is what the preprocessing step expects.
     */
    class Detected(val image: GrayImage, val location: FaceLocation) : DetectionResult

    /** No face was found. */
    data object NoFace : DetectionResult

    /** More than one trustworthy face was found, so it is unclear whom the frame shows. */
    data object MultipleFaces : DetectionResult

    /** A face was found but is too uncertain, too small, or reaches outside the frame. */
    data object Unusable : DetectionResult
}