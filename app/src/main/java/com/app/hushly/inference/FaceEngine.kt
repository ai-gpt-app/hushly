package com.app.hushly.inference

import com.app.hushly.model.RgbImage
import java.util.concurrent.Executors

/** Both models, loaded once and shared. It may be used from any thread. */
internal class FaceEngine(detectorModel: ByteArray, encoderModel: ByteArray) {

    private val pool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors())
    private val detector = YuNetDetector(Network(OnnxModel.parse(detectorModel), pool))
    private val encoder = SFaceEncoder(Network(OnnxModel.parse(encoderModel), pool))

    /**
     * Returns the faces of [image], largest first. A large image is searched at half size,
     * which is much faster, and the result is given in the pixels of [image].
     */
    fun detect(image: RgbImage): List<DetectedFace> {
        val scale = if (maxOf(image.width, image.height) > MAX_SEARCH_SIDE) 2 else 1
        val searched = if (scale == 2) image.halved() else image
        return detector.detect(searched)
            .map { it.scaled(scale.toFloat()) }
            .sortedByDescending { it.width * it.height }
    }

    /** Cuts out [face] in the framing that SFace expects. */
    fun align(image: RgbImage, face: DetectedFace): RgbImage =
        FaceAligner.align(image, face.points)

    /** Describes an aligned face. */
    fun encode(aligned: RgbImage): FloatArray = encoder.encode(aligned)

    private companion object {
        const val MAX_SEARCH_SIDE = 320
    }
}
