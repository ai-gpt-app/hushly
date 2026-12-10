package com.app.hushly.camera

import android.annotation.TargetApi
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.params.OutputConfiguration
import android.hardware.camera2.params.SessionConfiguration
import android.os.Build
import android.os.Handler
import android.view.Surface
import java.util.concurrent.Executor

/**
 * Creates a capture session with the call that suits the Android version. The older call is
 * deprecated but is the only one on Android 8 and 9, so the warning is silenced on it alone.
 */
internal object CaptureSessionCreator {

    /**
     * Asks [device] for a session that fills [surface]. The result arrives in [callback] on
     * [handler]'s thread.
     *
     * @throws android.hardware.camera2.CameraAccessException if the camera cannot be reached
     * @throws IllegalStateException if [device] is already closed
     */
    fun create(
        device: CameraDevice,
        surface: Surface,
        callback: CameraCaptureSession.StateCallback,
        handler: Handler,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            createWithConfiguration(device, surface, callback, handler)
        } else {
            createLegacy(device, surface, callback, handler)
        }
    }

    @TargetApi(Build.VERSION_CODES.P)
    private fun createWithConfiguration(
        device: CameraDevice,
        surface: Surface,
        callback: CameraCaptureSession.StateCallback,
        handler: Handler,
    ) {
        val executor = Executor { handler.post(it) }
        val outputs = listOf(OutputConfiguration(surface))
        val configuration = SessionConfiguration(
            SessionConfiguration.SESSION_REGULAR,
            outputs,
            executor,
            callback,
        )
        device.createCaptureSession(configuration)
    }

    @Suppress("DEPRECATION")
    private fun createLegacy(
        device: CameraDevice,
        surface: Surface,
        callback: CameraCaptureSession.StateCallback,
        handler: Handler,
    ) {
        device.createCaptureSession(listOf(surface), callback, handler)
    }
}