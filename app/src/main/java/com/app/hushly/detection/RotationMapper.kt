package com.app.hushly.detection

import com.app.hushly.camera.ImageSize
import com.app.hushly.config.Config
import com.app.hushly.model.Point
import com.app.hushly.model.isQuarterTurn

/**
 * Moves points and boxes the same way [com.app.hushly.preprocessing.GrayImageRotator] moves
 * pixels: a clockwise turn of the whole image. [size] is always the size before the turn.
 * Positions are in pixel units, where pixel (i, j) covers x from i to i + 1 and y from j to j + 1.
 */
internal object RotationMapper {

    /**
     * Returns where [point] lands after turning an image of [size] clockwise by [degrees].
     *
     * @throws IllegalArgumentException if [degrees] is not 0, 90, 180 or 270
     */
    fun rotatePoint(point: Point, size: ImageSize, degrees: Int): Point {
        requireQuarterTurn(degrees)
        return when (degrees) {
            Config.QUARTER_TURN_DEGREES -> Point(size.height - point.y, point.x)
            Config.HALF_TURN_DEGREES -> Point(size.width - point.x, size.height - point.y)
            Config.THREE_QUARTER_TURN_DEGREES -> Point(point.y, size.width - point.x)
            else -> point
        }
    }

    /** Returns [box] after the turn. See [rotatePoint] for the rules. */
    fun rotateBox(box: Box, size: ImageSize, degrees: Int): Box {
        val first = rotatePoint(Point(box.left, box.top), size, degrees)
        val second = rotatePoint(Point(box.right, box.bottom), size, degrees)
        return Box(
            minOf(first.x, second.x),
            minOf(first.y, second.y),
            maxOf(first.x, second.x),
            maxOf(first.y, second.y),
        )
    }

    /** Returns [face] after the turn: its box and both eyes. See [rotatePoint] for the rules. */
    fun rotateFace(face: MappedFace, size: ImageSize, degrees: Int): MappedFace = MappedFace(
        rotateBox(face.box, size, degrees),
        face.leftEye?.let { rotatePoint(it, size, degrees) },
        face.rightEye?.let { rotatePoint(it, size, degrees) },
    )

    /**
     * Returns the size of an image of [size] after the turn. Quarter and three-quarter turns
     * swap the width and the height.
     *
     * @throws IllegalArgumentException if [degrees] is not 0, 90, 180 or 270
     */
    fun rotatedSize(size: ImageSize, degrees: Int): ImageSize {
        requireQuarterTurn(degrees)
        val swapsSides = degrees == Config.QUARTER_TURN_DEGREES ||
                degrees == Config.THREE_QUARTER_TURN_DEGREES
        return if (swapsSides) ImageSize(size.height, size.width) else size
    }

    private fun requireQuarterTurn(degrees: Int) {
        require(degrees.isQuarterTurn()) { "Rotation must be 0, 90, 180 or 270 degrees" }
    }
}