package com.app.hushly.overlay

import com.app.hushly.config.Config

/**
 * The parent's secret gesture: the four corners tapped clockwise from the top left, all within
 * [Config.GESTURE_WINDOW_MILLIS]. A wrong or late tap starts over.
 */
internal class DismissGesture {

    private var progress = 0
    private var startedAtMillis = 0L

    /** Records a tap at [atMillis]. Returns true when it completes the gesture. */
    fun onTap(corner: ScreenCorner?, atMillis: Long): Boolean {
        if (!continues(corner, atMillis)) progress = 0
        if (corner != ScreenCorner.entries[progress]) return false
        if (progress == 0) startedAtMillis = atMillis
        progress++
        val isComplete = progress == ScreenCorner.entries.size
        if (isComplete) progress = 0
        return isComplete
    }

    private fun continues(corner: ScreenCorner?, atMillis: Long): Boolean =
        progress > 0 &&
            corner == ScreenCorner.entries[progress] &&
            atMillis - startedAtMillis <= Config.GESTURE_WINDOW_MILLIS
}
