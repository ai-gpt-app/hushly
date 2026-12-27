package com.app.hushly.ui

import android.app.AlertDialog
import android.content.Context
import android.graphics.BitmapFactory
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView

private const val COLUMNS = 3

/** The pictures kept from one child's scan, and the button that deletes the child. */
internal fun Context.picturesScreen(
    name: String,
    pictures: List<ByteArray>,
    onDelete: () -> Unit,
): View {
    val page = column()
    page.add(title(name))
    val note = if (pictures.isEmpty()) "No pictures. Scan this name again to add them." else
        "${pictures.size} pictures from the scan"
    page.add(label(note))
    val grid = GridLayout(this).apply { columnCount = COLUMNS }
    val cell = (resources.displayMetrics.widthPixels - page.dp(48)) / COLUMNS
    pictures.forEach { grid.addView(picture(it), cell, cell * 4 / 3) }
    page.add(grid)
    page.add(button("Delete $name") { confirmDelete(name, onDelete) })
    return page
}

private fun Context.picture(bytes: ByteArray): View = ImageView(this).apply {
    setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
    setPadding(dp(3), dp(3), dp(3), dp(3))
}

private fun Context.confirmDelete(name: String, onDelete: () -> Unit) {
    AlertDialog.Builder(this)
        .setMessage("Delete the face data and pictures of $name?")
        .setPositiveButton("Delete") { _, _ -> onDelete() }
        .setNegativeButton("Keep", null)
        .show()
}
