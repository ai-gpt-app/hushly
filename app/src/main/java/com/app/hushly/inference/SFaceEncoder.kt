package com.app.hushly.inference

import com.app.hushly.model.RgbImage
import kotlin.math.sqrt

/** Describes an aligned face with the 128 numbers of the SFace model. */
internal class SFaceEncoder(private val network: Network) {

    /** Returns the description scaled to length 1, so that two can be compared by a sum. */
    fun encode(face: RgbImage): FloatArray {
        require(face.width == FaceAligner.SIDE && face.height == FaceAligner.SIDE) {
            "The face must be aligned first"
        }
        val size = face.pixels.size
        // SFace takes red, green and blue planes with values from 0 to 255.
        val data = FloatArray(3 * size) {
            val shift = (2 - it / size) * 8
            ((face.pixels[it % size] shr shift) and 0xFF).toFloat()
        }
        val shape = intArrayOf(1, 3, FaceAligner.SIDE, FaceAligner.SIDE)
        val output = network.run(Tensor(shape, data)).data
        val length = sqrt(output.sumOf { (it * it).toDouble() }).toFloat()
        return FloatArray(output.size) { output[it] / length }
    }
}
