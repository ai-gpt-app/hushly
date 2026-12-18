package com.app.hushly.detection

import com.app.hushly.model.Point

/**
 * A face as the platform detector reports it: the middle between the eyes, the distance
 * between them, and how sure it is.
 *
 * @param midPoint point halfway between the eyes, in pixels of the image that was searched.
 *     Both coordinates must be finite.
 * @param eyesDistance distance between the eyes in pixels, above 0 and finite
 * @param confidence from 0 to 1
 * @throws IllegalArgumentException if a value is outside its range or not a number
 */
internal data class FoundFace(val midPoint: Point, val eyesDistance: Float, val confidence: Float) {

    init {
        require(isValid(midPoint, eyesDistance, confidence)) { "Face values are out of range" }
    }

    companion object {

        /** Returns the face, or null if any value is out of range or not a number. */
        fun orNull(midPoint: Point, eyesDistance: Float, confidence: Float): FoundFace? =
            if (isValid(midPoint, eyesDistance, confidence)) {
                FoundFace(midPoint, eyesDistance, confidence)
            } else {
                null
            }

        private fun isValid(midPoint: Point, eyesDistance: Float, confidence: Float): Boolean =
            midPoint.x.isFinite() && midPoint.y.isFinite() &&
                    eyesDistance > 0f && eyesDistance.isFinite() &&
                    confidence in 0f..1f
    }
}