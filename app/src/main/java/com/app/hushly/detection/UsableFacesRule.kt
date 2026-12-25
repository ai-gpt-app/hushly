package com.app.hushly.detection

import com.app.hushly.config.Config
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.GrayImage

/**
 * Applies the rule shared by every detector. Weak and unusable faces are dropped. The rest are
 * ordered by area, largest first, and at most [Config.MAX_DETECTED_FACES] are kept.
 *
 * @param faces everything the detector reported
 * @param isStrong whether a face is trustworthy enough to consider
 * @param toLocation the face's place in the upright image, or null if it is unusable
 * @param uprightImage builds the upright image, only called when a usable face remains
 * @return NoFace for empty input, Unusable if no face survives, otherwise Detected
 */
internal fun <T> detectUsableFaces(
    faces: List<T>,
    isStrong: (T) -> Boolean,
    toLocation: (T) -> FaceLocation?,
    uprightImage: () -> GrayImage,
): DetectionResult {
    if (faces.isEmpty()) return DetectionResult.NoFace
    val locations = largestFirst(faces.filter(isStrong).mapNotNull(toLocation))
    if (locations.isEmpty()) return DetectionResult.Unusable
    return DetectionResult.Detected(uprightImage(), locations)
}

private fun largestFirst(locations: List<FaceLocation>): List<FaceLocation> =
    locations.sortedByDescending { it.width.toLong() * it.height }.take(Config.MAX_DETECTED_FACES)
