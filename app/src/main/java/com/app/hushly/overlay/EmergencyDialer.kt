package com.app.hushly.overlay

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.app.hushly.config.Config
import com.app.hushly.logger.Logger

/** Opens the dialer with the emergency number filled in. The person still presses call. */
internal class EmergencyDialer(private val context: Context, private val logger: Logger) {

    /** Returns false if no dialer could be opened. */
    fun open(): Boolean = try {
        val number = Uri.parse("tel:${Config.EMERGENCY_NUMBER}")
        val intent = Intent(Intent.ACTION_DIAL, number).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    } catch (error: ActivityNotFoundException) {
        logger.error(TAG, error)
        false
    }

    private companion object {
        const val TAG = "EmergencyDialer"
    }
}
