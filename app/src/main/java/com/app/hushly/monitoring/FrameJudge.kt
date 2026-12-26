package com.app.hushly.monitoring

import com.app.hushly.camera.CameraFrame
import com.app.hushly.matching.MatchResult

/** Decides whether a camera frame shows the child. Called on the camera thread. */
internal fun interface FrameJudge {

    /** Returns Child only when the frame clearly shows the child. Any doubt gives Unknown. */
    fun judge(frame: CameraFrame): MatchResult
}
