package com.app.hushly.enrollment

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PoseGuideTest {

    @Test
    fun `the hints repeat in order`() {
        assertEquals(PoseHint.Straight, PoseGuide.hintFor(0))
        assertEquals(PoseHint.LookDown, PoseGuide.hintFor(4))
        assertEquals(PoseHint.Straight, PoseGuide.hintFor(5))
    }

    @Test
    fun `a negative count is rejected`() {
        assertThrows(IllegalArgumentException::class.java) { PoseGuide.hintFor(-1) }
    }
}
