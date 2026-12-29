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

    /** Returns the picture at half size, each pixel the average of four. */
    fun halved(): RgbImage {
        val small = IntArray((width / 2) * (height / 2)) {
            val at = (it / (width / 2)) * 2 * width + (it % (width / 2)) * 2
            average(pixels[at], pixels[at + 1], pixels[at + width], pixels[at + width + 1])
        }
        return RgbImage(width / 2, height / 2, small)
    }

    /** Returns the part of the picture inside the given box, cut to the picture's edges. */
    fun crop(left: Int, top: Int, width: Int, height: Int): RgbImage {
        val x0 = left.coerceIn(0, this.width - 1)
        val y0 = top.coerceIn(0, this.height - 1)
        val w = (left + width).coerceIn(x0 + 1, this.width) - x0
        val h = (top + height).coerceIn(y0 + 1, this.height) - y0
        val part = IntArray(w * h) { pixels[(y0 + it / w) * this.width + x0 + it % w] }
        return RgbImage(w, h, part)
    }

    private fun average(a: Int, b: Int, c: Int, d: Int): Int {
        var result = 0
        for (shift in 0..16 step 8) {
            val sum = (a shr shift and 0xFF) + (b shr shift and 0xFF) +
                (c shr shift and 0xFF) + (d shr shift and 0xFF)
            result = result or (sum / 4 shl shift)
        }
        return result
    }

    /** Builds a picture of swapped size, taking each pixel from where [source] says. */
    private fun turn(source: (Int, Int) -> Int): IntArray =
        IntArray(pixels.size) { pixels[source(it % height, it / height)] }
}
