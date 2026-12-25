package com.app.hushly.recognition

import com.app.hushly.camera.CameraFrame

/** Turns a camera frame into descriptions of the faces in it. */
internal fun interface FrameDescriber {

    /** Returns the described faces of [frame], or why there are none. */
    fun describe(frame: CameraFrame): DescribeResult
}
