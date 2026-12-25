package com.app.hushly.preprocessing

import org.junit.Assert.assertEquals
import org.junit.Test

class BrightnessMeterTest {

    @Test
    fun `a flat image has no spread`() {
        val stats = BrightnessMeter.measure(buildImage(4, 4) { _, _ -> 90 })
        assertEquals(BrightnessStats(90f, 0f), stats)
    }

    @Test
    fun `half black and half white is measured exactly`() {
        val stats = BrightnessMeter.measure(buildImage(2, 1) { x, _ -> x * 200 })
        assertEquals(BrightnessStats(100f, 100f), stats)
    }
}
