package com.app.hushly.preprocessing

import com.app.hushly.model.GrayImage

/** One lighting correction applied to a face image. Steps can be combined in any order. */
internal fun interface PhotometricStep {

    /** Returns a corrected copy of [face] with the same size. [face] itself is not changed. */
    fun apply(face: GrayImage): GrayImage
}