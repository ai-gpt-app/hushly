package com.app.hushly.monitoring

import com.app.hushly.camera.CameraFrame
import com.app.hushly.config.Config
import com.app.hushly.matching.ChildTemplates
import com.app.hushly.matching.FaceMatcher
import com.app.hushly.matching.MatchResult
import com.app.hushly.matching.NearestDistanceFinder
import com.app.hushly.matching.ThresholdCalibrator
import com.app.hushly.model.FeatureVector
import com.app.hushly.recognition.DescribeResult
import com.app.hushly.recognition.FrameDescriber
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.templates.TemplateRepository

/**
 * Says Child if any well lit face in the frame matches the enrolled child. The saved samples
 * are read for each frame, so deleting or replacing them takes effect at once.
 */
internal class ChildFrameJudge(
    private val describer: FrameDescriber,
    private val repository: TemplateRepository,
    private val finder: NearestDistanceFinder,
    private val calibrator: ThresholdCalibrator,
) : FrameJudge {

    override fun judge(frame: CameraFrame): MatchResult {
        val described = describer.describe(frame) as? DescribeResult.Described
            ?: return MatchResult.Unknown
        val templates = enrolled() ?: return MatchResult.Unknown
        return matchAny(described.vectors, templates)
    }

    private fun matchAny(vectors: List<FeatureVector>, templates: ChildTemplates): MatchResult {
        val matcher = FaceMatcher(finder, calibrator.calibrate(templates).threshold)
        val isChild = vectors.any { matcher.match(it, templates) == MatchResult.Child }
        return if (isChild) MatchResult.Child else MatchResult.Unknown
    }

    private fun enrolled(): ChildTemplates? {
        val loaded = repository.load() as? StorageResult.Success ?: return null
        return loaded.value.takeIf { it.samples.size >= Config.MIN_CALIBRATION_SAMPLES }
    }
}
