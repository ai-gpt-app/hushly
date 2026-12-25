package com.app.hushly.enrollment

import com.app.hushly.model.FeatureVector
import com.app.hushly.recognition.RejectReason

/** What happened to one frame offered to a [SampleCollector]. */
internal sealed interface SampleOutcome {

    /** The frame came too soon after the last attempt and was not examined. */
    data object Skipped : SampleOutcome

    /** The frame gave a sample. [count] samples are now held. */
    data class Accepted(val count: Int) : SampleOutcome

    /** The frame could not be used. */
    data class Rejected(val reason: RejectReason) : SampleOutcome

    /** Enough samples are held. */
    class Finished(samples: List<FeatureVector>) : SampleOutcome {

        /** A private copy of the samples. */
        val samples: List<FeatureVector> = samples.toList()
    }

    /** Too many attempts. [commonReason] is the most frequent rejection, if there was one. */
    data class GaveUp(val commonReason: RejectReason?) : SampleOutcome
}
