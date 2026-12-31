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
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher
import com.app.hushly.HushlyApplication
import com.app.hushly.monitoring.MonitorService
import com.app.hushly.storage.result.StorageResult

/** The parent screen, behind the PIN. Opening it also resumes monitoring that should be on. */
internal class MainActivity : Activity() {

    private val container by lazy { (application as HushlyApplication).container }
    private var isUnlocked = false
    private var page = Page.Home
    private var selectedChild = ""
    private var backCallback: OnBackInvokedCallback? = null
    private var isEnrolling = false

    override fun onResume() {
        super.onResume()
        isEnrolling = false
        startIfReady()
        if (isUnlocked) open(page) else showPin()
    }

    override fun onStop() {
        super.onStop()
        if (!isEnrolling) isUnlocked = false
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        startIfReady()
        if (isUnlocked) open(page)
    }

    private fun showPin() {
        watchBack(false)
        showScreen(PinPanel(this, container.pins) { showHome() })
    }

    private fun showHome() {
        if (!container.choices.hasConsented) {
            showScreen(consentScreen(::agree, ::finish))
            return
        }
        isUnlocked = true
        open(Page.Home)
        askForPermissions()
    }

    private fun agree() {
        container.choices.hasConsented = true
        showHome()
        startIfReady()
    }

    private fun open(next: Page) {
        page = next
        val view = when (next) {
            Page.Home -> homeScreen(container, ::toggle, ::open)
            Page.Children ->
                childrenScreen(
                    container.children,
                    { name -> container.pictures.load(name).firstOrNull() },
                    ::enroll,
                    ::openChild,
                    ::deleteAll,
                    ::test,
                )
            Page.Pictures ->
                picturesScreen(selectedChild, container.pictures.load(selectedChild), ::delete)
            Page.Time -> timeScreen(container.settings, ::changed)
            Page.Gallery -> galleryScreen()
        }
        showScreen(view)
        watchBack(next != Page.Home)
    }

    private fun openChild(name: String) {
        selectedChild = name
        open(Page.Pictures)
    }

    private fun delete() {
        container.children.delete(selectedChild)
        container.pictures.delete(selectedChild)
        open(Page.Children)
    }

    private fun deleteAll() {
        container.children.deleteAll()
        container.pictures.deleteAll()
        open(Page.Children)
    }

    /** Redraws the screen, and lets a running service apply new rules at once. */
    private fun changed() {
        startIfReady()
        open(page)
    }

    /** From Android 13, back is delivered to a callback instead of [onBackPressed]. */
    private fun watchBack(isWanted: Boolean) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        backCallback?.let { onBackInvokedDispatcher.unregisterOnBackInvokedCallback(it) }
        backCallback = null
        if (!isWanted) return
        val callback = OnBackInvokedCallback { open(Page.Home) }
        onBackInvokedDispatcher.registerOnBackInvokedCallback(
            OnBackInvokedDispatcher.PRIORITY_DEFAULT,
            callback,
        )
        backCallback = callback
    }

    @Deprecated("Used before Android 13")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (isUnlocked && page != Page.Home) open(Page.Home) else super.onBackPressed()
    }

    private fun toggle() {
        if (container.monitoring.isWanted) {
            container.monitoring.isWanted = false
            stopService(serviceIntent())
        } else {
            turnOn()
        }
        if (isUnlocked) open(page)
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

    /** Monitoring stops during the test, because both need the camera. */
    private fun test() {
        if (!hasPermission(Manifest.permission.CAMERA)) return askForPermissions()
        isEnrolling = true
        stopService(serviceIntent())
        startActivity(Intent(this, TestActivity::class.java))
    }

    private fun startIfReady() {
        val isReady = container.choices.hasConsented &&
            container.monitoring.isWanted &&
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
