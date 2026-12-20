package com.app.hushly.matching

import org.junit.Assert.assertEquals
import org.junit.Test

class FaceMatcherTest {

    private val finder = NearestDistanceFinder(AbsoluteDifferenceMetric)
    private val matcher = FaceMatcher(finder, ChildMatchThreshold(1f))

    private fun templates(vararg values: Float) = ChildTemplates(values.map { vectorOf(it) })

    private fun resultFor(probe: Float, templates: ChildTemplates) =
        matcher.match(vectorOf(probe), templates)

    @Test
    fun `a face close to the child is the child`() {
        assertEquals(MatchResult.Child, resultFor(0.5f, templates(0f)))
    }

    @Test
    fun `a face exactly at the limit still matches`() {
        assertEquals(MatchResult.Child, resultFor(1f, templates(0f)))
    }

    @Test
    fun `a face just beyond the limit is unknown`() {
        assertEquals(MatchResult.Unknown, resultFor(1.5f, templates(0f)))
    }

    @Test
    fun `a face far from the child is unknown`() {
        assertEquals(MatchResult.Unknown, resultFor(50f, templates(0f)))
    }

    @Test
    fun `the closest of several samples counts`() {
        assertEquals(MatchResult.Child, resultFor(99.5f, templates(0f, 100f)))
    }

    @Test
    fun `a limit of zero matches only an identical face`() {
        val strict = FaceMatcher(finder, ChildMatchThreshold(0f))
        assertEquals(MatchResult.Child, strict.match(vectorOf(2f), templates(2f)))
        assertEquals(MatchResult.Unknown, strict.match(vectorOf(2.1f), templates(2f)))
    }

    @Test
    fun `the distance is the one to the closest sample`() {
        assertEquals(4f, matcher.distanceTo(vectorOf(4f), templates(0f, 10f)), 0f)
    }
}