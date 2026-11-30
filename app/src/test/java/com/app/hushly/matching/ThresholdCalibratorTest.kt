package com.app.hushly.matching

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ThresholdCalibratorTest {

    private val finder = NearestDistanceFinder(AbsoluteDifferenceMetric)
    private val calibrator = ThresholdCalibrator(finder, headroomRatio = 2f, marginRatio = 2f)

    private fun templates(child: List<Float>, parent: List<Float>) =
    EnrolledTemplates(child.map { vectorOf(it) }, parent.map { vectorOf(it) })

    @Test
    fun `well separated samples are accepted with hand-computed thresholds`() {
        val result = calibrator.calibrate(templates(listOf(1f, 1.5f), listOf(5f, 5.5f)))
        val accepted = result as CalibrationResult.Accepted
        assertEquals(1f, accepted.thresholds.childMaxDistance, 0f)
        assertEquals(1f, accepted.thresholds.parentMaxDistance, 0f)
        assertEquals(2f, accepted.thresholds.marginRatio, 0f)
    }

    @Test
    fun `report holds the hand-computed leave-one-out distances`() {
        val result = calibrator.calibrate(templates(listOf(1f, 1.5f), listOf(5f, 5.5f)))
        assertEquals(LeaveOneOutReport(0.5f, 3.5f, 0.5f, 3.5f), result.report)
    }

    @Test
    fun `samples exactly at the separation limit are accepted`() {
        val result = calibrator.calibrate(templates(listOf(1f, 1.5f), listOf(3.5f, 4f)))
        assertTrue(result is CalibrationResult.Accepted)
    }

    @Test
    fun `samples too close together are rejected with a report`() {
        val result = calibrator.calibrate(templates(listOf(1f, 1.5f), listOf(2f, 3f)))
        assertTrue(result is CalibrationResult.Rejected)
        assertEquals(LeaveOneOutReport(0.5f, 0.5f, 1f, 0.5f), result.report)
    }

    @Test
    fun `rejects a person with a single sample`() {
        assertThrows(IllegalArgumentException::class.java) {
            calibrator.calibrate(templates(listOf(1f), listOf(5f, 5.5f)))
        }
    }

    @Test
    fun `default ratios come from Config`() {
        val defaultCalibrator = ThresholdCalibrator(finder)
        val result = defaultCalibrator.calibrate(templates(listOf(1f, 1.5f), listOf(5f, 5.5f)))
        assertTrue(result is CalibrationResult.Accepted)
    }
}