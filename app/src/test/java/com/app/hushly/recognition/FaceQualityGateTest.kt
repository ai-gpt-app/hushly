package com.app.hushly.recognition

import com.app.hushly.preprocessing.BrightnessStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FaceQualityGateTest {

    private val gate = FaceQualityGate()

    private fun check(mean: Float, spread: Float = 40f) = gate.check(BrightnessStats(mean, spread))

    @Test
    fun `values on the limits pass`() {
        assertNull(check(50f))
        assertNull(check(210f))
        assertNull(check(100f, 25f))
    }

    @Test
    fun `values beyond the limits are refused`() {
        assertEquals(RejectReason.TooDark, check(49.9f))
        assertEquals(RejectReason.TooBright, check(210.1f))
        assertEquals(RejectReason.LowContrast, check(100f, 24.9f))
    }

    @Test
    fun `a scan gate refuses blurred faces`() {
        val scan = FaceQualityGate(minSharpness = 3f)
        assertEquals(RejectReason.Blurry, scan.check(BrightnessStats(100f, 40f, 2.9f)))
        assertNull(scan.check(BrightnessStats(100f, 40f, 3f)))
    }

    @Test
    fun `darkness is reported before low contrast`() {
        assertEquals(RejectReason.TooDark, check(10f, 0f))
    }
}
