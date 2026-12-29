package com.app.hushly.recognition

import com.app.hushly.model.FeatureVector
import com.app.hushly.model.RgbImage

/** The faces of one frame as feature vectors, or why there are none. */
internal sealed interface DescribeResult {

    /**
     * At least one face passed the quality gate.
     *
     * @param vectors descriptions of the faces that passed, largest face first
     * @param faceCount usable faces found, counted before the quality gate
     */
    class Described(
        vectors: List<FeatureVector>,
        val faceCount: Int,
        val portrait: RgbImage? = null,
    ) : DescribeResult {

        /** A private copy of the descriptions. Never empty. */
        val vectors: List<FeatureVector> = vectors.toList()

        init {
            require(this.vectors.isNotEmpty()) { "At least one vector is required" }
            require(faceCount >= this.vectors.size) { "Face count is too small" }
        }
    }

    /** No face could be described, because of [reason]. */
    data class Rejected(val reason: RejectReason) : DescribeResult
}
