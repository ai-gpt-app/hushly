package com.app.hushly.enrollment

import com.app.hushly.camera.CameraFrame
import com.app.hushly.clock.Clock
import com.app.hushly.config.Config
import com.app.hushly.model.FeatureVector
import com.app.hushly.recognition.DescribeResult
import com.app.hushly.recognition.FrameDescriber
import com.app.hushly.recognition.RejectReason

/**
 * Collects face samples for enrollment from frames that show exactly one usable face. It is
 * not thread safe. [EnrollmentSession] guards it.
 *
 * @throws IllegalArgumentException if [target] is below
 *     [Config.MIN_CALIBRATION_SAMPLES] or [maxAttempts] is below [target]
 */
internal class SampleCollector(
    private val describer: FrameDescriber,
    private val clock: Clock,
    val target: Int = Config.ENROLLMENT_SAMPLE_COUNT,
    private val maxAttempts: Int = Config.ENROLLMENT_MAX_ATTEMPTS,
    private val intervalMillis: Long = Config.ENROLLMENT_ATTEMPT_INTERVAL_MILLIS,
) {

    private val samples = mutableListOf<FeatureVector>()
    private val rejections = LinkedHashMap<RejectReason, Int>()
    private var attempts = 0
    private var lastAttemptMillis: Long? = null
    private var finalOutcome: SampleOutcome? = null

    init {
        require(target >= Config.MIN_CALIBRATION_SAMPLES) { "Target is too small" }
        require(maxAttempts >= target) { "Attempts must be at least the target" }
    }

    /** Examines [frame] if it is due. After the end it keeps returning the same outcome. */
    fun offer(frame: CameraFrame): SampleOutcome {
        finalOutcome?.let { return it }
        val now = clock.elapsedRealtimeMillis()
        if (isTooSoon(now)) return SampleOutcome.Skipped
        lastAttemptMillis = now
        attempts++
        return conclude(examine(describer.describe(frame)))
    }

    /** Forgets every sample and count, ready for a new start. */
    fun discard() {
        samples.clear()
        rejections.clear()
        attempts = 0
        lastAttemptMillis = null
        finalOutcome = null
    }

    private fun isTooSoon(now: Long): Boolean {
        val last = lastAttemptMillis ?: return false
        return now - last < intervalMillis
    }

    private fun examine(result: DescribeResult): SampleOutcome = when (result) {
        is DescribeResult.Rejected -> reject(result.reason)
        is DescribeResult.Described ->
            if (result.faceCount > 1) reject(RejectReason.MultipleFaces) else accept(result)
    }

    private fun accept(result: DescribeResult.Described): SampleOutcome {
        samples.add(result.vectors.first())
        return SampleOutcome.Accepted(samples.size)
    }

    private fun reject(reason: RejectReason): SampleOutcome {
        rejections[reason] = (rejections[reason] ?: 0) + 1
        return SampleOutcome.Rejected(reason)
    }

    private fun conclude(outcome: SampleOutcome): SampleOutcome {
        finalOutcome = when {
            samples.size >= target -> SampleOutcome.Finished(samples)
            attempts >= maxAttempts -> SampleOutcome.GaveUp(commonReason())
            else -> null
        }
        return finalOutcome ?: outcome
    }

    private fun commonReason(): RejectReason? = rejections.entries.maxByOrNull { it.value }?.key
}
