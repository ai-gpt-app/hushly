package com.app.hushly.ui

import android.app.Dialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import com.app.hushly.config.Config
import com.app.hushly.overlay.BrokenLook
import com.app.hushly.overlay.BrokenStyle
import com.app.hushly.overlay.DamagePainter

private const val PREVIEW_WIDTH = 270
private const val PREVIEW_HEIGHT = 540
private const val WIDE_DP = 600

/** Every broken screen. Tapping one shows it large. The real damage is placed at random. */
internal fun Context.galleryScreen(): View {
    val page = column()
    page.add(title("Broken screens"))
    page.add(label("Tap a picture to see it large. Tap again to close."))
    val screen = resources.displayMetrics
    val columns = if (screen.widthPixels / screen.density >= WIDE_DP) 4 else 2
    val grid = GridLayout(this).apply { columnCount = columns }
    val margins = page.dp(48)
    val cell = (screen.widthPixels - margins) / columns
    BrokenStyle.entries.forEach { style ->
        repeat(Config.VARIANTS_PER_STYLE) { variant ->
            val picture = preview(BrokenLook(style, variant, style.ordinal * 100 + variant))
            grid.addView(thumbnail(picture), cell, cell * 2)
        }
    }
    page.add(grid)
    return page
}

private fun preview(look: BrokenLook): Bitmap {
    val bitmap = Bitmap.createBitmap(PREVIEW_WIDTH, PREVIEW_HEIGHT, Bitmap.Config.ARGB_8888)
    DamagePainter(look).paint(Canvas(bitmap), 1f)
    return bitmap
}

private fun Context.thumbnail(picture: Bitmap): View = ImageView(this).apply {
    setImageBitmap(picture)
    setPadding(dp(4), dp(4), dp(4), dp(4))
    setOnClickListener { enlarge(picture) }
}

private fun Context.enlarge(picture: Bitmap) {
    val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
    val view = ImageView(this)
    view.setImageBitmap(picture)
    view.scaleType = ImageView.ScaleType.FIT_XY
    view.setOnClickListener { dialog.dismiss() }
    dialog.setContentView(view)
    dialog.show()
}
