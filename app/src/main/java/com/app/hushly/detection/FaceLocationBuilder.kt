package com.app.hushly.detection

import com.app.hushly.camera.ImageSize
import com.app.hushly.config.Config
import com.app.hushly.model.EyePair
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.Point
import com.app.hushly.preprocessing.FaceRegionMapper
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.hypot

/** Turns a detected box and eyes into a [FaceLocation], or refuses if the face is unusable. */
internal object FaceLocationBuilder {

    /**
     * Returns the location of the face in an upright image of [image] size, or null if the
     * face is narrower than [Config.MIN_FACE_WIDTH_RATIO] of the image or [box] reaches
     * outside it. The box edges are rounded outwards to whole pixels.
     *
     * The eyes are kept only if both are given, inside the box, and at least
     * [Config.MIN_EYE_DISTANCE_RATIO] of the box width apart, and if the face turned level
     * still fits inside the image. Otherwise the plain box is returned with no eyes. The eyes
     * are put in order by x, so which one the phone calls "left" does not matter.
     */
    fun build(box: Box, leftEye: Point?, rightEye: Point?, image: ImageSize): FaceLocation? {
        if (box.width < image.width * Config.MIN_FACE_WIDTH_RATIO) return null
        if (!isInside(box, image)) return null
        val plain = plainLocation(box)
        val levelled = levelEyes(box, leftEye, rightEye)?.let { plain.copy(eyes = it) }
        return if (levelled != null && fits(levelled, image)) levelled else plain
    }

    private fun plainLocation(box: Box): FaceLocation {
        val left = floor(box.left).toInt()
        val top = floor(box.top).toInt()
        return FaceLocation(
            left,
            top,
            ceil(box.right).toInt() - left,
            ceil(box.bottom).toInt() - top,
        )
    }

    private fun levelEyes(box: Box, first: Point?, second: Point?): EyePair? {
        if (first == null || second == null) return null
        if (!isInside(box, first) || !isInside(box, second)) return null
        if (hypot(first.x - second.x, first.y - second.y) < box.width * Config.MIN_EYE_DISTANCE_RATIO) {
            return null
        }
        return if (first.x <= second.x) EyePair(first, second) else EyePair(second, first)
    }

    private fun isInside(box: Box, image: ImageSize): Boolean =
        box.left >= 0f && box.top >= 0f &&
                box.right <= image.width.toFloat() && box.bottom <= image.height.toFloat()

    private fun isInside(box: Box, point: Point): Boolean =
        point.x in box.left..box.right && point.y in box.top..box.bottom

    private fun fits(location: FaceLocation, image: ImageSize): Boolean =
        FaceRegionMapper(location).fitsInside(image.width, image.height)
}