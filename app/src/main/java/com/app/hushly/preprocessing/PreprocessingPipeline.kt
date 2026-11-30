package com.app.hushly.preprocessing

import com.app.hushly.model.FaceLocation
import com.app.hushly.model.GrayImage

/**
 * Turns a camera frame and a face location into a normalised face: first the geometry
 * step, then each lighting step in the given order. The step list is copied.
 */
internal class PreprocessingPipeline(
    private val geometry: FaceGeometryNormalizer,
    steps: List<PhotometricStep>,
) {
    private val steps: List<PhotometricStep> = steps.toList()

    /**
     * Returns the prepared face.
     *
     * @throws IllegalArgumentException if the face region lies outside [frame]
     */
    fun prepare(frame: GrayImage, location: FaceLocation): GrayImage =
        steps.fold(geometry.normalize(frame, location)) { face, step -> step.apply(face) }
}