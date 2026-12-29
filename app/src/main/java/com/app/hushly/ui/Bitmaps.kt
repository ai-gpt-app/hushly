package com.app.hushly.ui

import android.graphics.Bitmap
import android.graphics.Color
import com.app.hushly.model.RgbImage

/** The picture as an opaque Android bitmap. */
internal fun RgbImage.toBitmap(): Bitmap {
    val opaque = IntArray(pixels.size) { pixels[it] or Color.BLACK }
    return Bitmap.createBitmap(opaque, width, height, Bitmap.Config.ARGB_8888)
}
