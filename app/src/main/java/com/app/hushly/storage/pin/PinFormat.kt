package com.app.hushly.storage.pin

import com.app.hushly.config.Config

/** The rule for what counts as a valid PIN. */
internal object PinFormat {

    /** Returns true if [pin] is 4 to 12 characters long and every character is 0 to 9. */
    fun isValid(pin: CharArray): Boolean =
        pin.size in Config.MIN_PIN_LENGTH..Config.MAX_PIN_LENGTH && pin.all { it in '0'..'9' }
}