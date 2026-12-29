package com.app.hushly.camera

import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.hardware.camera2.CaptureResult
import android.hardware.camera2.TotalCaptureResult
import android.graphics.ImageFormat
import android.media.Image
import android.media.ImageReader
import android.os.Handler
import android.os.HandlerThread
import android.util.Range
import android.view.Surface
import com.app.hushly.clock.Clock
import com.app.hushly.config.Config
import com.app.hushly.logger.Logger

/**
 * One use of the front camera, from opening it to closing it. It is created and begun only
 * by [Camera2FrameSource] and is never reused. All callbacks run on its own camera thread, and
 * after an error everything is released before the listener hears about it.
 */
internal class CameraRun(
    private val manager: CameraManager,
    private val locator: FrontCameraLocator,
    private val rotation: DisplayRotationProvider,
    clock: Clock,
    frameIntervalMillis: Long,
    private val logger: Logger,
    private val listener: CameraListener,
    private val onEnded: (CameraRun) -> Unit,
) {
    private val thread = HandlerThread(Config.CAMERA_THREAD_NAME).apply { start() }
    private val handler = Handler(thread.looper)
    private val resources = CameraResources(thread)
    private val throttle = FrameThrottle(clock, frameIntervalMillis)
    private val recentFaces = RecentFaceResults()

    // Used on the camera thread only.
    private var camera: FrontCamera? = null
    private var surface: Surface? = null

    private val deviceCallback = object : CameraDevice.StateCallback() {
        override fun onOpened(device: CameraDevice) = onDeviceOpened(device)

        override fun onDisconnected(device: CameraDevice) {
            device.close()
            fail(CameraError.Disconnected)
        }

        override fun onError(device: CameraDevice, error: Int) {
            device.close()
            fail(CameraErrorMapper.fromDeviceError(error))
        }
    }

    private val sessionCallback = object : CameraCaptureSession.StateCallback() {
        override fun onConfigured(session: CameraCaptureSession) = onSessionConfigured(session)

        override fun onConfigureFailed(session: CameraCaptureSession) = fail(CameraError.Failed)
    }

    private val captureCallback = object : CameraCaptureSession.CaptureCallback() {
        override fun onCaptureCompleted(
            session: CameraCaptureSession,
            request: CaptureRequest,
            result: TotalCaptureResult,
        ) = onCaptureResult(result)
    }

    /** Starts opening the camera on the camera thread. */
    fun begin() {
        handler.post { open() }
    }

    /** Releases everything. Returns true only for the call that did it. */
    fun release(): Boolean = resources.release()

    private fun open() {
        if (!resources.isActive) return
        when (val lookup = locator.locate()) {
            is CameraLookup.Unavailable -> fail(lookup.error)
            is CameraLookup.Found -> openCamera(lookup.camera)
        }
    }

    private fun openCamera(found: FrontCamera) {
        camera = found
        try {
            val reader = createReader(found)
            if (!resources.addReader(reader)) return
            surface = reader.surface
            manager.openCamera(found.id, deviceCallback, handler)
        } catch (error: SecurityException) {
            fail(CameraError.PermissionDenied, error)
        } catch (error: CameraAccessException) {
            fail(CameraErrorMapper.fromAccessReason(error.reason), error)
        } catch (error: IllegalArgumentException) {
            fail(CameraError.Failed, error)
        }
    }

    private fun createReader(found: FrontCamera): ImageReader {
        val size = found.outputSize
        val reader = ImageReader.newInstance(
            size.width,
            size.height,
            ImageFormat.YUV_420_888,
            Config.CAMERA_MAX_IMAGES,
        )
        reader.setOnImageAvailableListener({ onImageAvailable(it) }, handler)
        return reader
    }

    private fun onDeviceOpened(device: CameraDevice) {
        if (!resources.addDevice(device)) return
        val target = surface ?: return fail(CameraError.Failed)
        try {
            CaptureSessionCreator.create(device, target, sessionCallback, handler)
        } catch (error: CameraAccessException) {
            fail(CameraErrorMapper.fromAccessReason(error.reason), error)
        } catch (error: IllegalStateException) {
            fail(CameraError.Failed, error)
        }
    }

    private fun onSessionConfigured(session: CameraCaptureSession) {
        if (!resources.addSession(session)) return
        try {
            startRepeating(session)
        } catch (error: CameraAccessException) {
            fail(CameraErrorMapper.fromAccessReason(error.reason), error)
        } catch (error: IllegalStateException) {
            fail(CameraError.Failed, error)
        }
    }

    private fun startRepeating(session: CameraCaptureSession) {
        val target = surface ?: return fail(CameraError.Failed)
        val builder = session.device.createCaptureRequest(CameraDevice.TEMPLATE_PREVIEW)
        builder.addTarget(target)
        configure(builder)
        session.setRepeatingRequest(builder.build(), captureCallback, handler)
    }

    private fun configure(builder: CaptureRequest.Builder) {
        val found = camera ?: return
        if (FaceDetectMode.isEnabled(found.faceDetectMode)) {
            builder.set(CaptureRequest.STATISTICS_FACE_DETECT_MODE, found.faceDetectMode)
        }
        found.slowestFpsRange?.let {
            builder.set(CaptureRequest.CONTROL_AE_TARGET_FPS_RANGE, Range(it.first, it.last))
        }
    }

    private fun onCaptureResult(result: TotalCaptureResult) {
        val timestamp = result.get(CaptureResult.SENSOR_TIMESTAMP) ?: return
        val faces = result.get(CaptureResult.STATISTICS_FACES) ?: return
        recentFaces.add(timestamp, HardwareFaceReader.read(faces))
    }

    private fun onImageAvailable(reader: ImageReader) {
        try {
            reader.acquireLatestImage()?.let { handleImage(it) }
        } catch (error: IllegalStateException) {
            fail(CameraError.Failed, error)
        } catch (error: IllegalArgumentException) {
            fail(CameraError.Failed, error)
        }
    }

    private fun handleImage(image: Image) {
        try {
            if (resources.isActive && throttle.shouldProcess()) deliver(image)
        } finally {
            image.close()
        }
    }

    private fun deliver(image: Image) {
        val found = camera ?: return
        val plane = image.planes[0]
        val gray = YPlaneConverter.convert(
            plane.buffer,
            image.width,
            image.height,
            plane.rowStride,
            plane.pixelStride,
        )
        val upright = UprightRotation.degrees(
            found.sensorOrientationDegrees,
            rotation.degrees(),
            isFrontFacing = true,
        )
        val faces = recentFaces.nearest(image.timestamp)
        listener.onFrame(
            CameraFrame(
                gray,
                upright,
                found.sensorArea,
                found.hasUsableHardwareDetection,
                faces,
                YuvColourConverter.convert(image),
            ),
        )
    }

    private fun fail(error: CameraError, cause: Throwable? = null) {
        cause?.let { logger.error(TAG, it) }
        if (resources.release()) {
            onEnded(this)
            listener.onError(error)
        }
    }

    private companion object {
        const val TAG = "CameraRun"
    }
}