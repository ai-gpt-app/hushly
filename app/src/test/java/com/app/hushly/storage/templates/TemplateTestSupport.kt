package com.app.hushly.storage.templates

import com.app.hushly.config.Config
import com.app.hushly.matching.EnrolledTemplates
import com.app.hushly.model.FeatureVector
import org.junit.Assert.assertEquals

/** Builds a full-size vector whose values start at [seed] and rise by 0.001 per position. */
internal fun fullVector(seed: Float): FeatureVector =
    FeatureVector(FloatArray(Config.FEATURE_VECTOR_SIZE) { seed + it * 0.001f })

/** Fails unless both lists hold the same vectors in the same order. */
internal fun assertSameVectors(expected: List<FeatureVector>, actual: List<FeatureVector>) {
    assertEquals(expected.size, actual.size)
    expected.indices.forEach { assertSameVector(expected[it], actual[it]) }
}

/** Fails unless both hold the same child and parent vectors. */
internal fun assertSameTemplates(expected: EnrolledTemplates, actual: EnrolledTemplates) {
    assertSameVectors(expected.child, actual.child)
    assertSameVectors(expected.parent, actual.parent)
}

private fun assertSameVector(expected: FeatureVector, actual: FeatureVector) {
    assertEquals(expected.size, actual.size)
    for (index in 0 until expected.size) {
        assertEquals(expected.valueAt(index), actual.valueAt(index), 0f)
    }
}