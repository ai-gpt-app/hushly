package com.app.hushly.enrollment

import com.app.hushly.camera.CameraFrame
import com.app.hushly.config.Config
import com.app.hushly.matching.ChildTemplates
import com.app.hushly.model.FeatureVector
import com.app.hushly.model.RgbImage
import com.app.hushly.recognition.DescribeResult
import com.app.hushly.recognition.FrameDescriber
import com.app.hushly.recognition.RejectReason
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.templates.TemplateRepository

/**
 * The samples a parent picks for one child. Each keeps its picture, so that removing a
 * picture removes its sample. Safe to use from the camera and main threads.
 */
internal class ManualScan(
    private val describer: FrameDescriber,
    private val repository: TemplateRepository,
) {

    private class Sample(val vector: FeatureVector, val picture: ByteArray)

    private val samples = mutableListOf<Sample>()

    /** The pictures of the samples held, in the order they were taken. */
    @get:Synchronized
    val pictures: List<ByteArray>
        get() = samples.map { it.picture }

    /**
     * Takes [frame] as a sample, shown by its portrait if [encode] is given, else by [picture].
     * Returns why it cannot be used, or null once it is taken.
     */
    @Synchronized
    fun capture(
        frame: CameraFrame,
        picture: ByteArray,
        encode: ((RgbImage) -> ByteArray)? = null,
    ): RejectReason? =
        when (val result = describer.describe(frame)) {
            is DescribeResult.Rejected -> result.reason
            is DescribeResult.Described ->
                if (result.faceCount > 1) {
                    RejectReason.MultipleFaces
                } else {
                    val portrait = result.portrait?.let { encode?.invoke(it) }
                    keep(Sample(result.vectors.first(), portrait ?: picture))
                }
        }

    /** Drops the sample at [index]. An index outside the list is ignored. */
    @Synchronized
    fun remove(index: Int) {
        if (index in samples.indices) samples.removeAt(index)
    }

    /** Saves the samples. Fails with fewer than [Config.MIN_SCAN_SAMPLES]. */
    @Synchronized
    fun save(): StorageResult<Unit> {
        if (samples.size < Config.MIN_SCAN_SAMPLES) return StorageResult.Failure
        return repository.save(ChildTemplates(samples.map { it.vector }))
    }

    private fun keep(sample: Sample): RejectReason? {
        if (samples.size < Config.ENROLLMENT_SAMPLE_COUNT) samples.add(sample)
        return null
    }
}
