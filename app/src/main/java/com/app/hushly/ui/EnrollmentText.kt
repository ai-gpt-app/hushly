package com.app.hushly.ui

import com.app.hushly.enrollment.EnrollmentState
import com.app.hushly.enrollment.PoseHint
import com.app.hushly.recognition.RejectReason

/** Says in words where an enrollment stands. */
internal object EnrollmentText {

    fun of(state: EnrollmentState): String = when (state) {
        is EnrollmentState.Collecting -> collecting(state)
        is EnrollmentState.Saved -> "Child enrolled"
        is EnrollmentState.GaveUp ->
            "Enrollment failed. ${state.commonReason?.let { advice(it) }.orEmpty()}"
        EnrollmentState.SaveFailed -> "Enrollment failed: could not save"
        EnrollmentState.Cancelled -> "Enrollment cancelled. Nothing new was saved."
    }

    private fun collecting(state: EnrollmentState.Collecting): String {
        val problem = state.lastRejection?.let { "\n${advice(it)}" }.orEmpty()
        return "Enrolling child: ${state.accepted} of ${state.target}\n" +
            pose(state.hint) + problem
    }

    private fun pose(hint: PoseHint): String = when (hint) {
        PoseHint.Straight -> "Look straight at the phone"
        PoseHint.TurnLeft -> "Turn your head a little left"
        PoseHint.TurnRight -> "Turn your head a little right"
        PoseHint.LookUp -> "Look up a little"
        PoseHint.LookDown -> "Look down a little"
    }

    private fun advice(reason: RejectReason): String = when (reason) {
        RejectReason.NoFace -> "No face seen. Hold the phone facing you."
        RejectReason.MultipleFaces -> "Only the child should be in view."
        RejectReason.FaceUnusable -> "Move closer and keep your whole face in view."
        RejectReason.TooDark -> "Too dark. Find more light."
        RejectReason.TooBright -> "Too bright. Move away from the light."
        RejectReason.Blurry -> "Blurred. Hold the phone and the head still."
        RejectReason.LowContrast -> "Picture too flat. Change the lighting."
    }
}
