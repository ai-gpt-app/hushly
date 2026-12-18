package com.app.hushly.camera

import com.app.hushly.model.GrayImage

/** Returns a one-pixel frame with no faces, for tests that only need some frame. */
/** Returns a one-pixel frame with no faces, for tests that only need some frame. */
internal fun testFrame(rotationDegrees: Int = 0): CameraFrame = CameraFrame(
    GrayImage(1, 1, intArrayOf(0)),
    rotationDegrees,
    ImageSize(1, 1),
    false,
    emptyList(),
)