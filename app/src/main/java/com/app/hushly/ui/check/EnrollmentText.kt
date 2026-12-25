package com.app.hushly.ui.check

import com.app.hushly.enrollment.EnrollmentState

/** TEMPORARY. Says in words where an enrollment stands. */
internal object EnrollmentText {

    fun of(state: EnrollmentState): String = when (state) {
        is EnrollmentState.Collecting -> collecting(state)
        is EnrollmentState.Saved ->
            "Saved. Limit: ${state.calibration.threshold.maxDistance}"
        is EnrollmentState.GaveUp -> "Gave up. Most common problem: ${state.commonReason}"
        EnrollmentState.SaveFailed -> "Could not save"
        EnrollmentState.Cancelled -> "Cancelled"
    }

    private fun collecting(state: EnrollmentState.Collecting): String {
        val problem = state.lastRejection?.let { " Last problem: $it" }.orEmpty()
        return "Sample ${state.accepted} of ${state.target}. Pose: ${state.hint}.$problem"
    }
}
