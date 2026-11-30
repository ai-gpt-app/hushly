package com.app.hushly.preprocessing

import com.app.hushly.model.GrayImage

/** Returns a new array with every pixel value of this image, row by row. */
internal fun GrayImage.pixelValues(): IntArray =
    IntArray(width * height) { index -> pixelAt(index % width, index / width) }

/**
 * Returns a new image of the same size where each pixel value is replaced by [transform].
 *
 * @throws IllegalArgumentException if [transform] returns a value outside 0..255
 */
internal fun GrayImage.mapPixels(transform: (Int) -> Int): GrayImage =
    GrayImage(width, height, IntArray(width * height) { index ->
        transform(pixelAt(index % width, index / width))
    })