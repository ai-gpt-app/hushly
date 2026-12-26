package com.app.hushly.overlay

/** Shows and removes the broken screen. Both calls may be repeated without harm. */
internal interface OverlayController {

    /** Covers the screen. */
    fun show()

    /** Uncovers the screen. */
    fun hide()
}
