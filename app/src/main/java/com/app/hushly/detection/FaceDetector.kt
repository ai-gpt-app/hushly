package com.app.hushly.detection

import com.app.hushly.camera.CameraFrame

/** Finds the face in a camera frame. Other detectors can implement this later. */
internal fun interface FaceDetector {

    /** Returns what was found in [frame]. It never throws for odd input, it returns Unusable. */
    fun detect(frame: CameraFrame): DetectionResult
}