package com.app.hushly.camera

import android.hardware.camera2.CameraMetadata

/** Chooses how much face detection the camera hardware should do. */
internal object FaceDetectMode {

    /** Returns the most detailed mode in [available] (full, then simple), or off if none. */
    fun best(available: IntArray): Int = when {
        CameraMetadata.STATISTICS_FACE_DETECT_MODE_FULL in available ->
            CameraMetadata.STATISTICS_FACE_DETECT_MODE_FULL
        CameraMetadata.STATISTICS_FACE_DETECT_MODE_SIMPLE in available ->
            CameraMetadata.STATISTICS_FACE_DETECT_MODE_SIMPLE
        else -> CameraMetadata.STATISTICS_FACE_DETECT_MODE_OFF
    }

    /** Returns true if [mode] asks the camera to detect faces. */
    fun isEnabled(mode: Int): Boolean = mode != CameraMetadata.STATISTICS_FACE_DETECT_MODE_OFF
}