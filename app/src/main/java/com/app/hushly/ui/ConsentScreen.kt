package com.app.hushly.ui

import android.content.Context
import android.graphics.Typeface
import android.view.View
import android.widget.CheckBox

private val POINTS = listOf(
    "What Hushly is" to "A screen time app for your child. When your enrolled child has used " +
        "the phone past your limit, the screen appears to be broken.",
    "The broken screen is not real" to "It is a picture drawn over your apps. Your phone and " +
        "data are not harmed. It blocks touches and may vibrate and pause sound.",
    "How you remove it" to "Tap the four corners clockwise, starting top left, within 5 " +
        "seconds. Restarting the phone also clears it.",
    "Emergency calls" to "An emergency call button stays on the broken screen. It opens " +
        "the dialer, and the screen returns after the call.",
    "Camera" to "After your time limit, the front camera checks whether your child is using " +
        "the phone. A notification shows while monitoring is on.",
    "Children's faces" to "Scanning stores small pictures and face numbers, encrypted on " +
        "this phone only. Nothing is uploaded. You can delete them at any time.",
    "Recognition can be wrong" to "It may miss your child, or mistake someone who looks " +
        "alike. Try Test recognition before turning monitoring on.",
    "Accessibility service" to "Used only to show the broken screen over everything and to " +
        "close the notification shade. It does not read or record your screen.",
    "Your controls" to "A parent PIN protects these settings. You can change the times, " +
        "pause from the notification, turn monitoring off or uninstall the app.",
)

/** Says plainly what the app does, and asks the parent to agree before anything is used. */
internal fun Context.consentScreen(onAgree: () -> Unit, onDecline: () -> Unit): View {
    val page = column()
    val palette = Palette(this)
    page.add(title("Before you start"))
    page.add(label("Please read what Hushly will do on this phone.", 17f))
    POINTS.forEach { (heading, detail) ->
        val card = column()
        card.background = card.rounded(palette.card).apply {
            setStroke(card.dp(2), palette.accent)
        }
        card.setPadding(card.dp(18), card.dp(14), card.dp(18), card.dp(14))
        card.addView(label(heading, 18f).apply {
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(palette.accent)
        })
        card.addView(label(detail, 15f))
        page.add(card)
    }
    val check = CheckBox(this)
    check.text = "I am the parent or guardian. I have read and agree to all of the above."
    check.setTextColor(palette.text)
    page.add(check)
    val agree = button("Agree and continue", onAgree)
    agree.isEnabled = false
    agree.alpha = 0.4f
    check.setOnCheckedChangeListener { _, isChecked ->
        agree.isEnabled = isChecked
        agree.alpha = if (isChecked) 1f else 0.4f
    }
    page.add(agree)
    page.add(button("Not now", onDecline))
    return page
}
