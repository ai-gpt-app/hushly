package com.app.hushly.storage.pin

/** Everything stored about the PIN: its salted hash and the current lockout. */
internal data class PinRecord(val credential: PinCredential, val lockout: LockoutState)