package com.app.hushly.monitoring

import com.app.hushly.camera.CameraError
import com.app.hushly.clock.FakeClock
import com.app.hushly.detection.cameraFrame
import com.app.hushly.matching.ConsecutiveMatchTracker
import com.app.hushly.matching.MatchResult
import com.app.hushly.policy.FakePolicySettingsSource
import com.app.hushly.policy.MonitorEvent
import com.app.hushly.policy.MonitorState
import com.app.hushly.policy.MonitorStateMachine
import com.app.hushly.policy.NoOpMonitorStateListener
import com.app.hushly.policy.PolicySettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MonitorControllerTest {

    private val clock = FakeClock()
    private val camera = RecordingFrameSource()
    private val scheduler = FakeScheduler()
    private val overlay = RecordingOverlay()
    private var result: MatchResult = MatchResult.Child
    private var report: CheckReport = CheckReport.None
    private val machine = MonitorStateMachine(
        clock,
        FakePolicySettingsSource(PolicySettings(1, 1)),
        ConsecutiveMatchTracker(),
        NoOpMonitorStateListener,
        MonitorState.Idle,
        false,
    )
    private val controller = MonitorController(
        machine,
        camera,
        { result },
        scheduler,
        overlay,
        clock,
        { it.run() },
        { _, latest -> report = latest },
    )

    private fun reachLimit() {
        controller.onEvent(MonitorEvent.ScreenTurnedOn)
        clock.advanceMinutes(1)
        scheduler.task?.invoke()
    }

    private fun sendFrames(count: Int) {
        repeat(count) { camera.listener?.onFrame(cameraFrame()) }
    }

    @Test
    fun `the camera stays off until the limit`() {
        controller.onEvent(MonitorEvent.ScreenTurnedOn)
        assertNull(camera.listener)
        assertEquals(60_000L, scheduler.delayMillis)
    }

    @Test
    fun `the limit starts the camera`() {
        reachLimit()
        assertNotNull(camera.listener)
        assertEquals(CheckReport.Waiting, report)
    }

    @Test
    fun `five child frames show the overlay and stop the camera`() {
        reachLimit()
        sendFrames(5)
        assertTrue(overlay.isShowing)
        assertNull(camera.listener)
        assertNull(scheduler.task)
        assertEquals(CheckReport.Working, report)
    }

    @Test
    fun `unknown frames do not show the overlay`() {
        result = MatchResult.Unknown
        reachLimit()
        sendFrames(10)
        assertFalse(overlay.isShowing)
    }

    @Test
    fun `pause stops the camera and hides the overlay`() {
        reachLimit()
        sendFrames(5)
        controller.onEvent(MonitorEvent.PauseRequested)
        assertFalse(overlay.isShowing)
        assertNull(camera.listener)
    }

    @Test
    fun `a camera error is reported without restarting the camera`() {
        reachLimit()
        camera.listener?.onError(CameraError.InUse)
        controller.refresh()
        assertEquals(CheckReport.Failed(CameraError.InUse), report)
        assertEquals(1, camera.starts)
    }

    @Test
    fun `nothing happens after stop`() {
        reachLimit()
        val listener = camera.listener
        controller.stop()
        repeat(5) { listener?.onFrame(cameraFrame()) }
        assertFalse(overlay.isShowing)
        assertNull(scheduler.task)
    }
}
