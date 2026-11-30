package com.app.hushly.storage.pin

import com.app.hushly.config.Config
import com.app.hushly.logger.Logger
import com.app.hushly.storage.blob.BlobStorage
import com.app.hushly.storage.crypto.BlobCipher
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.andThen
import java.security.SecureRandom

/**
 * Stores the PIN record as one encrypted file. Every wrong PIN is saved before the answer is
 * given, so a child cannot avoid being counted. If saving fails, the answer is Unavailable.
 */
internal class EncryptedPinRepository(
    private val blobs: BlobStorage,
    private val cipher: BlobCipher,
    private val hasher: Pbkdf2PinHasher,
    private val policy: PinAttemptPolicy,
    private val random: SecureRandom,
    private val logger: Logger,
) : PinRepository {

    override fun isSet(): Boolean = blobs.read(Config.PIN_FILE_NAME) != StorageResult.NotFound

    override fun setPin(pin: CharArray): StorageResult<Unit> {
        try {
            require(PinFormat.isValid(pin)) { "PIN must be 4 to 12 digits" }
            return storeNewPin(pin)
        } finally {
            pin.fill(WIPE)
        }
    }

    override fun verify(pin: CharArray): PinCheckResult = try {
        when (val loaded = loadRecord()) {
            StorageResult.NotFound -> PinCheckResult.NotSet
            StorageResult.Failure -> PinCheckResult.Unavailable
            is StorageResult.Success -> check(pin, loaded.value)
        }
    } finally {
        pin.fill(WIPE)
    }

    private fun storeNewPin(pin: CharArray): StorageResult<Unit> {
        val salt = ByteArray(Config.PIN_SALT_BYTES).also { random.nextBytes(it) }
        return hasher.hash(pin, salt).andThen { hash ->
            save(PinRecord(PinCredential(salt, hash), LockoutState.NONE))
        }
    }

    private fun check(pin: CharArray, record: PinRecord): PinCheckResult {
        val remaining = policy.remainingLockMillis(record.lockout)
        if (remaining > 0L) return PinCheckResult.LockedOut(remaining)
        return when (val matched = hasher.matches(pin, record.credential)) {
            is StorageResult.Success -> if (matched.value) accept(record) else reject(record)
            else -> PinCheckResult.Unavailable
        }
    }

    private fun accept(record: PinRecord): PinCheckResult {
        if (record.lockout != LockoutState.NONE) {
            val cleared = save(PinRecord(record.credential, LockoutState.NONE))
            if (cleared == StorageResult.Failure) logger.debug(TAG, RESET_FAILED_MESSAGE)
        }
        return PinCheckResult.Correct
    }

    private fun reject(record: PinRecord): PinCheckResult {
        val updated = policy.afterWrongPin(record.lockout)
        val saved = save(PinRecord(record.credential, updated))
        if (saved !is StorageResult.Success) return PinCheckResult.Unavailable
        val remaining = policy.remainingLockMillis(updated)
        return if (remaining > 0L) {
            PinCheckResult.LockedOut(remaining)
        } else {
            PinCheckResult.Wrong(policy.attemptsLeft(updated))
        }
    }

    private fun loadRecord(): StorageResult<PinRecord> =
        blobs.read(Config.PIN_FILE_NAME)
            .andThen { sealed -> cipher.decrypt(sealed) }
            .andThen { plain -> parse(plain) }

    private fun parse(plain: ByteArray): StorageResult<PinRecord> {
        val result = PinRecordSerializer.deserialize(plain)
        if (result == StorageResult.Failure) logger.debug(TAG, UNREADABLE_MESSAGE)
        return result
    }

    private fun save(record: PinRecord): StorageResult<Unit> =
        cipher.encrypt(PinRecordSerializer.serialize(record))
            .andThen { sealed -> blobs.write(Config.PIN_FILE_NAME, sealed) }

    private companion object {
        const val TAG = "PinRepository"

        /** Fixed texts, so no PIN data can ever end up in the log. */
        const val UNREADABLE_MESSAGE = "Stored PIN record is unreadable"
        const val RESET_FAILED_MESSAGE = "Failure count could not be reset"

        const val WIPE = '\u0000'
    }
}