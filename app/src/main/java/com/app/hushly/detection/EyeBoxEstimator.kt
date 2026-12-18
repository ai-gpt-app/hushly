package com.app.hushly.detection

import com.app.hushly.config.Config

/**
 * Guesses a face box from the distance between the eyes, for the platform detector, which
 * reports no box. Every proportion here is a rough estimate.
 */
internal object EyeBoxEstimator {

    /** Returns a square box that is [Config.EYE_DISTANCE_TO_FACE_WIDTH] times the eye distance wide. */
    fun boxFor(face: FoundFace): Box {
        val side = face.eyesDistance * Config.EYE_DISTANCE_TO_FACE_WIDTH
        val left = face.midPoint.x - side * Config.HALF
        val top = face.midPoint.y - side * Config.EYE_LINE_POSITION
        return Box(left, top, left + side, top + side)
    }
}