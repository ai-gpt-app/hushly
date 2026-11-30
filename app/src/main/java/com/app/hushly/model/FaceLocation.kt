package com.app.hushly.model

/**
 * Where a face is in the frame: a box in pixels, plus both eyes when the detector found them.
 *
 * @param left x of the box's left edge
 * @param top y of the box's top edge
 * @param width box width, at least 1
 * @param height box height, at least 1
 * @param eyes eye positions, or null when they were not detected
 * @throws IllegalArgumentException if the box has no area
 */
internal data class FaceLocation(
    val left: Int,
    val top: Int,
    val width: Int,
    val height: Int,
    val eyes: EyePair? = null,
) {
    init {
        require(width >= 1 && height >= 1) { "Face box must be at least 1x1" }
    }
}