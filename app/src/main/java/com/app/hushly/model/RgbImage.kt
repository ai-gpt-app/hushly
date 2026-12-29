package com.app.hushly.model

/** A colour picture. Each entry of [pixels] is 0xRRGGBB, row by row. */
internal class RgbImage(val width: Int, val height: Int, val pixels: IntArray) {

    init {
        require(width > 0 && height > 0 && pixels.size == width * height) { "Wrong size" }
    }

    /** Returns the picture turned clockwise by [degrees], a multiple of 90. */
    fun rotated(degrees: Int): RgbImage = when (degrees) {
        0 -> this
        90 -> RgbImage(height, width, turn { x, y -> (height - 1 - x) * width + y })
        180 -> RgbImage(width, height, IntArray(pixels.size) { pixels[pixels.size - 1 - it] })
        270 -> RgbImage(height, width, turn { x, y -> x * width + width - 1 - y })
        else -> throw IllegalArgumentException("Rotation must be a quarter turn")
    }

    /** Builds a picture of swapped size, taking each pixel from where [source] says. */
    private fun turn(source: (Int, Int) -> Int): IntArray =
        IntArray(pixels.size) { pixels[source(it % height, it / height)] }
}
