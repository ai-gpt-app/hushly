package com.app.hushly.matching

import com.app.hushly.model.FeatureVector
import org.junit.Assert.assertEquals
import org.junit.Test

class FaceAreaDistanceTest {

    private val plain = FeatureVector(FloatArray(3776))

    private fun changedCell(cell: Int) =
        FeatureVector(FloatArray(3776) { if (it == cell * 59) 1f else 0f })

    @Test
    fun `corner cells are ignored`() {
        listOf(0, 1, 8, 7, 56, 63).forEach {
            assertEquals(0f, FaceAreaDistance.distance(plain, changedCell(it)), 0f)
        }
    }

    @Test
    fun `other cells count`() {
        assertEquals(1f, FaceAreaDistance.distance(plain, changedCell(27)), 0f)
        assertEquals(1f, FaceAreaDistance.distance(plain, changedCell(2)), 0f)
    }
}
