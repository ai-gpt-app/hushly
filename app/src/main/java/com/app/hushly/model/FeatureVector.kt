package com.app.hushly.model

/**
 * Fixed-length list of numbers that describes a face.
 *
 * @param source at least one value. It is copied, so later changes to it have no effect.
 * @throws IllegalArgumentException if [source] is empty
 */
internal class FeatureVector(source: FloatArray) {

    private val values: FloatArray = source.copyOf()

    init {
        require(values.isNotEmpty()) { "Feature vector must not be empty" }
    }

    /** Number of values in this vector. */
    val size: Int
        get() = values.size

    /**
     * Returns the value at [index].
     *
     * @throws IllegalArgumentException if [index] is outside the vector
     */
    fun valueAt(index: Int): Float {
        require(index in values.indices) { "Index outside the feature vector" }
        return values[index]
    }
}