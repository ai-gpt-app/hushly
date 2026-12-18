package com.app.hushly.preprocessing

import com.app.hushly.config.Config
import com.app.hushly.model.GrayImage
import com.app.hushly.model.isQuarterTurn

/** Rotates grayscale pixels clockwise by a supported quarter turn. */
internal object GrayImageRotator {

    /**
     * Returns [image] rotated clockwise by [degrees].
     *
     * @param image grayscale image to rotate
     * @param degrees clockwise turn in degrees
     * @return the rotated grayscale image
     * @throws IllegalArgumentException if [degrees] is not 0, 90, 180 or 270
     */
    fun rotate(image: GrayImage, degrees: Int): GrayImage {
        require(degrees.isQuarterTurn()) { "Rotation must be 0, 90, 180 or 270 degrees" }
        val rotatedWidth = rotatedWidth(image, degrees)
        val pixels = rotatePixels(image, degrees, rotatedWidth)
        return GrayImage(rotatedWidth, rotatedHeight(image, degrees), pixels)
    }

    /** Returns the image width after the requested turn.
     * @param image image whose dimensions are used
     * @param degrees clockwise turn in degrees
     * @return width after rotation
     */
    private fun rotatedWidth(image: GrayImage, degrees: Int): Int =
        if (swapsSides(degrees)) image.height else image.width

    /** Returns the image height after the requested turn.
     * @param image image whose dimensions are used
     * @param degrees clockwise turn in degrees
     * @return height after rotation
     */
    private fun rotatedHeight(image: GrayImage, degrees: Int): Int =
        if (swapsSides(degrees)) image.width else image.height

    /** Reports whether the turn swaps image width and height.
     * @param degrees clockwise turn in degrees
     * @return true for 90- or 270-degree turns
     */
    private fun swapsSides(degrees: Int): Boolean =
        degrees == Config.QUARTER_TURN_DEGREES || degrees == Config.THREE_QUARTER_TURN_DEGREES

    /** Moves each source pixel to its clockwise destination.
     * @param image source grayscale image
     * @param degrees clockwise turn in degrees
     * @param rotatedWidth width of the destination image
     * @return destination pixels in row-major order
     */
    private fun rotatePixels(image: GrayImage, degrees: Int, rotatedWidth: Int): IntArray {
        val pixels = IntArray(image.width * image.height)
        for (index in pixels.indices) {
            val x = index % image.width
            val y = index / image.width
            pixels[destinationIndex(x, y, image, degrees, rotatedWidth)] = image.pixelAt(x, y)
        }
        return pixels
    }

    /** Returns the row-major destination index of source pixel ([x], [y]).
     * @param x source pixel column
     * @param y source pixel row
     * @param image source image dimensions
     * @param degrees clockwise turn in degrees
     * @param width destination image width
     * @return destination index in row-major order
     */
    private fun destinationIndex(x: Int, y: Int, image: GrayImage, degrees: Int, width: Int): Int =
        when (degrees) {
            Config.QUARTER_TURN_DEGREES -> x * width + image.height - 1 - y
            Config.HALF_TURN_DEGREES -> (image.height - 1 - y) * width + image.width - 1 - x
            Config.THREE_QUARTER_TURN_DEGREES -> (image.width - 1 - x) * width + y
            else -> y * width + x
        }
}

