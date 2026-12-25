package com.app.hushly.enrollment

import com.app.hushly.matching.Calibration
import com.app.hushly.recognition.RejectReason

/** Where an enrollment stands. Every state except Collecting is final. */
internal sealed interface EnrollmentState {

    /** Samples are being gathered. */
    data class Collecting(
        val accepted: Int,
        val target: Int,
        val hint: PoseHint,
        val lastRejection: RejectReason?,
    ) : EnrollmentState

    /** The samples were saved. */
    data class Saved(val calibration: Calibration) : EnrollmentState

    /** Too many frames could not be used. Nothing was saved. */
    data class GaveUp(val commonReason: RejectReason?) : EnrollmentState

    /** The samples could not be written. */
    data object SaveFailed : EnrollmentState

    /** The parent stopped the enrollment. Nothing was saved. */
    data object Cancelled : EnrollmentState
}
