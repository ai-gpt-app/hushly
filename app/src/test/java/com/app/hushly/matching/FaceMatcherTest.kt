package com.app.hushly.matching

import org.junit.Assert.assertEquals
import org.junit.Test

class FaceMatcherTest {

    private val finder = NearestDistanceFinder(AbsoluteDifferenceMetric)
    private val matcher = FaceMatcher(finder, MatchThresholds(1f, 1f, 2f))

    private fun templates(child: Float, parent: Float) =
    EnrolledTemplates(listOf(vectorOf(child)), listOf(vectorOf(parent)))

    private fun resultFor(probe: Float, templates: EnrolledTemplates) =
            matcher.match(vectorOf(probe), templates)

    @Test
    fun `face close to the child and far from the parent is the child`() {
        assertEquals(MatchResult.Child, resultFor(0.5f, templates(0f, 10f)))
    }

    @Test
    fun `face close to the parent and far from the child is the parent`() {
        assertEquals(MatchResult.Parent, resultFor(9.5f, templates(0f, 10f)))
    }

    @Test
    fun `face far from both is unknown`() {
        assertEquals(MatchResult.Unknown, resultFor(5f, templates(0f, 10f)))
    }

    @Test
    fun `distance exactly at the child threshold still matches`() {
        assertEquals(MatchResult.Child, resultFor(1f, templates(0f, 10f)))
    }

    @Test
    fun `distance just above the child threshold is unknown`() {
        assertEquals(MatchResult.Unknown, resultFor(1.25f, templates(0f, 10f)))
    }

    @Test
    fun `other person exactly at the margin still allows a match`() {
        assertEquals(MatchResult.Child, resultFor(1f, templates(0f, 3f)))
    }

    @Test
    fun `other person inside the margin makes it unknown`() {
        assertEquals(MatchResult.Unknown, resultFor(1f, templates(0f, 2.5f)))
    }

    @Test
    fun `identical child and parent templates are unknown`() {
        assertEquals(MatchResult.Unknown, resultFor(0f, templates(0f, 0f)))
    }

    @Test
    fun `uses the closest of several child templates`() {
        val enrolled = EnrolledTemplates(
                listOf(vectorOf(0f), vectorOf(100f)),
                listOf(vectorOf(200f)),
                )
        assertEquals(MatchResult.Child, resultFor(99.5f, enrolled))
    }
}