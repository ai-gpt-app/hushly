package com.app.hushly.model

/**
 * Positions of both eyes in frame pixels. [left] is the eye on the left side of the image.
 *
 * @throws IllegalArgumentException if both eyes are at the same position, or if the
 *     right eye lies to the left of the left eye (an upside-down face)
 */
internal data class EyePair(val left: Point, val right: Point) {

    init {
        require(left != right) { "Eyes must be at different positions" }
        require(right.x >= left.x) { "Right eye must not lie left of the left eye" }
    }
}