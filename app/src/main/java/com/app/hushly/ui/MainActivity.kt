package com.app.hushly.ui

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.app.hushly.HushlyApplication
import com.app.hushly.config.Config
import com.app.hushly.monitoring.MonitorService
import com.app.hushly.policy.PolicySettings
import com.app.hushly.storage.result.StorageResult

/** A plain screen to start and stop monitoring, until the parent screens exist. */
@SuppressLint("SetTextI18n")
internal class MainActivity : Activity() {

    private val container by lazy { (application as HushlyApplication).container }
    private val limitField by lazy { createLimitField() }
    private val toggleButton by lazy { createToggleButton() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(createLayout())
    }

    override fun onResume() {
        super.onResume()
        showMonitoring()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray,
    ) {
        if (hasPermission(Manifest.permission.CAMERA)) {
            startMonitoring()
        } else {
            tell("Camera permission is needed. Allow it in the app settings.")
        }
    }

    private fun createLayout() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        fitsSystemWindows = true
        addView(TextView(context).apply { text = EXPLANATION })
        addView(limitField)
        addView(toggleButton)
    }

    private fun createLimitField() = EditText(this).apply {
        inputType = InputType.TYPE_CLASS_NUMBER
        hint = "Limit in minutes"
        setText(container.settings.current().childLimitMinutes.toString())
    }

    private fun createToggleButton() = Button(this).apply {
        setOnClickListener { toggle() }
    }

    private fun toggle() {
        if (container.isMonitoring) stopMonitoring() else askThenStart()
    }

    private fun showMonitoring() {
        val isOn = container.isMonitoring
        toggleButton.text = if (isOn) "Stop monitoring" else "Start monitoring"
        limitField.isEnabled = !isOn
    }

    private fun stopMonitoring() {
        stopService(serviceIntent())
        container.isMonitoring = false
        showMonitoring()
    }

    private fun askThenStart() {
        if (!Settings.canDrawOverlays(this)) {
            askForOverlay()
            return
        }
        val missing = neededPermissions().filterNot { hasPermission(it) }
        if (missing.isEmpty()) {
            startMonitoring()
        } else {
            requestPermissions(missing.toTypedArray(), REQUEST_PERMISSIONS)
        }
    }

    private fun askForOverlay() {
        tell("Allow Hushly to display over other apps, then tap Start again")
        val own = Uri.parse("package:$packageName")
        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, own))
    }

    private fun neededPermissions(): List<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.CAMERA, Manifest.permission.POST_NOTIFICATIONS)
        } else {
            listOf(Manifest.permission.CAMERA)
        }

    private fun hasPermission(permission: String): Boolean =
        checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    private fun startMonitoring() {
        if (container.templates.load() !is StorageResult.Success) {
            tell("Enroll the child first")
        } else if (saveLimit()) {
            startForegroundService(serviceIntent())
            container.isMonitoring = true
            showMonitoring()
            tell("Monitoring started")
        }
    }

    private fun saveLimit(): Boolean {
        val minutes = limitField.text.toString().toIntOrNull()
        if (minutes == null || minutes < Config.MIN_CHILD_LIMIT_MINUTES) {
            tell("Enter a limit of at least ${Config.MIN_CHILD_LIMIT_MINUTES}")
            return false
        }
        val next = PolicySettings(minutes, container.settings.current().cooldownMinutes)
        val isSaved = container.settings.save(next) is StorageResult.Success
        if (!isSaved) tell("Could not save the limit")
        return isSaved
    }

    private fun serviceIntent() = Intent(this, MonitorService::class.java)

    private fun tell(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private companion object {
        const val REQUEST_PERMISSIONS = 1
        const val EXPLANATION = "When the screen has been on for the limit, the front camera " +
            "checks for the enrolled child. Pictures are never stored or sent. A notification " +
            "shows while monitoring is on."
    }
}
