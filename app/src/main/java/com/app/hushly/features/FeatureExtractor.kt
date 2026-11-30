package com.app.hushly.features

import com.app.hushly.model.FeatureVector
import com.app.hushly.model.GrayImage

/** Turns a face image into a [FeatureVector]. Other algorithms can implement this later. */
internal interface FeatureExtractor {

    /**
     * Describes [face] as a [FeatureVector]. The same image always gives the same vector.
     *
     * @throws IllegalArgumentException if the image is too small for this extractor
     */
    fun extract(face: GrayImage): FeatureVector
}