package com.app.hushly.overlay

import com.app.hushly.config.Config

/** The timing of the breaking animation, which spreads once and then stays still. */
internal object BreakTimeline {

    /** How far the damage has spread after [elapsedMillis], from 0 to 1. */
    fun growth(elapsedMillis: Long): Float =
        (elapsedMillis.toFloat() / Config.BREAK_GROWTH_MILLIS).coerceIn(0f, 1f)
}
