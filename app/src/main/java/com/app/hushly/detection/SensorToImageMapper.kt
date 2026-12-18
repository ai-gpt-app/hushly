package com.app.hushly.detection

import com.app.hushly.camera.HardwareFace
import com.app.hushly.camera.ImageSize
import com.app.hushly.model.Point

/**
 * Moves a face from the phone's sensor coordinates onto the camera image by plain scaling.
 * That is only right when the image shows the whole sensor area, which
 * [com.app.hushly.camera.CameraFrame.hasUsableHardwareDetection] tells.
 */
internal object SensorToImageMapper {

    /** Returns [face], measured on a sensor of [sensor] size, as pixels of an [image]-sized image. */
    fun map(face: HardwareFace, sensor: ImageSize, image: ImageSize): MappedFace {
        val scaleX = image.width.toFloat() / sensor.width
        val scaleY = image.height.toFloat() / sensor.height
        return MappedFace(
            Box(face.left * scaleX, face.top * scaleY, face.right * scaleX, face.bottom * scaleY),
            face.leftEye?.let { Point(it.x * scaleX, it.y * scaleY) },
            face.rightEye?.let { Point(it.x * scaleX, it.y * scaleY) },
        )
    }
}