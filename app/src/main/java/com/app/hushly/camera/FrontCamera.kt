package com.app.hushly.camera

import com.app.hushly.config.Config

/**
 * What the app needs to know about the phone's front camera.
 *
 * @param id the camera's id
 * @param outputSize the frame size chosen for this camera
 * @param sensorOrientationDegrees how the sensor is mounted, 0, 90, 180 or 270
 * @param sensorArea size of the sensor area that face coordinates refer to
 * @param faceDetectMode the face detection mode to ask for, as Android's constant
 * @param slowestFpsRange the slowest frame rate range offered, or null if none is listed
 */
internal data class FrontCamera(
    val id: String,
    val outputSize: ImageSize,
    val sensorOrientationDegrees: Int,
    val sensorArea: ImageSize,
    val faceDetectMode: Int,
    val slowestFpsRange: IntRange?,
) {
    /**
     * True if the phone's face boxes can be trusted for the frames this camera delivers: face
     * detection is on, and the image has the same shape as the sensor area, so the boxes map
     * onto it by scaling alone. A camera that crops the image would break that.
     */
    val hasUsableHardwareDetection: Boolean
        get() = FaceDetectMode.isEnabled(faceDetectMode) &&
                AspectRatio.isSimilar(outputSize, sensorArea, Config.MAX_ASPECT_RATIO_DIFFERENCE)
}