package com.app.hushly.overlay

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.app.hushly.HushlyApplication

/**
 * Lets the broken screen cover the whole display, system bars included. It reads no screen
 * content and ignores all events.
 */
internal class BrokenScreenAccessibilityService : AccessibilityService() {

    private val container by lazy { (application as HushlyApplication).container }

    override fun onServiceConnected() {
        container.overlayHost = this
    }

    override fun onUnbind(intent: Intent?): Boolean {
        container.overlayHost = null
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit
}
