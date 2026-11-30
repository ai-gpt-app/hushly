package com.app.hushly.matching

/**
 * Distances measured on the enrolled samples. It holds numbers only, never face data.
 * "Genuine" compares a sample with the same person's other samples (itself left out).
 * "Impostor" compares the other person's samples with this person's samples.
 */
internal data class LeaveOneOutReport(
    val maxChildGenuineDistance: Float,
    val minChildImpostorDistance: Float,
    val maxParentGenuineDistance: Float,
    val minParentImpostorDistance: Float,
)