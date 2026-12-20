package com.app.hushly.matching

/**
 * Distances measured on the enrolled samples. It holds numbers only, never face data. Each
 * sample is compared with the child's other samples, itself left out, and the distance to the
 * closest one is recorded. A small gap between the mean and the maximum means the samples
 * are consistent.
 */
internal data class LeaveOneOutReport(
    val maxGenuineDistance: Float,
    val meanGenuineDistance: Float,
)