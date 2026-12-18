package com.app.hushly.detection

import com.app.hushly.config.Config
import com.app.hushly.model.GrayImage

/** Prepares a gray image for the platform detector, which wants colour pixels and an even width. */
internal object GrayArgbConverter {

    private const val GREEN_SHIFT = Config.BITS_PER_BYTE
    private const val RED_SHIFT = 2 * Config.BITS_PER_BYTE

    /** Returns the largest even number that is not above [width], which may be 0. */
    fun evenWidth(width: Int): Int = width - width % 2

    /**
     * Returns the first [width] columns of [image] as opaque gray colours, row by row.
     *
     * @throws IllegalArgumentException if [width] is below 1 or wider than the image
     */
    fun toOpaqueGray(image: GrayImage, width: Int): IntArray {
        require(width in 1..image.width) { "Width must fit the image" }
        return IntArray(width * image.height) { index ->
            gray(image.pixelAt(index % width, index / width))
        }
    }

    private fun gray(value: Int): Int =
        Config.OPAQUE_BLACK_ARGB or (value shl RED_SHIFT) or (value shl GREEN_SHIFT) or value
}