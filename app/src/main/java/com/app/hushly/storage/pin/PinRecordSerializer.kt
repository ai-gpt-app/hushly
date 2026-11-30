package com.app.hushly.storage.pin

import com.app.hushly.config.Config
import com.app.hushly.storage.result.StorageResult
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

/**
 * Turns a [PinRecord] into bytes and back. Layout: format version, salt, hash, failed
 * attempts, lock end time. Every field has a fixed size.
 */
internal object PinRecordSerializer {

    /** Returns the bytes for [record]. */
    fun serialize(record: PinRecord): ByteArray {
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use { output ->
            output.writeInt(Config.PIN_RECORD_FORMAT_VERSION)
            output.write(record.credential.salt)
            output.write(record.credential.hash)
            output.writeInt(record.lockout.failedAttempts)
            output.writeLong(record.lockout.lockedUntilMillis)
        }
        return buffer.toByteArray()
    }

    /** Returns the record stored in [bytes], or Failure if the bytes are not valid. */
    fun deserialize(bytes: ByteArray): StorageResult<PinRecord> = try {
        DataInputStream(ByteArrayInputStream(bytes)).use { readRecord(it) }
    } catch (error: IOException) {
        StorageResult.Failure
    } catch (error: IllegalArgumentException) {
        StorageResult.Failure
    }

    private fun readRecord(input: DataInputStream): StorageResult<PinRecord> {
        if (input.readInt() != Config.PIN_RECORD_FORMAT_VERSION) return StorageResult.Failure
        val salt = readBytes(input, Config.PIN_SALT_BYTES)
        val hash = readBytes(input, Config.PIN_HASH_BYTES)
        val lockout = LockoutState(input.readInt(), input.readLong())
        if (input.available() != 0) return StorageResult.Failure
        return StorageResult.Success(PinRecord(PinCredential(salt, hash), lockout))
    }

    private fun readBytes(input: DataInputStream, size: Int): ByteArray =
        ByteArray(size).also { input.readFully(it) }
}