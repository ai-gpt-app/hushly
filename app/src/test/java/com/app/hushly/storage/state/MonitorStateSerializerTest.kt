package com.app.hushly.storage.state

import com.app.hushly.policy.MonitorState
import com.app.hushly.storage.result.StorageResult
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class MonitorStateSerializerTest {

    private fun roundTrip(state: MonitorState) =
        MonitorStateSerializer.deserialize(MonitorStateSerializer.serialize(state))

    @Test
    fun `idle, triggered and paused survive a round trip`() {
        assertEquals(StorageResult.Success(MonitorState.Idle), roundTrip(MonitorState.Idle))
        assertEquals(StorageResult.Success(MonitorState.Triggered), roundTrip(MonitorState.Triggered))
        assertEquals(StorageResult.Success(MonitorState.Paused), roundTrip(MonitorState.Paused))
    }

    @Test
    fun `states that hold times are stored as idle`() {
        assertEquals(StorageResult.Success(MonitorState.Idle), roundTrip(MonitorState.Watching(5L)))
        assertEquals(StorageResult.Success(MonitorState.Idle), roundTrip(MonitorState.Verifying(5L)))
        assertEquals(StorageResult.Success(MonitorState.Idle), roundTrip(MonitorState.Cooldown(5L)))
    }

    @Test
    fun `the bytes match the hand-computed layout`() {
        assertArrayEquals(
            byteArrayOf(0, 0, 0, 1, 0, 0, 0, 0),
            MonitorStateSerializer.serialize(MonitorState.Idle),
        )
        assertArrayEquals(
            byteArrayOf(0, 0, 0, 1, 0, 0, 0, 1),
            MonitorStateSerializer.serialize(MonitorState.Triggered),
        )
        assertArrayEquals(
            byteArrayOf(0, 0, 0, 1, 0, 0, 0, 2),
            MonitorStateSerializer.serialize(MonitorState.Paused),
        )
    }

    @Test
    fun `an unknown state code fails`() {
        val bytes = MonitorStateSerializer.serialize(MonitorState.Idle)
        bytes[7] = 3
        assertEquals(StorageResult.Failure, MonitorStateSerializer.deserialize(bytes))
    }

    @Test
    fun `a negative state code fails`() {
        val bytes = MonitorStateSerializer.serialize(MonitorState.Idle)
        bytes[4] = 0x80.toByte()
        assertEquals(StorageResult.Failure, MonitorStateSerializer.deserialize(bytes))
    }

    @Test
    fun `an unknown format version fails`() {
        val bytes = MonitorStateSerializer.serialize(MonitorState.Triggered)
        bytes[3] = 2
        assertEquals(StorageResult.Failure, MonitorStateSerializer.deserialize(bytes))
    }

    @Test
    fun `truncated bytes fail`() {
        val bytes = MonitorStateSerializer.serialize(MonitorState.Triggered)
        assertEquals(
            StorageResult.Failure,
            MonitorStateSerializer.deserialize(bytes.copyOf(bytes.size - 1)),
        )
    }

    @Test
    fun `extra bytes at the end fail`() {
        val bytes = MonitorStateSerializer.serialize(MonitorState.Triggered) + byteArrayOf(0)
        assertEquals(StorageResult.Failure, MonitorStateSerializer.deserialize(bytes))
    }

    @Test
    fun `an empty input fails`() {
        assertEquals(StorageResult.Failure, MonitorStateSerializer.deserialize(ByteArray(0)))
    }
}