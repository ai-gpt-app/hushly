package com.app.hushly.overlay

/** Stands in until the broken screen is built. */
internal object NoOpOverlayController : OverlayController {
    override fun show() = Unit
    override fun hide() = Unit
}
