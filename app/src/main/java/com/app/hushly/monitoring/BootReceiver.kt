package com.app.hushly.monitoring

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.app.hushly.config.Config
import com.app.hushly.ui.MainActivity

/**
 * After a restart, asks the parent to tap once. Android does not let an app start the camera
 * from the background.
 */
internal class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!MonitoringSwitch(context).isWanted) return
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            Config.RESUME_CHANNEL_ID,
            "Resume reminder",
            NotificationManager.IMPORTANCE_HIGH,
        )
        manager.createNotificationChannel(channel)
        manager.notify(Config.RESUME_NOTIFICATION_ID, reminder(context))
    }

    private fun reminder(context: Context): Notification {
        val open = Intent(context, MainActivity::class.java)
        val pending = PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE)
        return Notification.Builder(context, Config.RESUME_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setContentTitle("Hushly is not monitoring yet")
            .setContentText("Tap to resume")
            .setContentIntent(pending)
            .setAutoCancel(true)
            .build()
    }
}
