package com.app.hushly.monitoring

import com.app.hushly.camera.CameraFrame
import com.app.hushly.config.Config
import com.app.hushly.matching.FaceMatcher
import com.app.hushly.matching.MatchResult
import com.app.hushly.matching.NearestDistanceFinder
import com.app.hushly.matching.ThresholdCalibrator
import com.app.hushly.model.FeatureVector
import com.app.hushly.recognition.DescribeResult
import com.app.hushly.recognition.FrameDescriber
import com.app.hushly.storage.children.ChildProfile
import com.app.hushly.storage.children.ChildRepository
import com.app.hushly.storage.result.StorageResult

/** Says Child if any well lit face in the frame matches any enrolled child. */
internal class ChildFrameJudge(
    private val describer: FrameDescriber,
    private val children: ChildRepository,
    private val finder: NearestDistanceFinder,
    private val calibrator: ThresholdCalibrator,
) : FrameJudge {

    override fun judge(frame: CameraFrame): MatchResult {
        val described = describer.describe(frame) as? DescribeResult.Described
            ?: return MatchResult.Unknown
        val enrolled = (children.load() as? StorageResult.Success)?.value.orEmpty()
        val isChild = enrolled.any { matches(it, described.vectors) }
        return if (isChild) MatchResult.Child else MatchResult.Unknown
    }

    private fun matches(child: ChildProfile, vectors: List<FeatureVector>): Boolean {
        if (child.templates.samples.size < Config.MIN_CALIBRATION_SAMPLES) return false
        val matcher = FaceMatcher(finder, calibrator.calibrate(child.templates).threshold)
        return vectors.any { matcher.match(it, child.templates) == MatchResult.Child }
    }
}
