package com.app.hushly.camera

import com.app.hushly.model.GrayImage
import com.app.hushly.model.RgbImage
import com.app.hushly.model.isQuarterTurn

/**
 * One camera frame: the brightness image exactly as the sensor delivered it, a hint of how
 * far to turn it clockwise so that faces stand upright, and any faces the phone found.
 *
 * @param sensorSize size of the sensor area that the coordinates in [hardwareFaces] refer to
 * @param hasUsableHardwareDetection true if the phone's face boxes can be trusted for this
 *     image: detection is on, and the image has the same shape as the sensor area
 * @param hardwareFaces the faces found by the phone. It is copied. Empty if the phone has
 *     no face detection, or found no face for this frame.
 * @throws IllegalArgumentException if [uprightRotationDegrees] is not 0, 90, 180 or 270
 */
internal class CameraFrame(
    val image: GrayImage,
    val uprightRotationDegrees: Int,
    val sensorSize: ImageSize,
    val hasUsableHardwareDetection: Boolean,
    hardwareFaces: List<HardwareFace>,
    val colour: RgbImage? = null,
) {
    val hardwareFaces: List<HardwareFace> = hardwareFaces.toList()

    init {
        require(uprightRotationDegrees.isQuarterTurn()) { "Rotation must be 0, 90, 180 or 270" }
    }
}