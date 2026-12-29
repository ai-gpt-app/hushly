package com.app.hushly.recognition

import com.app.hushly.camera.CameraFrame
import com.app.hushly.config.Config
import com.app.hushly.inference.DetectedFace
import com.app.hushly.inference.FaceEngine
import com.app.hushly.model.FeatureVector
import com.app.hushly.model.GrayImage
import com.app.hushly.model.RgbImage
import com.app.hushly.preprocessing.BrightnessMeter

/**
 * Describes the faces of a colour frame with SFace. With [isScan], the largest face must also
 * be big enough and clear of every edge.
 */
internal class SFaceDescriber(
    private val engine: () -> FaceEngine,
    private val quality: FaceQualityGate,
    private val isScan: Boolean = false,
) : FrameDescriber {

    override fun describe(frame: CameraFrame): DescribeResult {
        val image = frame.colour?.rotated(frame.uprightRotationDegrees)
            ?: return DescribeResult.Rejected(RejectReason.NoFace)
        val faces = engine().detect(image)
        if (faces.isEmpty()) return DescribeResult.Rejected(RejectReason.NoFace)
        if (isScan && !isWhole(image, faces.first())) {
            return DescribeResult.Rejected(RejectReason.FaceUnusable)
        }
        return describeFaces(image, faces)
    }

    private fun describeFaces(image: RgbImage, faces: List<DetectedFace>): DescribeResult {
        val aligned = faces.take(Config.MAX_ENCODED_FACES)
            .map { it to engine().align(image, it) }
        val checked = aligned.map { Triple(it.first, it.second, problemOf(it.second)) }
        val passing = checked.filter { it.third == null }
        if (passing.isEmpty()) {
            return DescribeResult.Rejected(checked.firstNotNullOf { it.third })
        }
        val vectors = passing.map { FeatureVector(engine().encode(it.second)) }
        return DescribeResult.Described(vectors, faces.size, portrait(image, passing[0].first))
    }

    private fun problemOf(face: RgbImage): RejectReason? {
        val light = IntArray(face.pixels.size) { lightOf(face.pixels[it]) }
        val gray = GrayImage(face.width, face.height, light)
        return quality.check(BrightnessMeter.measure(gray))
    }

    private fun lightOf(colour: Int): Int =
        ((colour shr 16 and 0xFF) * 3 + (colour shr 8 and 0xFF) * 6 + (colour and 0xFF)) / 10

    private fun isWhole(image: RgbImage, face: DetectedFace): Boolean {
        val marginX = image.width * Config.SCAN_EDGE_MARGIN_RATIO
        val marginY = image.height * Config.SCAN_EDGE_MARGIN_RATIO
        return face.width >= image.width * Config.MIN_SCAN_FACE_WIDTH_RATIO &&
            face.left >= marginX && face.top >= marginY &&
            face.left + face.width <= image.width - marginX &&
            face.top + face.height <= image.height - marginY
    }

    /** The whole head with some shoulder, for the parent to look at. */
    private fun portrait(image: RgbImage, face: DetectedFace): RgbImage = image.crop(
        left = (face.left - face.width * 0.4f).toInt(),
        top = (face.top - face.height * 0.5f).toInt(),
        width = (face.width * 1.8f).toInt(),
        height = (face.height * 2.2f).toInt(),
    )
}
