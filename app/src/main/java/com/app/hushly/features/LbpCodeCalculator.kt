package com.app.hushly.features

import com.app.hushly.model.GrayImage

/**
 * Computes the 8-bit Local Binary Pattern code of a pixel.
 *
 * Neighbours are read clockwise starting at the top-left, and neighbour number n sets
 * bit n of the code. A neighbour sets its bit when it is greater than or equal to the
 * centre pixel.
 */
internal object LbpCodeCalculator {

    /** Column and row offsets of the neighbours, clockwise from the top-left. */
    private val neighbourOffsets: List<Pair<Int, Int>> = listOf(
        -1 to -1, 0 to -1, 1 to -1, 1 to 0, 1 to 1, 0 to 1, -1 to 1, -1 to 0,
    )

    /**
     * Returns the LBP code of the pixel at column [x] and row [y] of [image].
     *
     * @throws IllegalArgumentException if the pixel is on the image border, because it
     *     then has fewer than 8 neighbours
     */
    fun codeAt(image: GrayImage, x: Int, y: Int): Int {
        require(hasAllNeighbours(image, x, y)) { "Pixel must have 8 neighbours" }
        val centre = image.pixelAt(x, y)
        return neighbourOffsets.foldIndexed(0) { bit, code, (dx, dy) ->
            if (image.pixelAt(x + dx, y + dy) >= centre) code or (1 shl bit) else code
        }
    }

    private fun hasAllNeighbours(image: GrayImage, x: Int, y: Int): Boolean =
        x in 1 until image.width - 1 && y in 1 until image.height - 1
}