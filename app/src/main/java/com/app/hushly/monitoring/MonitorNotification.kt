package com.app.hushly.monitoring

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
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

    fun build(state: MonitorState, report: CheckReport): Notification =
        Notification.Builder(service, Config.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle(TITLE)
            .setContentText(MonitorStatusText.of(state, report))
            .setStyle(Notification.BigTextStyle().bigText(MonitorStatusText.of(state, report)))
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .addAction(toggleAction(state == MonitorState.Paused))
            .build()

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
    }
}
