package com.app.hushly.overlay

import android.accessibilityservice.AccessibilityService
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.view.WindowManager
import com.app.hushly.config.Config
import com.app.hushly.logger.Logger

/**
 * Shows the broken screen over everything, through the accessibility service given by [host].
 * Without that service it does nothing. For an emergency call it steps aside, and it returns
 * once no call is in progress. Use it on the thread of [handler] only.
 */
internal class BrokenScreenOverlay(
    private val host: () -> AccessibilityService?,
    private val effects: BrokenScreenEffects,
    private val picker: LookPicker,
    private val handler: Handler,
    private val logger: Logger,
    private val onDismiss: () -> Unit,
) : OverlayController {

    private var view: BrokenScreenView? = null
    private var shownOn: AccessibilityService? = null
    private var look: BrokenLook? = null
    private var isSteppedAside = false
    private val comeBack = Runnable { returnAfterEmergency() }

    override fun show() {
        val service = host()
        if (shownOn !== service) removeView()
        if (isSteppedAside || view != null || service == null) return
        val created = createView(service, look ?: picker.next().also { look = it })
        try {
            windows(service).addView(created, layoutParams())
            view = created
            shownOn = service
            effects.start()
            closeShade(service)
        } catch (error: WindowManager.BadTokenException) {
            logger.error(TAG, error)
        }
    }

    override fun hide() {
        handler.removeCallbacks(comeBack)
        isSteppedAside = false
        look = null
        removeView()
    }

    private fun createView(service: AccessibilityService, chosen: BrokenLook): BrokenScreenView {
        val gesture = DismissGesture()
        return BrokenScreenView(
            service,
            chosen,
            { corner, at -> if (gesture.onTap(corner, at)) handler.post { onDismiss() } },
            { stepAside(service) },
        )
    }

    private fun stepAside(service: AccessibilityService) {
        if (!EmergencyDialer(service, logger).open()) return
        isSteppedAside = true
        removeView()
        handler.postDelayed(comeBack, Config.EMERGENCY_RETURN_MILLIS)
    }

    private fun returnAfterEmergency() {
        val audio = host()?.getSystemService(AudioManager::class.java)
        if (audio != null && audio.mode != AudioManager.MODE_NORMAL) {
            handler.postDelayed(comeBack, Config.EMERGENCY_RETURN_MILLIS)
            return
        }
        isSteppedAside = false
        show()
    }

    private fun removeView() {
        val shown = view ?: return
        try {
            shownOn?.let { windows(it).removeView(shown) }
        } catch (error: IllegalArgumentException) {
            logger.error(TAG, error)
        }
        view = null
        shownOn = null
        effects.stop()
    }

    private fun windows(service: AccessibilityService) =
        service.getSystemService(WindowManager::class.java)

    private fun closeShade(service: AccessibilityService) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            service.performGlobalAction(
                AccessibilityService.GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE,
            )
        }
    }

    private fun layoutParams(): WindowManager.LayoutParams {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.OPAQUE,
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            params.fitInsetsTypes = 0
            params.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        }
        return params
    }

    private companion object {
        const val TAG = "BrokenScreenOverlay"
    }
}
