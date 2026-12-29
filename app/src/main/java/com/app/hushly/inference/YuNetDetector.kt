package com.app.hushly.inference

import com.app.hushly.model.RgbImage
import kotlin.math.exp
import kotlin.math.sqrt

/** Finds faces and their five points with the YuNet model. */
internal class YuNetDetector(private val network: Network) {

    /** Returns the faces, surest first. The image is cut to multiples of 32 pixels. */
    fun detect(image: RgbImage): List<DetectedFace> {
        val width = image.width / BLOCK * BLOCK
        val height = image.height / BLOCK * BLOCK
        require(width > 0 && height > 0) { "Image is too small" }
        val values = network.runAll("input", input(image, width, height))
        val faces = STRIDES.flatMap { decode(values, it, width / it, height / it) }
        return withoutOverlaps(faces.sortedByDescending { it.score })
    }

    /** YuNet takes blue, green and red planes with values from 0 to 255. */
    private fun input(image: RgbImage, width: Int, height: Int): Tensor {
        val data = FloatArray(3 * width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                val pixel = image.pixels[y * image.width + x]
                for (plane in 0 until 3) {
                    data[(plane * height + y) * width + x] =
                        ((pixel shr (plane * 8)) and 0xFF).toFloat()
                }
            }
        }
        return Tensor(intArrayOf(1, 3, height, width), data)
    }

    private fun decode(
        values: Map<String, Tensor>,
        stride: Int,
        columns: Int,
        rows: Int,
    ): List<DetectedFace> {
        val kind = values.getValue("cls_$stride").data
        val present = values.getValue("obj_$stride").data
        val boxes = values.getValue("bbox_$stride").data
        val points = values.getValue("kps_$stride").data
        return (0 until columns * rows).mapNotNull { cell ->
            val score = sqrt(kind[cell].coerceIn(0f, 1f) * present[cell].coerceIn(0f, 1f))
            if (score < MIN_SCORE) return@mapNotNull null
            val column = cell % columns
            val row = cell / columns
            val width = exp(boxes[cell * 4 + 2]) * stride
            val height = exp(boxes[cell * 4 + 3]) * stride
            val left = (column + boxes[cell * 4]) * stride - width / 2
            val top = (row + boxes[cell * 4 + 1]) * stride - height / 2
            val landmarks = FloatArray(POINT_VALUES) {
                (points[cell * POINT_VALUES + it] + if (it % 2 == 0) column else row) * stride
            }
            DetectedFace(left, top, width, height, landmarks, score)
        }
    }

    private fun withoutOverlaps(faces: List<DetectedFace>): List<DetectedFace> {
        val kept = mutableListOf<DetectedFace>()
        faces.forEach { face ->
            if (kept.none { overlap(it, face) > MAX_OVERLAP }) kept.add(face)
        }
        return kept
    }

    /** Shared area divided by the area covered by both. */
    private fun overlap(a: DetectedFace, b: DetectedFace): Float {
        val width = minOf(a.left + a.width, b.left + b.width) - maxOf(a.left, b.left)
        val height = minOf(a.top + a.height, b.top + b.height) - maxOf(a.top, b.top)
        if (width <= 0f || height <= 0f) return 0f
        val shared = width * height
        return shared / (a.width * a.height + b.width * b.height - shared)
    }

    private companion object {
        const val BLOCK = 32
        const val MIN_SCORE = 0.9f
        const val MAX_OVERLAP = 0.3f
        const val POINT_VALUES = 10
        val STRIDES = listOf(8, 16, 32)
    }
}
