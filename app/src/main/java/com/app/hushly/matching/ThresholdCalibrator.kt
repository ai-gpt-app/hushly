package com.app.hushly.matching

import com.app.hushly.config.Config
import com.app.hushly.model.FeatureVector

/**
 * Sets the child's distance limit from the enrolled samples by leave-one-out testing. The
 * limit is the largest leave-one-out distance times [headroomRatio], so a new picture of the
 * child, which varies a little from the samples, still matches.
 *
 * @param headroomRatio how much room to add above the largest distance, at least 1
 * @throws IllegalArgumentException if [headroomRatio] is below 1
 */
internal class ThresholdCalibrator(
    private val finder: NearestDistanceFinder,
    private val headroomRatio: Float = Config.THRESHOLD_HEADROOM_RATIO,
) {
    init {
        require(headroomRatio >= 1f) { "Headroom ratio must be at least 1" }
    }

    /**
     * Returns the limit and the report for [templates].
     *
     * @throws IllegalArgumentException if there are fewer than [Config.MIN_CALIBRATION_SAMPLES]
     *     samples
     */
    fun calibrate(templates: ChildTemplates): Calibration {
        require(templates.samples.size >= Config.MIN_CALIBRATION_SAMPLES) {
            "More samples are needed"
        }
        val distances = leaveOneOutDistances(templates.samples)
        val report = LeaveOneOutReport(distances.max(), distances.average().toFloat())
        return Calibration(ChildMatchThreshold(typical(distances) * headroomRatio), report)
    }

    /** A high percentile short of the worst, so that unusual samples cannot widen the limit. */
    private fun typical(distances: List<Float>): Float =
        distances.sorted()[((distances.size - 1) * Config.THRESHOLD_PERCENTILE).toInt()]

    private fun leaveOneOutDistances(samples: List<FeatureVector>): List<Float> =
        samples.indices.map { index ->
            val others = samples.filterIndexed { other, _ -> other != index }
            finder.nearest(samples[index], others)
        }
}