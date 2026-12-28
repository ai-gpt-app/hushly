package com.app.hushly.ui

import com.app.hushly.enrollment.PoseHint
import com.app.hushly.recognition.RejectReason

/** The words of the scan game. */
internal object ScanText {

    fun pose(hint: PoseHint): String = when (hint) {
        PoseHint.Straight -> "Look straight at the star"
        PoseHint.TurnLeft, PoseHint.TurnRight -> "Turn your nose a little towards the star"
        PoseHint.LookUp -> "Lift your chin towards the star"
        PoseHint.LookDown -> "Lower your chin towards the star"
    }

    fun advice(reason: RejectReason): String = when (reason) {
        RejectReason.NoFace -> "No face seen. Hold the phone facing you."
        RejectReason.MultipleFaces -> "Only the child should be in view."
        RejectReason.FaceUnusable -> "Move closer and keep your whole face in view."
        RejectReason.TooDark -> "Too dark. Find more light."
        RejectReason.TooBright -> "Too bright. Move away from the light."
        RejectReason.LowContrast -> "Picture too flat. Change the lighting."
        RejectReason.Blurry -> "Blurred. Hold still and try again."
    }
}
