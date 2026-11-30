package com.app.hushly.preprocessing

import com.app.hushly.model.GrayImage
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals

/** Builds an image whose pixel at column x and row y is [valueAt] (x, y). */
internal fun buildImage(width: Int, height: Int, valueAt: (Int, Int) -> Int): GrayImage =
    GrayImage(width, height, IntArray(width * height) { valueAt(it % width, it / width) })

/** Fails unless both images have the same size and the same pixels. */
internal fun assertSameImage(expected: GrayImage, actual: GrayImage) {
    assertEquals(expected.width, actual.width)
    assertEquals(expected.height, actual.height)
    assertArrayEquals(expected.pixelValues(), actual.pixelValues())
}