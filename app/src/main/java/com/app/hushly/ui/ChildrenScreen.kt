package com.app.hushly.ui

import android.content.Context
import android.graphics.BitmapFactory
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import com.app.hushly.config.Config
import com.app.hushly.storage.children.ChildRepository
import com.app.hushly.storage.result.StorageResult

/** Lists the children and starts an enrollment. */
internal fun Context.childrenScreen(
    children: ChildRepository,
    pictureOf: (String) -> ByteArray?,
    onEnroll: (String) -> Unit,
    onOpen: (String) -> Unit,
    onDeleteAll: () -> Unit,
    onTest: () -> Unit,
): View {
    val page = column()
    page.add(title("Children"))
    val loaded = children.load() as? StorageResult.Success
    if (loaded == null) {
        page.add(label("Face data cannot be read"))
        page.add(button("Delete all face data", onDeleteAll))
        return page
    }
    page.add(childGrid(loaded.value.map { it.name }, pictureOf, onOpen))
    if (loaded.value.size < Config.MAX_CHILDREN) {
        val name = field("New child's name")
        page.add(name)
        val scan = button("Scan face") {
            val entered = name.text.toString().trim()
            if (entered.length in 1..Config.MAX_CHILD_NAME_LENGTH) onEnroll(entered)
        }
        page.add(withHelp(scan, "Scan face", SCAN_HELP))
    }
    if (loaded.value.isNotEmpty()) page.add(button("Test recognition", onTest))
    return page
}

private const val COLUMNS = 2
private const val PILE_MARGIN_DP = 10
private const val BACK_TILT = -6f
private const val MIDDLE_TILT = 4f

/** One tile per child: the first picture of the scan with the name below. */
private fun Context.childGrid(
    names: List<String>,
    pictureOf: (String) -> ByteArray?,
    onOpen: (String) -> Unit,
): View {
    val grid = GridLayout(this).apply { columnCount = COLUMNS }
    val width = (resources.displayMetrics.widthPixels - grid.dp(48)) / COLUMNS
    names.forEach { name ->
        val tile = tile(name, pictureOf(name), width) { onOpen(name) }
        grid.addView(tile, width, GridLayout.LayoutParams.WRAP_CONTENT)
    }
    return grid
}

/** [front] on top of two tilted sheets, like the first page of a pile. */
private fun Context.stacked(front: View, side: Int): View {
    val pile = FrameLayout(this)
    val page = side - pile.dp(PILE_MARGIN_DP * 2)
    listOf(BACK_TILT, MIDDLE_TILT).forEach { tilt ->
        val sheet = View(this)
        sheet.background = sheet.rounded(Palette(this).card).apply {
            setStroke(sheet.dp(1), Palette(this@stacked).muted)
        }
        sheet.rotation = tilt
        pile.addView(sheet, FrameLayout.LayoutParams(page, page, Gravity.CENTER))
    }
    front.elevation = front.dp(3).toFloat()
    pile.addView(front, FrameLayout.LayoutParams(page, page, Gravity.CENTER))
    pile.layoutParams = LinearLayout.LayoutParams(side, side)
    return pile
}

private fun Context.tile(name: String, bytes: ByteArray?, width: Int, onTap: () -> Unit): View {
    val tile = column()
    tile.setPadding(tile.dp(6), tile.dp(6), tile.dp(6), tile.dp(6))
    val picture = ImageView(this)
    picture.scaleType = ImageView.ScaleType.CENTER_CROP
    picture.background = picture.rounded(Palette(this).card)
    picture.clipToOutline = true
    bytes?.let { picture.setImageBitmap(BitmapFactory.decodeByteArray(it, 0, it.size)) }
    tile.addView(stacked(picture, width - tile.dp(12)))
    val caption = label(name, 18f)
    caption.gravity = Gravity.CENTER_HORIZONTAL
    tile.addView(caption)
    tile.contentDescription = "Open $name"
    tile.setOnClickListener { onTap() }
    return tile
}

private const val SCAN_HELP = "Type the name, then hold the phone in front of your child and " +
    "follow the prompts, in good light with nobody else in view. The same name scans again."
