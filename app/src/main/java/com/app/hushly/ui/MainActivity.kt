package com.app.hushly.ui

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import com.app.hushly.HushlyApplication
import com.app.hushly.monitoring.MonitorService
import com.app.hushly.storage.result.StorageResult

/** The parent screen, behind the PIN. Opening it also resumes monitoring that should be on. */
internal class MainActivity : Activity() {

    private val container by lazy { (application as HushlyApplication).container }
    private var home: HomePanel? = null
    private var isEnrolling = false

    override fun onResume() {
        super.onResume()
        isEnrolling = false
        startIfReady()
        home?.refresh() ?: showPin()
    }

    override fun onStop() {
        super.onStop()
        if (!isEnrolling) home = null
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        startIfReady()
        home?.refresh()
    }

    private fun showPin() {
        showScreen(PinPanel(this, container.pins) { showHome() })
    }

    private fun showHome() {
        val panel = HomePanel(this, container, ::toggle, ::enroll)
        home = panel
        showScreen(panel)
        askForPermissions()
    }

    private fun toggle() {
        if (container.monitoring.isWanted) {
            container.monitoring.isWanted = false
            stopService(serviceIntent())
        } else {
            turnOn()
        }
        home?.refresh()
    }

    private fun turnOn() {
        val loaded = container.children.load() as? StorageResult.Success
        when {
            loaded?.value.isNullOrEmpty() -> tell("Enroll a child first")
            !hasPermission(Manifest.permission.CAMERA) -> askForPermissions()
            !isAccessibilityOn() -> {
                tell("Turn on Hushly under Accessibility, then come back")
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
            else -> container.monitoring.isWanted = true
        }
        startIfReady()
    }

    private fun enroll(name: String) {
        if (!hasPermission(Manifest.permission.CAMERA)) return askForPermissions()
        isEnrolling = true
        stopService(serviceIntent())
        startActivity(Intent(this, EnrollActivity::class.java).putExtra(EXTRA_NAME, name))
    }

    private fun startIfReady() {
        val isReady = container.monitoring.isWanted &&
            hasPermission(Manifest.permission.CAMERA) &&
            isAccessibilityOn()
        if (isReady) startForegroundService(serviceIntent())
    }

    private fun isAccessibilityOn(): Boolean {
        val manager = getSystemService(AccessibilityManager::class.java)
        return manager
            .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
            .any { it.resolveInfo.serviceInfo.packageName == packageName }
    }

    private fun askForPermissions() {
        val needed = mutableListOf(Manifest.permission.CAMERA)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            needed.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        val missing = needed.filterNot { hasPermission(it) }
        if (missing.isNotEmpty()) requestPermissions(missing.toTypedArray(), 1)
    }

    private fun hasPermission(permission: String): Boolean =
        checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    private fun serviceIntent() = Intent(this, MonitorService::class.java)

    private fun tell(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    companion object {
        const val EXTRA_NAME = "name"
    }
}
