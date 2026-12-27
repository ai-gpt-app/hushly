package com.app.hushly.ui

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.text.InputType
import android.widget.LinearLayout
import com.app.hushly.AppContainer
import com.app.hushly.config.Config
import com.app.hushly.policy.PolicySettings
import com.app.hushly.storage.result.StorageResult

/** The parent's settings and the enrolled children. [onToggle] and [onEnroll] act on them. */
@SuppressLint("ViewConstructor", "SetTextI18n")
internal class HomePanel(
    context: Context,
    private val container: AppContainer,
    private val onToggle: () -> Unit,
    private val onEnroll: (String) -> Unit,
) : LinearLayout(context) {

    init {
        orientation = VERTICAL
        refresh()
    }

    fun refresh() {
        removeAllViews()
        val isOn = container.monitoring.isWanted
        addView(context.label(if (isOn) "Monitoring is on" else "Monitoring is off"))
        addView(context.button(if (isOn) "Turn off" else "Turn on") { onToggle() })
        addLimit()
        addChildren()
    }

    private fun addLimit() {
        val minutes = container.settings.current().childLimitMinutes
        addView(context.label("Check after $minutes minute(s) of use"))
        listOf(1, 5).forEach { preset ->
            addView(context.button("$preset minute(s)") { saveLimit(preset) })
        }
        val custom = context.field("Other minutes", InputType.TYPE_CLASS_NUMBER)
        addView(custom)
        addView(context.button("Set other") { saveLimit(custom.text.toString().toIntOrNull()) })
    }

    private fun saveLimit(minutes: Int?) {
        if (minutes == null || minutes < Config.MIN_CHILD_LIMIT_MINUTES) return
        val cooldown = container.settings.current().cooldownMinutes
        container.settings.save(PolicySettings(minutes, cooldown))
        refresh()
    }

    private fun addChildren() {
        val loaded = container.children.load() as? StorageResult.Success
        if (loaded == null) {
            addView(context.label("Face data cannot be read"))
            addView(context.button("Delete all face data") { deleteAll() })
            return
        }
        addView(context.label("Enrolled children: ${loaded.value.size}"))
        loaded.value.forEach { child ->
            val text = "Delete ${child.name} (${child.templates.samples.size} samples)"
            addView(context.button(text) { confirmDelete(child.name) })
        }
        val name = context.field("New child's name")
        addView(name)
        addView(context.button("Enroll child") { enroll(name.text.toString().trim()) })
    }

    private fun enroll(name: String) {
        val loaded = container.children.load() as? StorageResult.Success ?: return
        val isKnown = loaded.value.any { it.name == name }
        val isFull = loaded.value.size >= Config.MAX_CHILDREN && !isKnown
        if (name.isNotEmpty() && name.length <= Config.MAX_CHILD_NAME_LENGTH && !isFull) {
            onEnroll(name)
        }
    }

    private fun confirmDelete(name: String) {
        AlertDialog.Builder(context)
            .setMessage("Delete the face data of $name?")
            .setPositiveButton("Delete") { _, _ ->
                container.children.delete(name)
                refresh()
            }
            .setNegativeButton("Keep", null)
            .show()
    }

    private fun deleteAll() {
        container.children.deleteAll()
        refresh()
    }
}
