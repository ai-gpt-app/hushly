package com.app.hushly.clock

import android.os.SystemClock

/** The real clock: time since the phone booted, which a child cannot change in settings. */
internal object AndroidClock : Clock {

    override fun elapsedRealtimeMillis(): Long = SystemClock.elapsedRealtime()
}