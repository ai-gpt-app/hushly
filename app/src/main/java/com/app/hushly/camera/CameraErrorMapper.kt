package com.app.hushly.camera

import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraDevice

/** Turns Android's camera error codes into [CameraError]. Unknown codes become Failed. */
internal object CameraErrorMapper {

    /** Maps the error code of a camera device callback. */
    fun fromDeviceError(code: Int): CameraError = when (code) {
        CameraDevice.StateCallback.ERROR_CAMERA_IN_USE,
        CameraDevice.StateCallback.ERROR_MAX_CAMERAS_IN_USE,
            -> CameraError.InUse
        else -> CameraError.Failed
    }

    /** Maps the reason of a [CameraAccessException]. */
    fun fromAccessReason(reason: Int): CameraError = when (reason) {
        CameraAccessException.CAMERA_IN_USE,
        CameraAccessException.MAX_CAMERAS_IN_USE,
            -> CameraError.InUse
        CameraAccessException.CAMERA_DISCONNECTED -> CameraError.Disconnected
        else -> CameraError.Failed
    }
}