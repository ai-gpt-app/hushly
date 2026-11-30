package com.app.hushly.storage.settings

import com.app.hushly.config.Config
import com.app.hushly.policy.PolicySettings
import com.app.hushly.storage.result.StorageResult
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

/** Turns [PolicySettings] into bytes and back. Layout: format version, limit, cooldown. */
internal object SettingsSerializer {

    /** Returns the bytes for [settings]. */
    fun serialize(settings: PolicySettings): ByteArray {
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use { output ->
            output.writeInt(Config.SETTINGS_FORMAT_VERSION)
            output.writeInt(settings.childLimitMinutes)
            output.writeInt(settings.cooldownMinutes)
        }
        return buffer.toByteArray()
    }

    /** Returns the settings stored in [bytes], or Failure if the bytes are not valid. */
    fun deserialize(bytes: ByteArray): StorageResult<PolicySettings> = try {
        DataInputStream(ByteArrayInputStream(bytes)).use { readSettings(it) }
    } catch (error: IOException) {
        StorageResult.Failure
    } catch (error: IllegalArgumentException) {
        StorageResult.Failure
    }

    private fun readSettings(input: DataInputStream): StorageResult<PolicySettings> {
        if (input.readInt() != Config.SETTINGS_FORMAT_VERSION) return StorageResult.Failure
        val settings = PolicySettings(input.readInt(), input.readInt())
        if (input.available() != 0) return StorageResult.Failure
        return StorageResult.Success(settings)
    }
}