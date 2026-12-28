package com.app.hushly.recognition

import com.app.hushly.config.Config
import com.app.hushly.preprocessing.BrightnessStats

/** Refuses faces that are lit too badly to be compared. */
internal class FaceQualityGate(private val minSharpness: Float = 0f) {

    /**
     * Returns why [stats] are not good enough, or null if they are. Darkness is checked first,
     * then brightness, then contrast. A value exactly on a limit passes.
     */
    fun check(stats: BrightnessStats): RejectReason? = when {
        stats.mean < Config.MIN_FACE_BRIGHTNESS -> RejectReason.TooDark
        stats.mean > Config.MAX_FACE_BRIGHTNESS -> RejectReason.TooBright
        stats.standardDeviation < Config.MIN_FACE_CONTRAST -> RejectReason.LowContrast
        stats.sharpness < minSharpness -> RejectReason.Blurry
        else -> null
    }
}
