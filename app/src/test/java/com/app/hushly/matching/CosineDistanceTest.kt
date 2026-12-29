package com.app.hushly.matching

import com.app.hushly.model.FeatureVector
import org.junit.Assert.assertEquals
import org.junit.Test

class CosineDistanceTest {

    private val along = FeatureVector(floatArrayOf(1f, 0f))
    private val across = FeatureVector(floatArrayOf(0f, 1f))

    @Test
    fun `equal directions are 0 apart and right angles 1`() {
        assertEquals(0f, CosineDistance.distance(along, along), 0f)
        assertEquals(1f, CosineDistance.distance(along, across), 0f)
    }
}
