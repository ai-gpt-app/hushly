package com.app.hushly.matching

import com.app.hushly.config.Config
import com.app.hushly.model.FeatureVector

/**
 * Sets match thresholds from the enrolled samples by leave-one-out testing.
 *
 * Each person's threshold is their largest leave-one-out distance times [headroomRatio].
 * The samples are accepted only if the other person's closest sample is at least
 * threshold times [marginRatio] away, for both people.
 */
internal class ThresholdCalibrator(
    private val finder: NearestDistanceFinder,
    private val headroomRatio: Float = Config.THRESHOLD_HEADROOM_RATIO,
    private val marginRatio: Float = Config.MATCH_MARGIN_RATIO,
) {

    /**
     * Calibrates on [templates] and returns the thresholds with a report, or a rejection.
     *
     * @throws IllegalArgumentException if either person has fewer than
     *     [Config.MIN_CALIBRATION_SAMPLES] samples
     */
    fun calibrate(templates: EnrolledTemplates): CalibrationResult {
        require(hasEnoughSamples(templates)) { "Each person needs more samples" }
        val report = buildReport(templates)
        val childMax = report.maxChildGenuineDistance * headroomRatio
        val parentMax = report.maxParentGenuineDistance * headroomRatio
        val isWellSeparated = isSeparated(childMax, report.minChildImpostorDistance) &&
                isSeparated(parentMax, report.minParentImpostorDistance)
        return if (isWellSeparated) {
            CalibrationResult.Accepted(MatchThresholds(childMax, parentMax, marginRatio), report)
        } else {
            CalibrationResult.Rejected(report)
        }
    }

    private fun hasEnoughSamples(templates: EnrolledTemplates): Boolean =
        templates.child.size >= Config.MIN_CALIBRATION_SAMPLES &&
                templates.parent.size >= Config.MIN_CALIBRATION_SAMPLES

    private fun buildReport(templates: EnrolledTemplates) = LeaveOneOutReport(
        maxChildGenuineDistance = maxLeaveOneOut(templates.child),
        minChildImpostorDistance = minDistanceToSet(templates.parent, templates.child),
        maxParentGenuineDistance = maxLeaveOneOut(templates.parent),
        minParentImpostorDistance = minDistanceToSet(templates.child, templates.parent),
    )

    private fun maxLeaveOneOut(samples: List<FeatureVector>): Float =
        samples.indices.maxOf { index ->
            val others = samples.filterIndexed { other, _ -> other != index }
            finder.nearest(samples[index], others)
        }

    private fun minDistanceToSet(probes: List<FeatureVector>, set: List<FeatureVector>): Float =
        probes.minOf { finder.nearest(it, set) }

    private fun isSeparated(threshold: Float, minImpostorDistance: Float): Boolean =
        minImpostorDistance >= threshold * marginRatio
}