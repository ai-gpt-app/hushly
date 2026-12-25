package com.app.hushly.detection

import com.app.hushly.model.FaceLocation
import com.app.hushly.model.GrayImage

/** What a [FaceDetector] found in one frame. Everything except Detected means "do nothing". */
internal sealed interface DetectionResult {

    /**
     * One or more usable faces, largest first. [image] is the frame turned upright, and every
     * entry of [locations] refers to that image.
     *
     * @throws IllegalArgumentException if [locations] is empty
     */
    class Detected(val image: GrayImage, locations: List<FaceLocation>) : DetectionResult {

        /** A private copy of the face locations. Never empty. */
        val locations: List<FaceLocation> = locations.toList()

        init {
            require(this.locations.isNotEmpty()) { "At least one face is required" }
        }
    }

    /** No face was found. */
    data object NoFace : DetectionResult

    /** Faces were found, but all are too uncertain, too small, or reach outside the frame. */
    data object Unusable : DetectionResult
}
