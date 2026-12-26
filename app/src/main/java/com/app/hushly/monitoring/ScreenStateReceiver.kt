package com.app.hushly.monitoring

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.app.hushly.policy.MonitorEvent

/** Turns screen on and off broadcasts into monitor events. */
internal class ScreenStateReceiver(
    private val onEvent: (MonitorEvent) -> Unit,
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_SCREEN_ON -> onEvent(MonitorEvent.ScreenTurnedOn)
            Intent.ACTION_SCREEN_OFF -> onEvent(MonitorEvent.ScreenTurnedOff)
        }
    }
}
