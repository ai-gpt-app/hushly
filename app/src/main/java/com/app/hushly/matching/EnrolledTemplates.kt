package com.app.hushly.matching

import com.app.hushly.model.FeatureVector

/**
 * The stored face descriptions of the child and the parent. Both lists are copied.
 *
 * @throws IllegalArgumentException if either list is empty
 */
internal class EnrolledTemplates(child: List<FeatureVector>, parent: List<FeatureVector>) {

    val child: List<FeatureVector> = child.toList()
    val parent: List<FeatureVector> = parent.toList()

    init {
        require(this.child.isNotEmpty() && this.parent.isNotEmpty()) {
            "Both the child and the parent need at least one template"
        }
    }
}