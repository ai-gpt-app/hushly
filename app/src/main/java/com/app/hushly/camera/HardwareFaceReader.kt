package com.app.hushly.camera

import android.hardware.camera2.params.Face
import com.app.hushly.model.Point
import android.graphics.Point as AndroidPoint

/** Converts the faces reported by the phone into [HardwareFace]. */
internal object HardwareFaceReader {

    /** Returns the faces of [faces] that have a usable box. Faces with an empty box are skipped. */
    fun read(faces: Array<Face>): List<HardwareFace> = faces.mapNotNull { toHardwareFace(it) }

    private fun toHardwareFace(face: Face): HardwareFace? {
        val bounds = face.bounds
        if (bounds.right <= bounds.left || bounds.bottom <= bounds.top) return null
        return HardwareFace(
            bounds.left,
            bounds.top,
            bounds.right,
            bounds.bottom,
            face.leftEyePosition?.toPoint(),
            face.rightEyePosition?.toPoint(),
            face.score,
        )
    }

    private fun AndroidPoint.toPoint() = Point(x.toFloat(), y.toFloat())
}