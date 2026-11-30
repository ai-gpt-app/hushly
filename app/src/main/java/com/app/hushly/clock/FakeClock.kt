package com.app.hushly.clock

import com.app.hushly.config.Config

/** Clock whose time only moves when a test advances it. */
internal class FakeClock(private var nowMillis: Long = 0L) : Clock {

    override fun elapsedRealtimeMillis(): Long = nowMillis

    /** Moves time forward by [minutes]. */
    fun advanceMinutes(minutes: Int) {
        advanceMillis(minutes * Config.MILLIS_PER_MINUTE)
    }

    /** Moves time forward by [millis]. */
    fun advanceMillis(millis: Long) {
        nowMillis += millis
    }
}