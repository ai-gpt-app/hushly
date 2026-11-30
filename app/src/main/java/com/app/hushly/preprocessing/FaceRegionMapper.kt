package com.app.hushly.preprocessing

import com.app.hushly.config.Config
import com.app.hushly.model.EyePair
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.Point
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Maps pixels of the normalised face back to positions in the camera frame.
 *
 * The face box is turned around its centre so that the eye line becomes level. Without
 * eye positions the box is not turned. Output pixel (0, 0) is the top-left of the face.
 */
internal class FaceRegionMapper(private val location: FaceLocation) {

    private val angle: Float = levelingAngle(location.eyes)
    private val cosine: Float = cos(angle)
    private val sine: Float = sin(angle)
    private val centerX: Float = location.left + location.width * HALF
    private val centerY: Float = location.top + location.height * HALF

    /** Returns the frame position that output pixel ([column], [row]) is read from. */
    fun sourcePointFor(column: Int, row: Int): Point = rotatedAroundCentre(
        offsetFor(column, location.width),
        offsetFor(row, location.height),
    )

    /** Returns the four corners of the (turned) face region in the frame. */
    fun corners(): List<Point> {
        val halfWidth = location.width * HALF
        val halfHeight = location.height * HALF
        return listOf(
            -halfWidth to -halfHeight,
            halfWidth to -halfHeight,
            halfWidth to halfHeight,
            -halfWidth to halfHeight,
        ).map { (dx, dy) -> rotatedAroundCentre(dx, dy) }
    }

    /** Returns true if the whole face region lies inside a frame of the given size. */
    fun fitsInside(frameWidth: Int, frameHeight: Int): Boolean =
        corners().all { it.x in 0f..frameWidth.toFloat() && it.y in 0f..frameHeight.toFloat() }

    private fun offsetFor(index: Int, boxSize: Int): Float =
        ((index + Config.PIXEL_CENTER_OFFSET) / Config.FACE_SIZE - HALF) * boxSize

    private fun rotatedAroundCentre(dx: Float, dy: Float): Point = Point(
        centerX + dx * cosine - dy * sine,
        centerY + dx * sine + dy * cosine,
    )

    private fun levelingAngle(eyes: EyePair?): Float =
        if (eyes == null) 0f else atan2(eyes.right.y - eyes.left.y, eyes.right.x - eyes.left.x)

    private companion object {
        /** One half, used for the centre and half-sizes of the face box. */
        const val HALF = 0.5f
    }
}