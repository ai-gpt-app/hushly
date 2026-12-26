package com.app.hushly.overlay

import com.app.hushly.config.Config

/** The timing of the breaking animation. Flashes stay far enough apart to be safe to watch. */
internal object BreakTimeline {

    /** How far the damage has spread after [elapsedMillis], from 0 to 1. */
    fun growth(elapsedMillis: Long): Float =
        (elapsedMillis.toFloat() / Config.BREAK_GROWTH_MILLIS).coerceIn(0f, 1f)

    /** Whether the screen flashes at [elapsedMillis]. */
    fun isFlash(elapsedMillis: Long): Boolean = Config.FLASH_STARTS_MILLIS.any {
        elapsedMillis >= it && elapsedMillis < it + Config.FLASH_MILLIS
    }

    /** Whether the opening animation is over. */
    fun isSettled(elapsedMillis: Long): Boolean =
        elapsedMillis >= Config.FLASH_STARTS_MILLIS.last() + Config.FLASH_MILLIS
}
