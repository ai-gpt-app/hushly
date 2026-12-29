package com.app.hushly.inference

import com.app.hushly.model.RgbImage
import java.util.concurrent.Executors

/** TEMPORARY. Runs both models on one picture and reports what they did. */
internal class FaceCheck(detectorModel: ByteArray, encoderModel: ByteArray) : AutoCloseable {

    /** The aligned [face], or null if none was found, and the timings in words. */
    class Result(val face: RgbImage?, val text: String)

    private val pool = Executors.newFixedThreadPool(Runtime.getRuntime().availableProcessors())
    private val detector = YuNetDetector(Network(OnnxModel.parse(detectorModel), pool))
    private val encoder = SFaceEncoder(Network(OnnxModel.parse(encoderModel), pool))

    fun check(image: RgbImage): Result {
        val started = System.nanoTime()
        val found = detector.detect(image)
        val detect = since(started)
        val first = found.firstOrNull()
            ?: return Result(null, "No face found. Finding took $detect ms.")
        val aligned = FaceAligner.align(image, first.points)
        val encodingStarted = System.nanoTime()
        encoder.encode(aligned)
        val encode = since(encodingStarted)
        val text = "Faces: ${found.size}. Finding $detect ms, describing $encode ms."
        return Result(aligned, text)
    }

    override fun close() {
        pool.shutdown()
    }

    private fun since(start: Long): Long = (System.nanoTime() - start) / NANOS_PER_MILLI

    private companion object {
        const val NANOS_PER_MILLI = 1_000_000L
    }
}
