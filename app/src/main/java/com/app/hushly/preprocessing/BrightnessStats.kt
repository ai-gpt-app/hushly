package com.app.hushly.preprocessing

/** How light a face is ([mean]) and how much it varies ([standardDeviation]), in gray levels. */
internal data class BrightnessStats(
    val mean: Float,
    val standardDeviation: Float,
    val sharpness: Float = 0f,
)
