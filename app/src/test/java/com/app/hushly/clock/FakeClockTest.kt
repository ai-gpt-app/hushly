package com.app.hushly.clock

import org.junit.Assert.assertEquals
import org.junit.Test

class FakeClockTest {

    @Test
    fun `starts at zero by default`() {
        assertEquals(0L, FakeClock().elapsedRealtimeMillis())
    }

    @Test
    fun `advancing by one minute adds sixty thousand milliseconds`() {
        val clock = FakeClock()
        clock.advanceMinutes(1)
        assertEquals(60_000L, clock.elapsedRealtimeMillis())
    }

    @Test
    fun `advances accumulate`() {
        val clock = FakeClock()
        clock.advanceMinutes(5)
        clock.advanceMinutes(10)
        assertEquals(900_000L, clock.elapsedRealtimeMillis())
    }

    @Test
    fun `advancing by milliseconds adds exactly those milliseconds`() {
        val clock = FakeClock(100L)
        clock.advanceMillis(25L)
        assertEquals(125L, clock.elapsedRealtimeMillis())
    }
}