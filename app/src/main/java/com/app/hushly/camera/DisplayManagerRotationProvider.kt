package com.app.hushly.camera

import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import com.app.hushly.config.Config

/** Reads the screen rotation from the system. Needs no activity, so a service can use it. */
internal class DisplayManagerRotationProvider(
    private val displays: DisplayManager,
) : DisplayRotationProvider {

    override fun degrees(): Int = when (displays.getDisplay(Display.DEFAULT_DISPLAY)?.rotation) {
        Surface.ROTATION_90 -> Config.QUARTER_TURN_DEGREES
        Surface.ROTATION_180 -> Config.HALF_TURN_DEGREES
        Surface.ROTATION_270 -> Config.THREE_QUARTER_TURN_DEGREES
        else -> 0
    }
}