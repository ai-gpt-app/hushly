package com.app.hushly.storage.pin

import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.successValue
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class PinRecordSerializerTest {

    private val record = PinRecord(
        PinCredential(ByteArray(16) { it.toByte() }, ByteArray(32) { (it + 50).toByte() }),
        LockoutState(7, 123_456L),
    )

    @Test
    fun `a record survives a round trip`() {
        val loaded = PinRecordSerializer.deserialize(PinRecordSerializer.serialize(record))
            .successValue()
        assertArrayEquals(record.credential.salt, loaded.credential.salt)
        assertArrayEquals(record.credential.hash, loaded.credential.hash)
        assertEquals(LockoutState(7, 123_456L), loaded.lockout)
    }

    @Test
    fun `the byte length is version plus salt plus hash plus counter plus lock end`() {
        assertEquals(4 + 16 + 32 + 4 + 8, PinRecordSerializer.serialize(record).size)
    }

    @Test
    fun `truncated bytes fail`() {
        val bytes = PinRecordSerializer.serialize(record)
        assertEquals(
            StorageResult.Failure,
            PinRecordSerializer.deserialize(bytes.copyOf(bytes.size - 1)),
        )
    }

    @Test
    fun `extra bytes at the end fail`() {
        val bytes = PinRecordSerializer.serialize(record) + byteArrayOf(0)
        assertEquals(StorageResult.Failure, PinRecordSerializer.deserialize(bytes))
    }

    @Test
    fun `an empty input fails`() {
        assertEquals(StorageResult.Failure, PinRecordSerializer.deserialize(ByteArray(0)))
    }

    @Test
    fun `an unknown format version fails`() {
        val bytes = PinRecordSerializer.serialize(record)
        bytes[3] = 2
        assertEquals(StorageResult.Failure, PinRecordSerializer.deserialize(bytes))
    }

    @Test
    fun `a negative failure counter fails`() {
        val bytes = PinRecordSerializer.serialize(record)
        bytes[52] = 0x80.toByte()
        assertEquals(StorageResult.Failure, PinRecordSerializer.deserialize(bytes))
    }
}