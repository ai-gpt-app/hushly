package com.app.hushly.matching

import com.app.hushly.model.FeatureVector

/** Builds a [FeatureVector] from [values] for tests. */
internal fun vectorOf(vararg values: Float): FeatureVector = FeatureVector(values)