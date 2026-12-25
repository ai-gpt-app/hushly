package com.app.hushly.enrollment

import com.app.hushly.camera.CameraFrame
import com.app.hushly.matching.ChildTemplates
import com.app.hushly.matching.ThresholdCalibrator
import com.app.hushly.model.FeatureVector
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.templates.TemplateRepository

/**
 * Runs one enrollment of the child. Nothing is saved until enough samples are held. Frames
 * arrive on the camera thread and cancelling comes from the main thread, so both are locked.
 */
internal class EnrollmentSession(
    private val collector: SampleCollector,
    private val calibrator: ThresholdCalibrator,
    private val repository: TemplateRepository,
    private val listener: EnrollmentListener,
) {

    /** The current state. */
    @get:Synchronized
    var state: EnrollmentState = collecting(0)
        private set

    /** Offers a camera frame. Ignored once the enrollment has ended. */
    @Synchronized
    fun onFrame(frame: CameraFrame) {
        val current = state as? EnrollmentState.Collecting ?: return
        moveTo(next(current, collector.offer(frame)))
    }

    /** Stops the enrollment and drops the samples. Ignored once it has ended. */
    @Synchronized
    fun cancel() {
        if (state !is EnrollmentState.Collecting) return
        collector.discard()
        moveTo(EnrollmentState.Cancelled)
    }

    private fun next(
        current: EnrollmentState.Collecting,
        outcome: SampleOutcome,
    ): EnrollmentState = when (outcome) {
        SampleOutcome.Skipped -> current
        is SampleOutcome.Accepted -> collecting(outcome.count)
        is SampleOutcome.Rejected -> current.copy(lastRejection = outcome.reason)
        is SampleOutcome.Finished -> finish(outcome.samples)
        is SampleOutcome.GaveUp -> giveUp(outcome)
    }

    private fun collecting(accepted: Int) = EnrollmentState.Collecting(
        accepted,
        collector.target,
        PoseGuide.hintFor(accepted),
        null,
    )

    private fun finish(samples: List<FeatureVector>): EnrollmentState {
        val templates = ChildTemplates(samples)
        val calibration = calibrator.calibrate(templates)
        val saved = repository.save(templates)
        collector.discard()
        return when (saved) {
            is StorageResult.Success -> EnrollmentState.Saved(calibration)
            StorageResult.NotFound, StorageResult.Failure -> EnrollmentState.SaveFailed
        }
    }

    private fun giveUp(outcome: SampleOutcome.GaveUp): EnrollmentState {
        collector.discard()
        return EnrollmentState.GaveUp(outcome.commonReason)
    }

    private fun moveTo(next: EnrollmentState) {
        if (next == state) return
        state = next
        listener.onStateChanged(next)
    }
}
