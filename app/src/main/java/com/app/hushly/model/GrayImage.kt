package com.app.hushly.model

import com.app.hushly.config.Config

/**
 * Grayscale image with one value from 0 to [Config.MAX_PIXEL_VALUE] per pixel, row by row.
 *
 * @param width pixels per row, at least 1
 * @param height number of rows, at least 1
 * @param source exactly width * height values. It is copied, so later changes to it
 *     have no effect on this image.
 * @throws IllegalArgumentException if the size or any pixel value is invalid
 */
internal class GrayImage(val width: Int, val height: Int, source: IntArray) {

    private val pixels: IntArray = source.copyOf()

    init {
        require(width >= 1 && height >= 1) { "Image size must be at least 1x1" }
        require(pixels.size == width * height) { "Pixel count must equal width * height" }
        require(pixels.all { it in 0..Config.MAX_PIXEL_VALUE }) { "Pixel value out of range" }
    }

    /**
     * Returns the pixel value at column [x] and row [y].
     *
     * @throws IllegalArgumentException if the position is outside the image
     */
    fun pixelAt(x: Int, y: Int): Int {
        require(x in 0 until width && y in 0 until height) { "Position outside the image" }
        return pixels[y * width + x]
    }
}