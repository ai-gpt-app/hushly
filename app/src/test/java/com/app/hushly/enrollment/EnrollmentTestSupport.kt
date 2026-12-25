package com.app.hushly.enrollment

import com.app.hushly.camera.CameraFrame
import com.app.hushly.model.FeatureVector
import com.app.hushly.recognition.DescribeResult
import com.app.hushly.recognition.FrameDescriber
import com.app.hushly.recognition.RejectReason

/** Test describer that returns [result] and counts its calls. */
internal class FakeFrameDescriber(var result: DescribeResult = oneFace()) : FrameDescriber {

    var calls = 0

    override fun describe(frame: CameraFrame): DescribeResult {
        calls++
        return result
    }
}

/** A described frame with [faceCount] usable faces and one vector of the storable size. */
internal fun oneFace(faceCount: Int = 1): DescribeResult =
    DescribeResult.Described(listOf(FeatureVector(FloatArray(3776) { 0.5f })), faceCount)

internal fun rejected(reason: RejectReason): DescribeResult = DescribeResult.Rejected(reason)
