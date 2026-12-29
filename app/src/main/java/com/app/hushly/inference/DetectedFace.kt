package com.app.hushly.inference

/**
 * A face found by YuNet. [points] holds x and y of the right eye, left eye, nose tip and the
 * right and left corners of the mouth, in pixels.
 */
internal class DetectedFace(
    val left: Float,
    val top: Float,
    val width: Float,
    val height: Float,
    val points: FloatArray,
    val score: Float,
)
