package com.app.hushly.overlay

import android.content.Context
import android.graphics.PixelFormat
import android.media.AudioManager
import android.os.Handler
import android.provider.Settings
import android.view.WindowManager
import com.app.hushly.config.Config
import com.app.hushly.logger.Logger

/**
 * Shows the broken screen over other apps. It needs the "display over other apps" permission
 * and does nothing without it. For an emergency call it steps aside, and it returns once no
 * call is in progress. Use it on the thread of [handler] only.
 */
internal class BrokenScreenOverlay(
    private val context: Context,
    private val dialer: EmergencyDialer,
    private val handler: Handler,
    private val logger: Logger,
    private val onDismiss: () -> Unit,
) : OverlayController {

    private val windows = context.getSystemService(WindowManager::class.java)
    private val audio = context.getSystemService(AudioManager::class.java)
    private var view: BrokenScreenView? = null
    private var isSteppedAside = false
    private val comeBack = Runnable { returnAfterEmergency() }

    override fun show() {
        if (isSteppedAside || view != null || !Settings.canDrawOverlays(context)) return
        val created = createView()
        try {
            windows.addView(created, layoutParams())
            view = created
        } catch (error: WindowManager.BadTokenException) {
            logger.error(TAG, error)
        } catch (error: SecurityException) {
            logger.error(TAG, error)
        }
    }

    override fun hide() {
        handler.removeCallbacks(comeBack)
        isSteppedAside = false
        removeView()
    }

    private fun createView(): BrokenScreenView {
        val gesture = DismissGesture()
        return BrokenScreenView(
            context,
            { corner, at -> if (gesture.onTap(corner, at)) handler.post { onDismiss() } },
            { stepAside() },
        )
    }

    private fun stepAside() {
        if (!dialer.open()) return
        isSteppedAside = true
        removeView()
        handler.postDelayed(comeBack, Config.EMERGENCY_RETURN_MILLIS)
    }

    private fun returnAfterEmergency() {
        if (audio.mode != AudioManager.MODE_NORMAL) {
            handler.postDelayed(comeBack, Config.EMERGENCY_RETURN_MILLIS)
            return
        }
        isSteppedAside = false
        show()
    }

    private fun removeView() {
        view?.let { windows.removeView(it) }
        view = null
    }

    private fun layoutParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.OPAQUE,
    )

    private companion object {
        const val TAG = "BrokenScreenOverlay"
    }
}
