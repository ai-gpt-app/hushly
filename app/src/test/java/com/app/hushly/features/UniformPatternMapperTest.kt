package com.app.hushly.features

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class UniformPatternMapperTest {

    private val allCodes = 0..255

    @Test
    fun `all zeros is the first bin`() {
        assertEquals(0, UniformPatternMapper.binFor(0))
    }

    @Test
    fun `all ones is the last uniform bin`() {
        assertEquals(57, UniformPatternMapper.binFor(255))
    }

    @Test
    fun `single runs of ones get ascending bins`() {
        assertEquals(1, UniformPatternMapper.binFor(1))
        assertEquals(3, UniformPatternMapper.binFor(3))
        assertEquals(5, UniformPatternMapper.binFor(6))
        assertEquals(29, UniformPatternMapper.binFor(128))
    }

    @Test
    fun `a run that wraps around the circle is uniform`() {
        assertEquals(30, UniformPatternMapper.binFor(129))
        assertEquals(37, UniformPatternMapper.binFor(193))
    }

    @Test
    fun `separate runs of ones are not uniform`() {
        assertEquals(58, UniformPatternMapper.binFor(5))
        assertEquals(58, UniformPatternMapper.binFor(85))
        assertEquals(58, UniformPatternMapper.binFor(170))
    }

    @Test
    fun `exactly 58 codes are uniform and use bins 0 to 57`() {
        val uniformBins = allCodes.map { UniformPatternMapper.binFor(it) }.filter { it != 58 }
        assertEquals((0..57).toList(), uniformBins.sorted())
    }

    @Test
    fun `198 codes share the non-uniform bin`() {
        assertEquals(198, allCodes.count { UniformPatternMapper.binFor(it) == 58 })
    }

    @Test
    fun `uniform bins increase with the code`() {
        val uniformBins = allCodes.map { UniformPatternMapper.binFor(it) }.filter { it != 58 }
        assertTrue(uniformBins == uniformBins.sorted())
    }

    @Test
    fun `rejects a negative code`() {
        assertThrows(IllegalArgumentException::class.java) { UniformPatternMapper.binFor(-1) }
    }

    @Test
    fun `rejects a code above 255`() {
        assertThrows(IllegalArgumentException::class.java) { UniformPatternMapper.binFor(256) }
    }
}