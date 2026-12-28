package com.app.hushly.matching

import com.app.hushly.config.Config
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ThresholdCalibratorTest {

    private val finder = NearestDistanceFinder(AbsoluteDifferenceMetric)
    private val calibrator = ThresholdCalibrator(finder, headroomRatio = 2f)

    private fun templates(vararg values: Float) = ChildTemplates(values.map { vectorOf(it) })

    @Test
    fun `the report and the limit match the hand-computed values`() {
        val calibration = calibrator.calibrate(templates(1f, 1.5f, 3f))
        assertEquals(1.5f, calibration.report.maxGenuineDistance, 0f)
        assertEquals(0.8333333f, calibration.report.meanGenuineDistance, 1e-6f)
        assertEquals(1f, calibration.threshold.maxDistance, 0f)
    }

    @Test
    fun `one unusual sample does not widen the limit`() {
        val calibration = calibrator.calibrate(templates(1f, 1.5f, 2f, 50f))
        assertEquals(1f, calibration.threshold.maxDistance, 0f)
    }

    @Test
    fun `two samples are enough`() {
        val calibration = calibrator.calibrate(templates(1f, 1.5f))
        assertEquals(0.5f, calibration.report.maxGenuineDistance, 0f)
        assertEquals(1f, calibration.threshold.maxDistance, 0f)
    }

    @Test
    fun `identical samples give a limit of zero`() {
        val calibration = calibrator.calibrate(templates(2f, 2f))
        assertEquals(0f, calibration.threshold.maxDistance, 0f)
    }

    @Test
    fun `a single sample is rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            calibrator.calibrate(templates(1f))
        }
    }

    @Test
    fun `the default headroom comes from Config`() {
        val calibration = ThresholdCalibrator(finder).calibrate(templates(1f, 1.5f))
        assertEquals(0.5f * Config.THRESHOLD_HEADROOM_RATIO, calibration.threshold.maxDistance, 1e-6f)
    }

    @Test
    fun `a headroom below one is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { ThresholdCalibrator(finder, 0.9f) }
    }

    @Test
    fun `the limit works with the matcher`() {
        val enrolled = templates(1f, 1.5f, 3f)
        val matcher = FaceMatcher(finder, calibrator.calibrate(enrolled).threshold)
        assertEquals(MatchResult.Child, matcher.match(vectorOf(4f), enrolled))
        assertEquals(MatchResult.Unknown, matcher.match(vectorOf(4.5f), enrolled))
    }
}