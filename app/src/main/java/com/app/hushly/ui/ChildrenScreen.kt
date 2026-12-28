package com.app.hushly.ui

import android.content.Context
import android.view.View
import com.app.hushly.config.Config
import com.app.hushly.storage.children.ChildRepository
import com.app.hushly.storage.result.StorageResult

/** Lists the children and starts an enrollment. */
internal fun Context.childrenScreen(
    children: ChildRepository,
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
    loaded.value.forEach { child ->
        page.add(
            card("\uD83E\uDDD2", child.name, "See pictures or delete", CHILD_HELP) {
                onOpen(child.name)
            },
        )
    }
    if (loaded.value.isNotEmpty()) page.add(button("Test recognition", onTest))
    if (loaded.value.size < Config.MAX_CHILDREN) {
        val name = field("New child's name")
        page.add(name)
        val scan = button("Scan face") {
            val entered = name.text.toString().trim()
            if (entered.length in 1..Config.MAX_CHILD_NAME_LENGTH) onEnroll(entered)
        }
        page.add(withHelp(scan, "Scan face", SCAN_HELP))
    }
    return page
}

private const val CHILD_HELP = "Shows the pictures kept from this child's scan, and lets " +
    "you delete everything stored about this child."
private const val SCAN_HELP = "Type the name, then hold the phone in front of your child and " +
    "follow the prompts, in good light with nobody else in view. The same name scans again."
