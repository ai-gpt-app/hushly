package com.app.hushly.ui

import android.annotation.SuppressLint
import android.content.Context
import android.text.InputFilter
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import com.app.hushly.config.Config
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

    private var isNew = !pins.isSet()
    private val pin = context.field("4 digit PIN", PIN_TYPE)
    private val repeat = context.field("Repeat PIN", PIN_TYPE)
    private val message = context.label("")

    init {
        orientation = VERTICAL
        build(if (isNew) "Create a parent PIN" else "Parent PIN")
    }

    private fun build(heading: String) {
        removeAllViews()
        pin.text.clear()
        limit(pin, if (isNew) Config.PIN_LENGTH else Config.MAX_OLD_PIN_LENGTH)
        limit(repeat, Config.PIN_LENGTH)
        add(context.title(heading))
        add(pin)
        if (isNew) add(repeat)
        add(message)
        addView(View(context), LayoutParams(0, 0, 1f))
        add(context.button("Continue") { submit() })
    }

    private fun limit(box: EditText, length: Int) {
        box.filters = arrayOf(InputFilter.LengthFilter(length))
    }

    /** A longer PIN from an earlier version must be replaced before going on. */
    private fun onCorrect(length: Int) {
        if (length == Config.PIN_LENGTH) return onUnlocked()
        isNew = true
        message.text = ""
        build("Choose a new 4 digit PIN")
    }

    private fun submit() {
        val entered = pin.text.toString().toCharArray()
        if (isNew) create(entered) else verify(entered)
    }

    private fun create(entered: CharArray) {
        if (!PinFormat.isValid(entered) || pin.text.toString() != repeat.text.toString()) {
            message.text = "The PINs must match and have 4 digits"
        } else if (pins.setPin(entered) is StorageResult.Success) {
            onUnlocked()
        } else {
            message.text = "Could not save the PIN"
        }
    }

    private fun verify(entered: CharArray) {
        val length = entered.size
        when (val result = pins.verify(entered)) {
            PinCheckResult.Correct -> onCorrect(length)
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
