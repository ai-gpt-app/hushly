package com.app.hushly.monitoring

import com.app.hushly.camera.CameraFrame
import com.app.hushly.config.Config
import com.app.hushly.matching.NearestDistanceFinder
import com.app.hushly.model.FeatureVector
import com.app.hushly.model.RgbImage
import com.app.hushly.recognition.DescribeResult
import com.app.hushly.recognition.FrameDescriber
import com.app.hushly.storage.children.ChildRepository
import com.app.hushly.storage.result.StorageResult

/** What recognition sees in one frame: the person, and the verdict in words. */
internal class Probe(val face: RgbImage?, val text: String, val isChild: Boolean)

/** Shows the parent how the largest face of a frame compares with each child. */
internal class RecognitionProbe(
    private val describer: FrameDescriber,
    private val children: ChildRepository,
    private val finder: NearestDistanceFinder,
) {

    fun probe(frame: CameraFrame): Probe = when (val result = describer.describe(frame)) {
        is DescribeResult.Rejected -> Probe(null, "Not compared: ${result.reason}", false)
        is DescribeResult.Described -> compare(result.vectors.first(), result.portrait)
    }

    private fun compare(vector: FeatureVector, portrait: RgbImage?): Probe {
        val enrolled = (children.load() as? StorageResult.Success)?.value.orEmpty()
        var isAnyMatch = false
        val lines = enrolled.map { child ->
            val similarity = 1f - finder.nearest(vector, child.templates.samples)
            val isMatch = similarity >= Config.SFACE_MIN_SIMILARITY
            isAnyMatch = isAnyMatch || isMatch
            val verdict = if (isMatch) "MATCH" else "no match"
            "%s: similarity %.2f, needs %.2f, %s"
                .format(child.name, similarity, Config.SFACE_MIN_SIMILARITY, verdict)
        }
        return Probe(portrait, lines.joinToString("\n"), isAnyMatch)
    }
}
