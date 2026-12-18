package com.app.hushly.detection

/**
 * A rectangle in image pixel coordinates, with x growing to the right and y growing down.
 *
 * @throws IllegalArgumentException if an edge is not a finite number, or the box has no area
 */
internal data class Box(val left: Float, val top: Float, val right: Float, val bottom: Float) {

    init {
        require(left.isFinite() && top.isFinite() && right.isFinite() && bottom.isFinite()) {
            "Box edges must be finite numbers"
        }
        require(right > left && bottom > top) { "Box must have an area" }
    }

    /** Distance from the left edge to the right edge. */
    val width: Float
        get() = right - left

    /** Distance from the top edge to the bottom edge. */
    val height: Float
        get() = bottom - top
}