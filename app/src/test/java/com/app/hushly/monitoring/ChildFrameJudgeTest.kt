package com.app.hushly.monitoring

import com.app.hushly.detection.cameraFrame
import com.app.hushly.enrollment.FakeFrameDescriber
import com.app.hushly.enrollment.rejected
import com.app.hushly.logger.NoOpLogger
import com.app.hushly.matching.ChildTemplates
import com.app.hushly.matching.ChiSquareDistance
import com.app.hushly.matching.MatchResult
import com.app.hushly.matching.NearestDistanceFinder
import com.app.hushly.matching.ThresholdCalibrator
import com.app.hushly.model.FeatureVector
import com.app.hushly.recognition.DescribeResult
import com.app.hushly.recognition.RejectReason
import com.app.hushly.storage.blob.FakeBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.FakeSecretKeyProvider
import com.app.hushly.storage.crypto.testKey
import com.app.hushly.storage.children.ChildRepository
import org.junit.Assert.assertEquals
import org.junit.Test

class ChildFrameJudgeTest {

    private val describer = FakeFrameDescriber()
    private val children = ChildRepository(
        FakeBlobStorage(),
        AesGcmBlobCipher(FakeSecretKeyProvider(testKey(1)), NoOpLogger),
    )
    private val finder = NearestDistanceFinder(ChiSquareDistance)
    private val judge =
        ChildFrameJudge(describer, children, finder, ThresholdCalibrator(finder))

    private fun vector(first: Float) =
        FeatureVector(FloatArray(3776) { if (it == 0) first else 1f })

    private fun enroll() {
        children.templatesFor("Asha").save(ChildTemplates(listOf(vector(1f), vector(2f))))
    }

    private fun see(vararg vectors: FeatureVector): MatchResult {
        describer.result = DescribeResult.Described(vectors.toList(), vectors.size)
        return judge.judge(cameraFrame())
    }

    @Test
    fun `one matching face among others is the child`() {
        enroll()
        assertEquals(MatchResult.Child, see(vector(100f), vector(1f)))
    }

    @Test
    fun `children are kept apart and deleted one at a time`() {
        enroll()
        children.templatesFor("Ravi").save(ChildTemplates(listOf(vector(50f), vector(51f))))
        assertEquals(MatchResult.Child, see(vector(50f)))
        children.delete("Ravi")
        assertEquals(MatchResult.Unknown, see(vector(50f)))
        assertEquals(MatchResult.Child, see(vector(1f)))
    }

    @Test
    fun `a different face is unknown`() {
        enroll()
        assertEquals(MatchResult.Unknown, see(vector(100f)))
    }

    @Test
    fun `without enrollment every face is unknown`() {
        assertEquals(MatchResult.Unknown, see(vector(1f)))
    }

    @Test
    fun `a rejected frame is unknown`() {
        enroll()
        describer.result = rejected(RejectReason.TooDark)
        assertEquals(MatchResult.Unknown, judge.judge(cameraFrame()))
    }
}
