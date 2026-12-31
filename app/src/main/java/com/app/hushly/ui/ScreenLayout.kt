package com.app.hushly.ui

import android.app.Activity
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.widget.ScrollView

private const val MARGIN_DP = 24

internal fun View.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

/** Keeps the content of this view clear of the system bars, the camera cutout and the keyboard. */
internal fun View.keepClearOfSystemBars() {
    setOnApplyWindowInsetsListener { view, insets ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val types = WindowInsets.Type.systemBars() or
                WindowInsets.Type.displayCutout() or
                WindowInsets.Type.ime()
            val edges = insets.getInsets(types)
            view.setPadding(edges.left, edges.top, edges.right, edges.bottom)
        } else {
            padForOlderAndroid(view, insets)
        }
        insets
    }
}

@Suppress("DEPRECATION")
private fun padForOlderAndroid(view: View, insets: WindowInsets) {
    view.setPadding(
        insets.systemWindowInsetLeft,
        insets.systemWindowInsetTop,
        insets.systemWindowInsetRight,
        insets.systemWindowInsetBottom,
    )
}

/** Shows [content] with margins, scrolling when it does not fit. */
internal fun Activity.showScreen(content: View) {
    val margin = content.dp(MARGIN_DP)
    content.setPadding(margin, margin, margin, margin)
    val scroll = ScrollView(this)
    scroll.isFillViewport = true
    scroll.addView(content)
    scroll.background = GlowBackground(Palette(this).page)
    scroll.keepClearOfSystemBars()
    setContentView(scroll)
    (content as? ViewGroup)?.riseIn()
}
