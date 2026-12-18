package com.app.hushly.detection

import com.app.hushly.camera.CameraFrame
import com.app.hushly.camera.HardwareFace
import com.app.hushly.camera.ImageSize
import com.app.hushly.model.GrayImage
import com.app.hushly.model.Point
import com.app.hushly.preprocessing.buildImage

/**
 * Builds a frame with a patterned image. The default sensor is twice the image size, so
 * sensor coordinates are exactly twice the image coordinates.
 */
internal fun cameraFrame(
    width: Int = 320,
    height: Int = 240,
    rotation: Int = 0,
    sensor: ImageSize = ImageSize(640, 480),
    hasHardware: Boolean = true,
    faces: List<HardwareFace> = emptyList(),
): CameraFrame = CameraFrame(
    buildImage(width, height) { x, y -> (x + y * 7) % 256 },
    rotation,
    sensor,
    hasHardware,
    faces,
)

/** Builds a face as the phone reports it. Eyes are missing unless given. */
internal fun hardwareFace(
    left: Int,
    top: Int,
    right: Int,
    bottom: Int,
    score: Int = 90,
    leftEye: Point? = null,
    rightEye: Point? = null,
): HardwareFace = HardwareFace(left, top, right, bottom, leftEye, rightEye, score)

/** Returns [result] as Detected, and fails the test if it is anything else. */
internal fun assertDetected(result: DetectionResult): DetectionResult.Detected =
    result as? DetectionResult.Detected
        ?: throw AssertionError("Expected Detected but was $result")

/** Test finder that returns [faces] and remembers every image it was asked to search. */
internal class FakePlatformFaceFinder(var faces: List<FoundFace> = emptyList()) : PlatformFaceFinder {

    val received: MutableList<GrayImage> = mutableListOf()

    override fun find(image: GrayImage): List<FoundFace> {
        received.add(image)
        return faces
    }
}