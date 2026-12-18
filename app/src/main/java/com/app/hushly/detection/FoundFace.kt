package com.app.hushly.detection

import com.app.hushly.model.Point

/**
 * A face as the platform detector reports it: the middle between the eyes, the distance
 * between them, and how sure it is.
 *
 * @param midPoint point halfway between the eyes, in pixels of the image that was searched
 * @param eyesDistance distance between the eyes in pixels, above 0
 * @param confidence from 0 to 1
 * @throws IllegalArgumentException if a value is outside its range or not a number
 */
internal data class FoundFace(val midPoint: Point, val eyesDistance: Float, val confidence: Float) {

    init {
        require(eyesDistance > 0f && eyesDistance.isFinite()) { "Eye distance must be positive" }
        require(confidence in 0f..1f) { "Confidence must be from 0 to 1" }
    }
}