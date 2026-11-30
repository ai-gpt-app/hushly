package com.app.hushly.clock

/** Source of time. All time access goes through this so tests can control it. */
internal interface Clock {

    /** Milliseconds since device boot. Monotonic, so wall-clock changes don't affect it. */
    fun elapsedRealtimeMillis(): Long
}