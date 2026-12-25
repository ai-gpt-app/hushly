package com.app.hushly.enrollment

import com.app.hushly.clock.FakeClock
import com.app.hushly.detection.cameraFrame
import com.app.hushly.recognition.RejectReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SampleCollectorTest {

    private val describer = FakeFrameDescriber()
    private val clock = FakeClock()
    private val collector = SampleCollector(describer, clock, target = 2, maxAttempts = 3)

    private fun offer(afterMillis: Long = 1_000L): SampleOutcome {
        clock.advanceMillis(afterMillis)
        return collector.offer(cameraFrame())
    }

    @Test
    fun `a frame within the interval is skipped`() {
        offer()
        assertEquals(SampleOutcome.Skipped, offer(999))
        assertEquals(1, describer.calls)
    }

    @Test
    fun `reaching the target finishes and stays finished`() {
        assertEquals(SampleOutcome.Accepted(1), offer())
        val finished = offer()
        assertTrue(finished is SampleOutcome.Finished)
        assertEquals(finished, offer())
    }

    @Test
    fun `two faces are rejected`() {
        describer.result = oneFace(faceCount = 2)
        assertEquals(SampleOutcome.Rejected(RejectReason.MultipleFaces), offer())
    }

    @Test
    fun `giving up reports the most common reason`() {
        describer.result = rejected(RejectReason.NoFace)
        offer()
        describer.result = rejected(RejectReason.TooDark)
        offer()
        assertEquals(SampleOutcome.GaveUp(RejectReason.TooDark), offer())
    }

    @Test
    fun `a tie goes to the reason seen first`() {
        val short = SampleCollector(describer, clock, target = 2, maxAttempts = 2)
        describer.result = rejected(RejectReason.TooBright)
        short.offer(cameraFrame())
        describer.result = rejected(RejectReason.NoFace)
        clock.advanceMillis(1_000)
        assertEquals(SampleOutcome.GaveUp(RejectReason.TooBright), short.offer(cameraFrame()))
    }

    @Test
    fun `discard starts again`() {
        offer()
        collector.discard()
        assertEquals(SampleOutcome.Accepted(1), offer(0))
    }

    @Test
    fun `impossible limits are rejected`() {
        assertThrows(IllegalArgumentException::class.java) {
            SampleCollector(describer, clock, target = 1)
        }
        assertThrows(IllegalArgumentException::class.java) {
            SampleCollector(describer, clock, target = 3, maxAttempts = 2)
        }
    }
}
