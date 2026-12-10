package com.app.hushly.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FpsRangeChooserTest {

    @Test
    fun `the range with the lowest top rate wins`() {
        val available = listOf(15..30, 30..30, 15..15, 7..30)
        assertEquals(15..15, FpsRangeChooser.choose(available))
    }

    @Test
    fun `equal top rates give the lower bottom rate`() {
        assertEquals(10..15, FpsRangeChooser.choose(listOf(15..15, 10..15)))
    }

    @Test
    fun `a single range is returned`() {
        assertEquals(30..30, FpsRangeChooser.choose(listOf(30..30)))
    }

    @Test
    fun `an empty list gives null`() {
        assertNull(FpsRangeChooser.choose(emptyList()))
    }
}