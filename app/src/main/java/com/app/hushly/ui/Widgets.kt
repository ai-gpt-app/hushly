package com.app.hushly.ui

import android.app.AlertDialog
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

/** The colours of the parent screens, for light and dark mode. */
internal class Palette(context: Context) {
    private val isNight = context.resources.configuration.uiMode and
        Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
    val text = if (isNight) Color.WHITE else 0xFF1D1B33.toInt()
    val page = if (isNight) 0xFF12111C.toInt() else 0xFFF5F4FB.toInt()
    val card = if (isNight) 0xFF1F1D2E.toInt() else Color.WHITE
    val muted = if (isNight) 0xFFB4B1CC.toInt() else 0xFF6B6885.toInt()
    val accent = 0xFF5B4BDB.toInt()
    val accentEnd = 0xFF8E5CF0.toInt()
}

internal fun View.rounded(colour: Int): GradientDrawable = GradientDrawable().apply {
    setColor(colour)
    cornerRadius = dp(24).toFloat()
}

internal fun Context.column(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
}

private fun LinearLayout.spaced() = LinearLayout.LayoutParams(
    LinearLayout.LayoutParams.MATCH_PARENT,
    LinearLayout.LayoutParams.WRAP_CONTENT,
).apply { topMargin = dp(12) }

/** Adds [child] below the others with a gap. */
internal fun LinearLayout.add(child: View) = addView(child, spaced())

internal fun Context.label(content: String, size: Float = 16f): TextView = TextView(this).apply {
    text = content
    textSize = size
    setTextColor(Palette(context).text)
}

internal fun Context.title(content: String): TextView = label(content, 28f).apply {
    typeface = Typeface.DEFAULT_BOLD
}

/** A round "!" button that explains an option. */
internal fun Context.help(topic: String, explanation: String): View = label("!", 18f).apply {
    gravity = Gravity.CENTER
    typeface = Typeface.DEFAULT_BOLD
    setTextColor(Palette(context).accent)
    background = GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setStroke(dp(2), Palette(context).accent)
    }
    contentDescription = "About $topic"
    setOnClickListener {
        AlertDialog.Builder(context)
            .setTitle(topic)
            .setMessage(explanation)
            .setPositiveButton("Got it", null)
            .show()
    }
}

/** [content] with its help button at the right. */
internal fun Context.withHelp(content: View, topic: String, explanation: String): View {
    val row = LinearLayout(this)
    row.gravity = Gravity.CENTER_VERTICAL
    val stretch = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
    row.addView(content, stretch)
    val size = row.dp(32)
    val params = LinearLayout.LayoutParams(size, size)
    params.marginStart = row.dp(12)
    row.addView(help(topic, explanation), params)
    return row
}

/** A large tappable card with an icon, a heading, a line of detail and help. */
internal fun Context.card(
    icon: String,
    heading: String,
    detail: String,
    explanation: String,
    action: () -> Unit,
): View {
    val texts = column()
    texts.addView(label(heading, 19f).apply { typeface = Typeface.DEFAULT_BOLD })
    texts.addView(label(detail, 14f).apply { setTextColor(Palette(context).muted) })
    val row = LinearLayout(this)
    row.gravity = Gravity.CENTER_VERTICAL
    row.addView(label(icon, 28f).apply { setPadding(0, 0, dp(16), 0) })
    row.addView(texts)
    val card = withHelp(row, heading, explanation)
    val palette = Palette(this)
    card.setPadding(card.dp(20), card.dp(20), card.dp(20), card.dp(20))
    card.background = RippleDrawable(
        ColorStateList.valueOf(palette.muted),
        card.rounded(palette.card),
        null,
    )
    card.elevation = card.dp(2).toFloat()
    card.setOnClickListener { action() }
    return card
}

internal fun Context.button(content: String, action: () -> Unit): Button = Button(this).apply {
    text = content
    isAllCaps = false
    textSize = 17f
    setTextColor(Color.WHITE)
    background = rounded(Palette(context).accent)
    minHeight = dp(52)
    stateListAnimator = null
    setOnClickListener { action() }
}

internal fun Context.field(hintText: String, type: Int = InputType.TYPE_CLASS_TEXT): EditText =
    EditText(this).apply {
        hint = hintText
        inputType = type
        minHeight = dp(52)
    }
