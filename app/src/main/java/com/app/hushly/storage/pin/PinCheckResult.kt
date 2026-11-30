package com.app.hushly.storage.pin

/** Outcome of checking a PIN. The UI decides what to show for each case. */
internal sealed interface PinCheckResult {

    /** The PIN is right. */
    data object Correct : PinCheckResult

    /** The PIN is wrong. [attemptsLeft] more wrong tries are allowed before a lockout. */
    data class Wrong(val attemptsLeft: Int) : PinCheckResult

    /** Too many wrong tries. No PIN is accepted for [remainingMillis] more milliseconds. */
    data class LockedOut(val remainingMillis: Long) : PinCheckResult

    /** No PIN has been set yet. */
    data object NotSet : PinCheckResult

    /** The stored PIN cannot be read or updated. Nothing is accepted. */
    data object Unavailable : PinCheckResult
}