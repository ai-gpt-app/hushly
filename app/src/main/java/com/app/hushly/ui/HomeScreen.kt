package com.app.hushly.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import com.app.hushly.AppContainer
import com.app.hushly.R
import com.app.hushly.config.Config
import com.app.hushly.policy.MonitorState
import com.app.hushly.storage.result.StorageResult

/** The first screen: whether monitoring runs, and one card for each job. */
internal fun Context.homeScreen(
    container: AppContainer,
    onToggle: () -> Unit,
    onOpen: (Page) -> Unit,
): View {
    val page = column()
    page.add(title("Hushly"))
    page.add(statusCard(container, onToggle))
    val loaded = container.children.load() as? StorageResult.Success
    val names = loaded?.value?.joinToString { it.name }.orEmpty()
    val rules = container.settings.current()
    val detail = names.ifEmpty { "Add your child" }
    page.add(
        card(R.drawable.ic_children, "Children", detail, CHILDREN_HELP) {
            onOpen(Page.Children)
        },
    )
    val times = "Check after ${rules.childLimitMinutes} min, break ${rules.cooldownMinutes} min"
    page.add(card(R.drawable.ic_time, "Time rules", times, TIME_HELP) { onOpen(Page.Time) })
    page.add(
        card(R.drawable.ic_screens, "Broken screens", "Preview all looks", GALLERY_HELP) {
            onOpen(Page.Gallery)
        },
    )
    return page
}

/** The coloured card at the top with the status and the on and off button. */
private fun Context.statusCard(container: AppContainer, onToggle: () -> Unit): View {
    val card = column()
    val palette = Palette(this)
    card.background = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(NIGHT_TOP, NIGHT_BOTTOM),
    ).apply { cornerRadius = card.dp(28).toFloat() }
    card.setPadding(card.dp(24), card.dp(24), card.dp(24), card.dp(24))
    val status = label(statusText(container), 22f)
    status.setTextColor(Color.WHITE)
    status.gravity = Gravity.CENTER_HORIZONTAL
    val orb = OrbView(this, container.monitoring.isWanted)
    val wide = LinearLayout.LayoutParams.MATCH_PARENT
    card.addView(orb, LinearLayout.LayoutParams(wide, card.dp(140)))
    card.add(status)
    val isOn = container.monitoring.isWanted
    val toggle = button(if (isOn) "Turn off monitoring" else "Turn on monitoring", onToggle)
    toggle.background = toggle.rounded(Color.WHITE)
    toggle.setTextColor(NIGHT_TOP)
    card.add(withHelp(toggle, "Monitoring", MONITORING_HELP).also { it.tintHelp() })
    return card
}

/** Makes the help button readable on the coloured card. */
private fun View.tintHelp() {
    val mark = (this as ViewGroup).getChildAt(1) as TextView
    mark.setTextColor(Color.WHITE)
    (mark.background as GradientDrawable).setStroke(dp(2), Color.WHITE)
}

private const val NIGHT_TOP = 0xFF17183A.toInt()
private const val NIGHT_BOTTOM = 0xFF3B2A6B.toInt()

private const val MONITORING_HELP = "While on, Hushly counts how long the phone is unlocked. " +
    "After your limit, the front camera looks for your child for up to 2 minutes. If your " +
    "child is seen, the broken screen appears. You can pause from the notification."
private const val CHILDREN_HELP = "Add each child by scanning their face. The scan keeps " +
    "small pictures and face numbers, encrypted on this phone only."
private const val TIME_HELP = "Choose how long the phone may be used before the check, and " +
    "how long the break is after you clear the broken screen."
private const val GALLERY_HELP = "The looks your child may see. One is picked at random. " +
    "To clear it, tap the four corners clockwise, starting top left, within 5 seconds."

private fun statusText(container: AppContainer): String {
    if (!container.monitoring.isWanted) return "Monitoring is off"
    return when (val state = container.monitorState()) {
        MonitorState.Paused -> "Paused. Resume from the notification."
        is MonitorState.Cooldown -> {
            val left = (state.endsAtMillis - container.nowMillis()).coerceAtLeast(0L)
            "On a break. Counting restarts in ${left / Config.MILLIS_PER_MINUTE + 1} min."
        }
        else -> "Monitoring is on"
    }
}
