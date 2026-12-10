package com.app.hushly.camera

import android.graphics.ImageFormat
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import com.app.hushly.config.Config
import com.app.hushly.logger.Logger
import com.app.hushly.model.isQuarterTurn

/** Finds the front camera and works out how the app should use it. */
internal class FrontCameraLocator(
    private val manager: CameraManager,
    private val logger: Logger,
) {
    /** Returns the front camera, or why there is none. Never throws for camera problems. */
    fun locate(): CameraLookup = try {
        findFrontCamera()
    } catch (error: CameraAccessException) {
        logger.error(TAG, error)
        CameraLookup.Unavailable(CameraErrorMapper.fromAccessReason(error.reason))
    } catch (error: IllegalArgumentException) {
        logger.error(TAG, error)
        CameraLookup.Unavailable(CameraError.Failed)
    }

    private fun findFrontCamera(): CameraLookup {
        val id = manager.cameraIdList.firstOrNull { isFront(manager.getCameraCharacteristics(it)) }
            ?: return CameraLookup.Unavailable(CameraError.NoFrontCamera)
        return describe(id, manager.getCameraCharacteristics(id))
    }

    private fun isFront(characteristics: CameraCharacteristics): Boolean =
        characteristics.get(CameraCharacteristics.LENS_FACING) ==
                CameraCharacteristics.LENS_FACING_FRONT

    private fun describe(id: String, characteristics: CameraCharacteristics): CameraLookup {
        val output = chooseOutputSize(characteristics)
            ?: return CameraLookup.Unavailable(CameraError.Unsupported)
        val orientation = characteristics.get(CameraCharacteristics.SENSOR_ORIENTATION)
        val area = characteristics.get(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE)
        if (orientation == null || !orientation.isQuarterTurn() || area == null || area.isEmpty) {
            return CameraLookup.Unavailable(CameraError.Failed)
        }
        val sensor = ImageSize(area.width(), area.height())
        return CameraLookup.Found(build(id, output, orientation, sensor, characteristics))
    }

    private fun build(
        id: String,
        output: ImageSize,
        orientation: Int,
        sensor: ImageSize,
        characteristics: CameraCharacteristics,
    ): FrontCamera {
        val modes = characteristics.get(CameraCharacteristics.STATISTICS_INFO_AVAILABLE_FACE_DETECT_MODES)
        return FrontCamera(
            id, output, orientation, sensor,
            FaceDetectMode.best(modes ?: IntArray(0)),
            FpsRangeChooser.choose(fpsRangesOf(characteristics)),
        )
    }

    private fun chooseOutputSize(characteristics: CameraCharacteristics): ImageSize? {
        val map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP)
        val sizes = map?.getOutputSizes(ImageFormat.YUV_420_888).orEmpty()
            .map { ImageSize(it.width, it.height) }
        return ResolutionChooser.choose(sizes, ImageSize(Config.FRAME_WIDTH, Config.FRAME_HEIGHT))
    }

    private fun fpsRangesOf(characteristics: CameraCharacteristics): List<IntRange> =
        characteristics.get(CameraCharacteristics.CONTROL_AE_AVAILABLE_TARGET_FPS_RANGES)
            .orEmpty()
            .map { it.lower..it.upper }

    private companion object {
        const val TAG = "FrontCameraLocator"
    }
}