package com.app.hushly.camera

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
)