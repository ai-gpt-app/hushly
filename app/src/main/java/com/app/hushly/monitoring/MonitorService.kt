package com.app.hushly.monitoring

import android.app.KeyguardManager
import android.app.Service
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import com.app.hushly.HushlyApplication
import com.app.hushly.config.Config
import com.app.hushly.policy.MonitorEvent
import com.app.hushly.policy.MonitorState

/**
 * The camera foreground service. It must be started while the app is visible. It is not
 * restarted by the system, because Android refuses a camera service started from background.
 */
internal class MonitorService : Service() {

    private val container by lazy { (application as HushlyApplication).container }
    private val notification by lazy { MonitorNotification(this) { container.overlayHost != null } }
    private var controller: MonitorController? = null
    private var receiver: ScreenStateReceiver? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val running = controller ?: startMonitoring()
        if (running == null) {
            stopSelf()
        } else {
            handle(running, intent?.action)
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        receiver?.let { unregisterReceiver(it) }
        receiver = null
        controller?.stop()
        controller = null
        super.onDestroy()
    }

    private fun handle(running: MonitorController, action: String?) {
        when (action) {
            ACTION_PAUSE -> running.onEvent(MonitorEvent.PauseRequested)
            ACTION_RESUME -> running.onEvent(MonitorEvent.ResumeRequested)
            else -> running.refresh()
        }
    }

    private fun startMonitoring(): MonitorController? {
        if (!enterForeground()) return null
        val isScreenOn = isInUse()
        val created = container.monitorController(isScreenOn, notification::update)
        controller = created
        watchScreen(created)
        created.onEvent(screenEvent(isScreenOn))
        return created
    }

    private fun isInUse(): Boolean =
        getSystemService(PowerManager::class.java).isInteractive &&
            !getSystemService(KeyguardManager::class.java).isKeyguardLocked

    private fun screenEvent(isScreenOn: Boolean): MonitorEvent =
        if (isScreenOn) MonitorEvent.ScreenTurnedOn else MonitorEvent.ScreenTurnedOff

    private fun watchScreen(running: MonitorController) {
        val filter = IntentFilter(Intent.ACTION_SCREEN_ON)
        filter.addAction(Intent.ACTION_SCREEN_OFF)
        filter.addAction(Intent.ACTION_USER_PRESENT)
        val created = ScreenStateReceiver(running::onEvent)
        registerReceiver(created, filter)
        receiver = created
    }

    private fun enterForeground(): Boolean = try {
        showForeground()
        true
    } catch (error: SecurityException) {
        container.logger.error(TAG, error)
        false
    }

    private fun showForeground() {
        val shown = notification.build(MonitorState.Idle, CheckReport.None)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val type = ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
            startForeground(Config.NOTIFICATION_ID, shown, type)
        } else {
            startForeground(Config.NOTIFICATION_ID, shown)
        }
    }

    companion object {
        const val ACTION_PAUSE = "com.app.hushly.action.PAUSE"
        const val ACTION_RESUME = "com.app.hushly.action.RESUME"
        private const val TAG = "MonitorService"
    }
}
