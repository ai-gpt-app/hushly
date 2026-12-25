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
     * Crops and levels the face at [location], measures its light, then applies the steps.
     * The light is measured first because the steps would hide a dark face.
     *
     * @throws IllegalArgumentException if the face region leaves [frame]
     */
    fun prepareWithStats(frame: GrayImage, location: FaceLocation): PreparedFace {
        val cropped = geometry.normalize(frame, location)
        val face = steps.fold(cropped) { image, step -> step.apply(image) }
        return PreparedFace(face, BrightnessMeter.measure(cropped))
    }
}
