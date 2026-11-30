package com.app.hushly.policy

import com.app.hushly.clock.Clock
import com.app.hushly.config.Config
import com.app.hushly.matching.ConsecutiveMatchTracker
import com.app.hushly.matching.MatchResult

/**
 * Decides when the camera runs and when the overlay appears. Events go in, and the
 * [listener] hears each state change. The camera is on only in [MonitorState.Verifying].
 *
 * Not thread-safe: use it from one thread only. The [listener] runs on the caller's thread
 * and must not call back into this machine.
 *
 * @param initialState [MonitorState.Idle], or Triggered or Paused when restoring after a
 *     reboot. Other states hold times from before the reboot, which are meaningless now.
 *     The listener is not told about this state, so read [state] after creating the machine.
 * @param initialScreenOn whether the screen is on right now
 */
internal class MonitorStateMachine(
    private val clock: Clock,
    private val settings: PolicySettingsSource,
    private val tracker: ConsecutiveMatchTracker,
    private val listener: MonitorStateListener,
    initialState: MonitorState,
    initialScreenOn: Boolean,
) {
    /** The current state. */
    var state: MonitorState = initialState
        private set

    private var isScreenOn: Boolean = initialScreenOn

    /** Handles [event] and returns the state afterwards. Events that do not apply are ignored. */
    fun onEvent(event: MonitorEvent): MonitorState {
        updateScreenFlag(event)
        val next = nextStateFor(event)
        if (next != state) {
            state = next
            listener.onStateChanged(next)
        }
        return state
    }

    /**
     * Returns the time, on the [Clock], at which the service should send the next
     * [MonitorEvent.Tick], or null when no deadline is running. Ask again after every state
     * change and after the parent edits the settings.
     */
    fun nextDeadlineMillis(): Long? = when (val current = state) {
        is MonitorState.Watching -> current.startedAtMillis + limitMillis()
        is MonitorState.Verifying -> current.startedAtMillis + verifyWindowMillis()
        is MonitorState.Cooldown -> current.endsAtMillis
        MonitorState.Idle, MonitorState.Triggered, MonitorState.Paused -> null
    }

    private fun updateScreenFlag(event: MonitorEvent) {
        when (event) {
            MonitorEvent.ScreenTurnedOn -> isScreenOn = true
            MonitorEvent.ScreenTurnedOff -> isScreenOn = false
            else -> Unit
        }
    }

    private fun nextStateFor(event: MonitorEvent): MonitorState {
        if (event == MonitorEvent.PauseRequested) return pause()
        return when (val current = state) {
            MonitorState.Idle -> fromIdle(event)
            is MonitorState.Watching -> fromWatching(current, event)
            is MonitorState.Verifying -> fromVerifying(current, event)
            MonitorState.Triggered -> fromTriggered(event)
            is MonitorState.Cooldown -> fromCooldown(current, event)
            MonitorState.Paused -> fromPaused(event)
        }
    }

    private fun fromIdle(event: MonitorEvent): MonitorState =
        if (event == MonitorEvent.ScreenTurnedOn) watchingFromNow() else MonitorState.Idle

    private fun fromWatching(current: MonitorState.Watching, event: MonitorEvent): MonitorState =
        when (event) {
            MonitorEvent.ScreenTurnedOff -> MonitorState.Idle
            MonitorEvent.Tick -> afterWatchingTick(current)
            else -> current
        }

    private fun afterWatchingTick(current: MonitorState.Watching): MonitorState =
        if (now() - current.startedAtMillis >= limitMillis()) startVerifying() else current

    private fun fromVerifying(current: MonitorState.Verifying, event: MonitorEvent): MonitorState =
        when (event) {
            MonitorEvent.ScreenTurnedOff -> stopChecking(MonitorState.Idle)
            MonitorEvent.Tick -> afterVerifyingTick(current)
            is MonitorEvent.FrameChecked -> afterFrame(current, event.result)
            else -> current
        }

    private fun afterVerifyingTick(current: MonitorState.Verifying): MonitorState =
        if (now() - current.startedAtMillis >= verifyWindowMillis()) {
            stopChecking(watchingFromNow())
        } else {
            current
        }

    private fun afterFrame(current: MonitorState.Verifying, result: MatchResult): MonitorState {
        val isChildConfirmed = tracker.record(result)
        return when {
            isChildConfirmed -> MonitorState.Triggered
            result == MatchResult.Parent -> stopChecking(watchingFromNow())
            else -> current
        }
    }

    private fun fromTriggered(event: MonitorEvent): MonitorState =
        if (event == MonitorEvent.ParentDismissedOverlay) {
            MonitorState.Cooldown(now() + cooldownMillis())
        } else {
            MonitorState.Triggered
        }

    private fun fromCooldown(current: MonitorState.Cooldown, event: MonitorEvent): MonitorState =
        if (event == MonitorEvent.Tick && now() >= current.endsAtMillis) {
            resumeMonitoring()
        } else {
            current
        }

    private fun fromPaused(event: MonitorEvent): MonitorState =
        if (event == MonitorEvent.ResumeRequested) resumeMonitoring() else MonitorState.Paused

    private fun pause(): MonitorState = stopChecking(MonitorState.Paused)

    private fun startVerifying(): MonitorState {
        tracker.reset()
        return MonitorState.Verifying(now())
    }

    /** Forgets earlier frames, so an interrupted check never counts towards the next one. */
    private fun stopChecking(next: MonitorState): MonitorState {
        tracker.reset()
        return next
    }

    private fun resumeMonitoring(): MonitorState =
        if (isScreenOn) watchingFromNow() else MonitorState.Idle

    private fun watchingFromNow(): MonitorState.Watching = MonitorState.Watching(now())

    private fun now(): Long = clock.elapsedRealtimeMillis()

    private fun limitMillis(): Long = settings.current().childLimitMinutes * Config.MILLIS_PER_MINUTE

    private fun cooldownMillis(): Long =
        settings.current().cooldownMinutes * Config.MILLIS_PER_MINUTE

    private fun verifyWindowMillis(): Long = Config.VERIFY_WINDOW_MINUTES * Config.MILLIS_PER_MINUTE
}