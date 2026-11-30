package com.app.hushly.storage.settings

import com.app.hushly.policy.PolicySettings
import com.app.hushly.storage.result.StorageResult
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class SettingsSerializerTest {

    private val settings = PolicySettings(5, 10)

    @Test
    fun `settings survive a round trip`() {
        val bytes = SettingsSerializer.serialize(PolicySettings(7, 15))
        assertEquals(
            StorageResult.Success(PolicySettings(7, 15)),
            SettingsSerializer.deserialize(bytes),
        )
    }

    @Test
    fun `the bytes match the hand-computed layout`() {
        val expected = byteArrayOf(0, 0, 0, 1, 0, 0, 0, 5, 0, 0, 0, 10)
        assertArrayEquals(expected, SettingsSerializer.serialize(settings))
    }

    @Test
    fun `a very large limit survives a round trip`() {
        val large = PolicySettings(Int.MAX_VALUE, 0)
        val bytes = SettingsSerializer.serialize(large)
        assertEquals(StorageResult.Success(large), SettingsSerializer.deserialize(bytes))
    }

    @Test
    fun `truncated bytes fail`() {
        val bytes = SettingsSerializer.serialize(settings)
        assertEquals(
            StorageResult.Failure,
            SettingsSerializer.deserialize(bytes.copyOf(bytes.size - 1)),
        )
    }

    @Test
    fun `extra bytes at the end fail`() {
        val bytes = SettingsSerializer.serialize(settings) + byteArrayOf(0)
        assertEquals(StorageResult.Failure, SettingsSerializer.deserialize(bytes))
    }

    @Test
    fun `an empty input fails`() {
        assertEquals(StorageResult.Failure, SettingsSerializer.deserialize(ByteArray(0)))
    }

    @Test
    fun `an unknown format version fails`() {
        val bytes = SettingsSerializer.serialize(settings)
        bytes[3] = 2
        assertEquals(StorageResult.Failure, SettingsSerializer.deserialize(bytes))
    }

    @Test
    fun `a limit below the minimum fails`() {
        val bytes = SettingsSerializer.serialize(settings)
        bytes[7] = 0
        assertEquals(StorageResult.Failure, SettingsSerializer.deserialize(bytes))
    }

    @Test
    fun `a negative cooldown fails`() {
        val bytes = SettingsSerializer.serialize(settings)
        bytes[8] = 0x80.toByte()
        assertEquals(StorageResult.Failure, SettingsSerializer.deserialize(bytes))
    }
}