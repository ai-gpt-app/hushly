package com.app.hushly.camera

import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraDevice
import org.junit.Assert.assertEquals
import org.junit.Test

class CameraErrorMapperTest {

    @Test
    fun `a camera in use maps to InUse`() {
        assertEquals(
            CameraError.InUse,
            CameraErrorMapper.fromDeviceError(CameraDevice.StateCallback.ERROR_CAMERA_IN_USE),
        )
        assertEquals(
            CameraError.InUse,
            CameraErrorMapper.fromDeviceError(CameraDevice.StateCallback.ERROR_MAX_CAMERAS_IN_USE),
        )
    }

    @Test
    fun `other device errors map to Failed`() {
        listOf(
            CameraDevice.StateCallback.ERROR_CAMERA_DISABLED,
            CameraDevice.StateCallback.ERROR_CAMERA_DEVICE,
            CameraDevice.StateCallback.ERROR_CAMERA_SERVICE,
            99,
        ).forEach { assertEquals(CameraError.Failed, CameraErrorMapper.fromDeviceError(it)) }
    }

    @Test
    fun `access reasons map to the matching errors`() {
        assertEquals(
            CameraError.InUse,
            CameraErrorMapper.fromAccessReason(CameraAccessException.CAMERA_IN_USE),
        )
        assertEquals(
            CameraError.InUse,
            CameraErrorMapper.fromAccessReason(CameraAccessException.MAX_CAMERAS_IN_USE),
        )
        assertEquals(
            CameraError.Disconnected,
            CameraErrorMapper.fromAccessReason(CameraAccessException.CAMERA_DISCONNECTED),
        )
    }

    @Test
    fun `other access reasons map to Failed`() {
        listOf(CameraAccessException.CAMERA_DISABLED, CameraAccessException.CAMERA_ERROR, 99)
            .forEach { assertEquals(CameraError.Failed, CameraErrorMapper.fromAccessReason(it)) }
    }
}