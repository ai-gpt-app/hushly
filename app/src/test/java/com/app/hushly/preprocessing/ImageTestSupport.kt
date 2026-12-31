package com.app.hushly.preprocessing

import com.app.hushly.model.GrayImage

/** Builds an image whose pixel at column x and row y is [valueAt] (x, y). */
internal fun buildImage(width: Int, height: Int, valueAt: (Int, Int) -> Int): GrayImage =
    GrayImage(width, height, IntArray(width * height) { valueAt(it % width, it / width) })
