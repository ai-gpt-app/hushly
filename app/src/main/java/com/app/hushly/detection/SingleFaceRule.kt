package com.app.hushly.detection

/**
 * Applies the "exactly one trustworthy face" rule shared by every detector. No faces at all
 * is NoFace. Faces that are all untrustworthy give Unusable. More than one trustworthy face
 * gives MultipleFaces. A single trustworthy face is passed to [onSingle].
 */
internal fun <T> detectSingleFace(
    faces: List<T>,
    isStrong: (T) -> Boolean,
    onSingle: (T) -> DetectionResult,
): DetectionResult {
    if (faces.isEmpty()) return DetectionResult.NoFace
    val strong = faces.filter(isStrong)
    return when (strong.size) {
        0 -> DetectionResult.Unusable
        1 -> onSingle(strong.first())
        else -> DetectionResult.MultipleFaces
    }
}