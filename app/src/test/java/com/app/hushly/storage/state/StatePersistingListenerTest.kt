package com.app.hushly.storage.state

import com.app.hushly.clock.FakeClock
import com.app.hushly.logger.RecordingLogger
import com.app.hushly.matching.ConsecutiveMatchTracker
import com.app.hushly.matching.MatchResult
import com.app.hushly.policy.FakePolicySettingsSource
import com.app.hushly.policy.MonitorEvent
import com.app.hushly.policy.MonitorState
import com.app.hushly.policy.MonitorStateMachine
import com.app.hushly.policy.PolicySettings
import com.app.hushly.storage.blob.FakeBlobStorage
import com.app.hushly.storage.crypto.AesGcmBlobCipher
import com.app.hushly.storage.crypto.FakeSecretKeyProvider
import com.app.hushly.storage.crypto.testKey
import com.app.hushly.storage.result.StorageResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatePersistingListenerTest {

    private val logger = RecordingLogger()

    @Test
    fun `every state change is passed to the store in order`() {
        val store = FakeMonitorStateStore()
        val listener = StatePersistingListener(store, logger)
        listener.onStateChanged(MonitorState.Watching(0L))
        listener.onStateChanged(MonitorState.Triggered)
        assertEquals(listOf(MonitorState.Watching(0L), MonitorState.Triggered), store.remembered)
    }

    @Test
    fun `a successful save logs nothing`() {
        StatePersistingListener(FakeMonitorStateStore(), logger).onStateChanged(MonitorState.Paused)
        assertTrue(logger.debugMessages.isEmpty())
    }

    @Test
    fun `a failed save logs only a fixed message and does not throw`() {
        val store = FakeMonitorStateStore(StorageResult.Failure)
        StatePersistingListener(store, logger).onStateChanged(MonitorState.Paused)
        assertEquals(listOf("Monitor state could not be saved"), logger.debugMessages)
    }

    @Test
    fun `a triggered monitor is restored after a restart and a dismissed one is not`() {
        val store = EncryptedMonitorStateStore(
            FakeBlobStorage(),
            AesGcmBlobCipher(FakeSecretKeyProvider(testKey(1)), RecordingLogger()),
            logger,
        )
        val clock = FakeClock()
        val machine = MonitorStateMachine(
            clock,
            FakePolicySettingsSource(PolicySettings(5, 10)),
            ConsecutiveMatchTracker(),
            StatePersistingListener(store, logger),
            MonitorState.Idle,
            false,
        )
        machine.onEvent(MonitorEvent.ScreenTurnedOn)
        clock.advanceMinutes(5)
        machine.onEvent(MonitorEvent.Tick)
        repeat(5) { machine.onEvent(MonitorEvent.FrameChecked(MatchResult.Child)) }
        assertEquals(MonitorState.Triggered, store.restore())
        machine.onEvent(MonitorEvent.ParentDismissedOverlay)
        assertEquals(MonitorState.Idle, store.restore())
    }
}