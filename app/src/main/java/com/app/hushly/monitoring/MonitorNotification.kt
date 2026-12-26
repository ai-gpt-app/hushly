package com.app.hushly.monitoring

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.provider.Settings
import com.app.hushly.config.Config
import com.app.hushly.policy.MonitorState

/** Builds the notification of the monitoring service, with its Pause or Resume action. */
internal class MonitorNotification(private val service: Service) {

    private val manager = service.getSystemService(NotificationManager::class.java)

    init {
        manager.createNotificationChannel(
            NotificationChannel(
                Config.NOTIFICATION_CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    /**
     * While the broken screen covers the phone, the notification says only that monitoring is
     * on and offers no action, so that one tap cannot clear the screen.
     */
    fun build(state: MonitorState, report: CheckReport): Notification {
        val isCovered = state == MonitorState.Triggered && Settings.canDrawOverlays(service)
        val text = if (isCovered) COVERED_TEXT else MonitorStatusText.of(state, report)
        val builder = Notification.Builder(service, Config.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle(TITLE)
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setOnlyAlertOnce(true)
            .setOngoing(true)
        if (!isCovered) builder.addAction(toggleAction(state == MonitorState.Paused))
        return builder.build()
    }

    fun update(state: MonitorState, report: CheckReport) {
        manager.notify(Config.NOTIFICATION_ID, build(state, report))
    }

    private fun toggleAction(isPaused: Boolean): Notification.Action {
        val action = if (isPaused) MonitorService.ACTION_RESUME else MonitorService.ACTION_PAUSE
        val intent = Intent(service, MonitorService::class.java).setAction(action)
        val pending = PendingIntent.getService(service, 0, intent, PendingIntent.FLAG_IMMUTABLE)
        val label = if (isPaused) "Resume" else "Pause"
        return Notification.Action.Builder(null, label, pending).build()
    }

    private companion object {
        const val TITLE = "Hushly is on"
        const val CHANNEL_NAME = "Monitoring"
        const val COVERED_TEXT = "Monitoring"
    }
}
