package com.app.hushly.ui

import android.content.Context
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import com.app.hushly.config.Config
import com.app.hushly.policy.PolicySettings
import com.app.hushly.storage.settings.SettingsRepository

/** Sets how long the phone may be used, and the break after the parent clears the screen. */
internal fun Context.timeScreen(settings: SettingsRepository, onChanged: () -> Unit): View {
    val page = column()
    val current = settings.current()
    fun save(limit: Int, pause: Int) {
        if (limit < Config.MIN_CHILD_LIMIT_MINUTES) return
        settings.save(PolicySettings(limit, pause))
        onChanged()
    }
    page.add(title("Time rules"))
    val limit = label("Check after ${current.childLimitMinutes} min of use", 20f)
    page.add(withHelp(limit, "Time limit", LIMIT_HELP))
    page.add(choices(listOf(1, 5, 15, 30), current.childLimitMinutes) {
        save(it, current.cooldownMinutes)
    })
    page.addOther("Other minutes") { save(it, current.cooldownMinutes) }
    val pause = label("Break: ${current.cooldownMinutes} min", 20f)
    page.add(withHelp(pause, "Break", BREAK_HELP))
    page.add(choices(listOf(0, 1, 5, 10), current.cooldownMinutes) {
        save(current.childLimitMinutes, it)
    })
    page.addOther("Other break minutes") { save(current.childLimitMinutes, it) }
    return page
}

private const val LIMIT_HELP = "Minutes the phone can be used, while unlocked, before the " +
    "camera checks for your child. At least 1."
private const val BREAK_HELP = "Minutes Hushly waits after you clear the broken screen " +
    "before it starts counting again. 0 means counting starts at once."

/** A box for a number of minutes, with its Set button. */
private fun LinearLayout.addOther(hint: String, onSet: (Int) -> Unit) {
    val box = context.field(hint, InputType.TYPE_CLASS_NUMBER)
    add(box)
    add(context.button("Set") { box.text.toString().toIntOrNull()?.let(onSet) })
}

/** A row of equally wide buttons, one per number of minutes. [selected] is filled and ticked. */
private fun Context.choices(minutes: List<Int>, selected: Int, onPick: (Int) -> Unit): View {
    val row = LinearLayout(this)
    minutes.forEach { value ->
        val params = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        params.marginEnd = row.dp(8)
        val isSelected = value == selected
        val choice = button(if (isSelected) "\u2713 $value" else "$value") { onPick(value) }
        choice.isSelected = isSelected
        if (!isSelected) choice.outline()
        row.addView(choice, params)
    }
    return row
}

private fun Button.outline() {
    val palette = Palette(context)
    background = rounded(palette.card).apply { setStroke(dp(2), palette.accent) }
    setTextColor(palette.text)
}
