package com.app.hushly.camera

import com.app.hushly.model.Point

/** Width and height of a camera image or sensor area. */
internal data class ImageSize(val width: Int, val height: Int) {
    init {
        require(width > 0 && height > 0) { "Image dimensions must be positive" }
    }
}

/** A face and optional eye positions reported by Android. */
internal data class HardwareFace(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
    val leftEye: Point?,
    val rightEye: Point?,
    val score: Int,
)

