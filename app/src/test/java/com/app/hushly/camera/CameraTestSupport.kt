package com.app.hushly.camera

import com.app.hushly.preprocessing.buildImage

/** Builds a frame with a patterned image. */
internal fun cameraFrame(): CameraFrame = CameraFrame(
    buildImage(32, 24) { x, y -> (x + y * 7) % 256 },
    0,
    ImageSize(64, 48),
    true,
    emptyList(),
)
