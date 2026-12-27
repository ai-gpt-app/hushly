package com.app.hushly.ui

import android.annotation.SuppressLint
import android.content.Context
import android.text.InputType
import android.view.View
import android.widget.LinearLayout
import com.app.hushly.storage.pin.PinCheckResult
import com.app.hushly.storage.pin.PinFormat
import com.app.hushly.storage.pin.PinRepository
import com.app.hushly.storage.result.StorageResult

/** Creates the parent PIN on first use, and asks for it afterwards. */
@SuppressLint("ViewConstructor", "SetTextI18n")
internal class PinPanel(
    context: Context,
    private val pins: PinRepository,
    private val onUnlocked: () -> Unit,
) : LinearLayout(context) {

    private val isNew = !pins.isSet()
    private val pin = context.field("PIN, 4 to 12 digits", PIN_TYPE)
    private val repeat = context.field("Repeat PIN", PIN_TYPE)
    private val message = context.label("")

    init {
        orientation = VERTICAL
        add(context.title(if (isNew) "Create a parent PIN" else "Parent PIN"))
        add(pin)
        if (isNew) add(repeat)
        add(message)
        addView(View(context), LayoutParams(0, 0, 1f))
        add(context.button("Continue") { submit() })
    }

    private fun submit() {
        val entered = pin.text.toString().toCharArray()
        if (isNew) create(entered) else verify(entered)
    }

    private fun create(entered: CharArray) {
        if (!PinFormat.isValid(entered) || pin.text.toString() != repeat.text.toString()) {
            message.text = "The PINs must match and have 4 to 12 digits"
        } else if (pins.setPin(entered) is StorageResult.Success) {
            onUnlocked()
        } else {
            message.text = "Could not save the PIN"
        }
    }

    private fun verify(entered: CharArray) {
        when (val result = pins.verify(entered)) {
            PinCheckResult.Correct -> onUnlocked()
            is PinCheckResult.Wrong -> message.text = "Wrong PIN"
            is PinCheckResult.LockedOut ->
                message.text = "Locked. Wait ${result.remainingMillis / 1_000 + 1} seconds"
            PinCheckResult.NotSet, PinCheckResult.Unavailable ->
                message.text = "The PIN cannot be read. Reinstall the app."
        }
    }

    private companion object {
        const val PIN_TYPE = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
    }
}
