package com.app.hushly.enrollment

import com.app.hushly.clock.FakeClock
import com.app.hushly.detection.cameraFrame
import com.app.hushly.logger.NoOpLogger
import com.app.hushly.matching.ChiSquareDistance
import com.app.hushly.matching.NearestDistanceFinder
import com.app.hushly.matching.ThresholdCalibrator
import com.app.hushly.recognition.RejectReason
import com.app.hushly.storage.blob.FakeBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.FakeSecretKeyProvider
import com.app.hushly.storage.crypto.testKey
import com.app.hushly.storage.templates.EncryptedTemplateRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EnrollmentSessionTest {

    private val describer = FakeFrameDescriber()
    private val clock = FakeClock()
    private val blobs = FakeBlobStorage()
    private val states = mutableListOf<EnrollmentState>()
    private val repository = EncryptedTemplateRepository(
        blobs,
        AesGcmBlobCipher(FakeSecretKeyProvider(testKey(1)), NoOpLogger),
        NoOpLogger,
    )
    private val session = EnrollmentSession(
        SampleCollector(describer, clock, target = 2, maxAttempts = 2),
        ThresholdCalibrator(NearestDistanceFinder(ChiSquareDistance)),
        repository,
        EnrollmentListener { states.add(it) },
    )

    private fun frame() {
        clock.advanceMillis(1_000)
        session.onFrame(cameraFrame())
    }

    @Test
    fun `nothing is saved before the end`() {
        frame()
        assertTrue(blobs.files.isEmpty())
    }

    @Test
    fun `finishing saves the samples`() {
        frame()
        frame()
        assertTrue(session.state is EnrollmentState.Saved)
        assertEquals(1, blobs.files.size)
    }

    @Test
    fun `a failed write gives SaveFailed`() {
        blobs.isWriteFailing = true
        frame()
        frame()
        assertEquals(EnrollmentState.SaveFailed, session.state)
    }

    @Test
    fun `too many bad frames give up without saving`() {
        describer.result = rejected(RejectReason.TooDark)
        frame()
        frame()
        assertEquals(EnrollmentState.GaveUp(RejectReason.TooDark), session.state)
        assertTrue(blobs.files.isEmpty())
    }

    @Test
    fun `cancelling ends the enrollment and ignores later frames`() {
        frame()
        session.cancel()
        frame()
        assertEquals(EnrollmentState.Cancelled, session.state)
        assertEquals(1, describer.calls)
    }

    @Test
    fun `the listener hears only changes`() {
        frame()
        session.onFrame(cameraFrame())
        assertEquals(1, states.size)
    }
}
