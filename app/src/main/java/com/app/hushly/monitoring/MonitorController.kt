package com.app.hushly.monitoring

import com.app.hushly.camera.CameraError
import com.app.hushly.camera.CameraFrame
import com.app.hushly.camera.CameraListener
import com.app.hushly.camera.FrameSource
import com.app.hushly.clock.Clock
import com.app.hushly.matching.MatchResult
import com.app.hushly.overlay.OverlayController
import com.app.hushly.policy.MonitorEvent
import com.app.hushly.policy.MonitorState
import com.app.hushly.policy.MonitorStateMachine
import java.util.concurrent.Executor

/**
 * Connects the [MonitorStateMachine] to the camera, the timer and the overlay. The camera runs
 * only while verifying. Every method must be called on the thread of [mainThread].
 */
internal class MonitorController(
    private val machine: MonitorStateMachine,
    private val camera: FrameSource,
    private val judge: FrameJudge,
    private val scheduler: Scheduler,
    private val overlay: OverlayController,
    private val clock: Clock,
    private val mainThread: Executor,
    private val listener: MonitorStatusListener,
) {

    private var report: CheckReport = CheckReport.None
    private var isCameraRequested = false
    private var isStopped = false

    private val cameraListener = object : CameraListener {
        override fun onFrame(frame: CameraFrame) {
            val result = judge.judge(frame)
            mainThread.execute { onJudged(result) }
        }

        override fun onError(error: CameraError) {
            mainThread.execute { onCameraFailed(error) }
        }
    }

    /** Passes [event] to the state machine and acts on the new state. */
    fun onEvent(event: MonitorEvent) {
        if (isStopped) return
        machine.onEvent(event)
        refresh()
    }

    /** Makes the camera, overlay and timer match the current state. */
    fun refresh() {
        if (isStopped) return
        applyCamera()
        applyOverlay()
        scheduleTick()
        listener.onStatus(machine.state, report)
    }

    /** Releases the camera, timer and overlay for good. The saved state is not changed. */
    fun stop() {
        isStopped = true
        scheduler.cancel()
        camera.stop()
        overlay.hide()
    }

    private fun applyCamera() {
        val isWanted = machine.state is MonitorState.Verifying
        if (isWanted == isCameraRequested) return
        isCameraRequested = isWanted
        if (isWanted) {
            report = CheckReport.Waiting
            camera.start(cameraListener)
        } else {
            camera.stop()
        }
    }

    private fun applyOverlay() {
        if (machine.state == MonitorState.Triggered) overlay.show() else overlay.hide()
    }

    private fun scheduleTick() {
        val deadline = machine.nextDeadlineMillis() ?: return scheduler.cancel()
        val delay = (deadline - clock.elapsedRealtimeMillis()).coerceAtLeast(0L)
        scheduler.schedule(delay) { onEvent(MonitorEvent.Tick) }
    }

    private fun onJudged(result: MatchResult) {
        if (isStopped) return
        report = CheckReport.Working
        onEvent(MonitorEvent.FrameChecked(result))
    }

    private fun onCameraFailed(error: CameraError) {
        if (isStopped) return
        report = CheckReport.Failed(error)
        listener.onStatus(machine.state, report)
    }
}
