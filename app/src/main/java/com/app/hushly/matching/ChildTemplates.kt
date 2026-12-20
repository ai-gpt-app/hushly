package com.app.hushly.matching

import com.app.hushly.model.FeatureVector

/**
 * The stored face descriptions of the enrolled child. The list is copied.
 *
 * @throws IllegalArgumentException if the list is empty
 */
internal class ChildTemplates(samples: List<FeatureVector>) {

    val samples: List<FeatureVector> = samples.toList()

    init {
        require(this.samples.isNotEmpty()) { "At least one template is required" }
    }
}