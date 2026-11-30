package com.app.hushly.policy

import com.app.hushly.clock.FakeClock
import com.app.hushly.matching.ConsecutiveMatchTracker
import com.app.hushly.matching.MatchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MonitorStateMachineTest {

    private val clock = FakeClock()
    private val settings = FakePolicySettingsSource(PolicySettings(5, 10))
    private val listener = RecordingStateListener()

    private fun machine(
        initialState: MonitorState = MonitorState.Idle,
        isScreenOn: Boolean = false,
    ) = MonitorStateMachine(
        clock, settings, ConsecutiveMatchTracker(), listener, initialState, isScreenOn,
    )

    /** Screen on at time 0: state is Watching(0). */
    private fun watchingMachine() = machine().also { it.onEvent(MonitorEvent.ScreenTurnedOn) }

    /** Five minutes later the limit is reached: state is Verifying(300000). */
    private fun verifyingMachine() = watchingMachine().also {
        clock.advanceMinutes(5)
        it.tick()
    }

    /** Five child frames in a row: state is Triggered, at time 300000. */
    private fun triggeredMachine() = verifyingMachine().also { it.seeChildFrames(5) }

    private fun MonitorStateMachine.tick() = onEvent(MonitorEvent.Tick)

    private fun MonitorStateMachine.see(result: MatchResult) =
        onEvent(MonitorEvent.FrameChecked(result))

    private fun MonitorStateMachine.seeChildFrames(count: Int) {
        repeat(count) { see(MatchResult.Child) }
    }

    // Idle

    @Test
    fun `screen on starts watching from the current time`() {
        val machine = machine()
        clock.advanceMinutes(1)
        assertEquals(MonitorState.Watching(60_000L), machine.onEvent(MonitorEvent.ScreenTurnedOn))
    }

    @Test
    fun `idle ignores every event except screen on`() {
        val machine = machine()
        val ignored = listOf(
            MonitorEvent.ScreenTurnedOff,
            MonitorEvent.Tick,
            MonitorEvent.FrameChecked(MatchResult.Child),
            MonitorEvent.ParentDismissedOverlay,
            MonitorEvent.ResumeRequested,
        )
        ignored.forEach { assertEquals(MonitorState.Idle, machine.onEvent(it)) }
    }

    // Watching

    @Test
    fun `a tick before the limit keeps watching`() {
        val machine = watchingMachine()
        clock.advanceMinutes(4)
        assertEquals(MonitorState.Watching(0L), machine.tick())
    }

    @Test
    fun `a tick one millisecond before the limit keeps watching`() {
        val machine = watchingMachine()
        clock.advanceMillis(299_999L)
        assertEquals(MonitorState.Watching(0L), machine.tick())
    }

    @Test
    fun `a tick exactly at the limit starts verifying`() {
        val machine = watchingMachine()
        clock.advanceMinutes(5)
        assertEquals(MonitorState.Verifying(300_000L), machine.tick())
    }

    @Test
    fun `turning the screen off while watching goes idle`() {
        assertEquals(
            MonitorState.Idle,
            watchingMachine().onEvent(MonitorEvent.ScreenTurnedOff),
        )
    }

    @Test
    fun `watching ignores frames, dismissals and resume`() {
        val machine = watchingMachine()
        assertEquals(MonitorState.Watching(0L), machine.see(MatchResult.Child))
        assertEquals(MonitorState.Watching(0L), machine.onEvent(MonitorEvent.ParentDismissedOverlay))
        assertEquals(MonitorState.Watching(0L), machine.onEvent(MonitorEvent.ResumeRequested))
    }

    @Test
    fun `a limit raised by the parent applies at the next tick`() {
        val machine = watchingMachine()
        clock.advanceMinutes(5)
        settings.settings = PolicySettings(10, 10)
        assertEquals(MonitorState.Watching(0L), machine.tick())
        clock.advanceMinutes(5)
        assertEquals(MonitorState.Verifying(600_000L), machine.tick())
    }

    @Test
    fun `a limit lowered by the parent applies at the next tick`() {
        val machine = watchingMachine()
        clock.advanceMinutes(2)
        settings.settings = PolicySettings(1, 10)
        assertEquals(MonitorState.Verifying(120_000L), machine.tick())
    }

    // Verifying

    @Test
    fun `four child frames are not enough`() {
        val machine = verifyingMachine()
        machine.seeChildFrames(4)
        assertEquals(MonitorState.Verifying(300_000L), machine.state)
    }

    @Test
    fun `five child frames in a row trigger`() {
        val machine = verifyingMachine()
        machine.seeChildFrames(5)
        assertEquals(MonitorState.Triggered, machine.state)
    }

    @Test
    fun `one unknown frame breaks the streak`() {
        val machine = verifyingMachine()
        machine.seeChildFrames(4)
        machine.see(MatchResult.Unknown)
        machine.seeChildFrames(4)
        assertEquals(MonitorState.Verifying(300_000L), machine.state)
        assertEquals(MonitorState.Triggered, machine.see(MatchResult.Child))
    }

    @Test
    fun `a parent frame goes back to watching with a fresh timer`() {
        val machine = verifyingMachine()
        clock.advanceMinutes(1)
        assertEquals(MonitorState.Watching(360_000L), machine.see(MatchResult.Parent))
    }

    @Test
    fun `a parent frame makes the next check start counting from zero`() {
        val machine = verifyingMachine()
        machine.seeChildFrames(4)
        machine.see(MatchResult.Parent)
        clock.advanceMinutes(5)
        machine.tick()
        assertEquals(MonitorState.Verifying(600_000L), machine.see(MatchResult.Child))
    }

    @Test
    fun `a tick after the verify window goes back to watching with a fresh timer`() {
        val machine = verifyingMachine()
        clock.advanceMinutes(2)
        assertEquals(MonitorState.Watching(420_000L), machine.tick())
    }

    @Test
    fun `a tick one millisecond before the verify window ends keeps verifying`() {
        val machine = verifyingMachine()
        clock.advanceMillis(119_999L)
        assertEquals(MonitorState.Verifying(300_000L), machine.tick())
    }

    @Test
    fun `turning the screen off while verifying goes idle`() {
        assertEquals(
            MonitorState.Idle,
            verifyingMachine().onEvent(MonitorEvent.ScreenTurnedOff),
        )
    }

    // Triggered

    @Test
    fun `triggered ignores everything except dismissal and pause`() {
        val machine = triggeredMachine()
        val ignored = listOf(
            MonitorEvent.Tick,
            MonitorEvent.ScreenTurnedOff,
            MonitorEvent.ScreenTurnedOn,
            MonitorEvent.FrameChecked(MatchResult.Parent),
            MonitorEvent.ResumeRequested,
        )
        ignored.forEach { assertEquals(MonitorState.Triggered, machine.onEvent(it)) }
    }

    @Test
    fun `the parent dismissing the overlay starts the cooldown`() {
        val machine = triggeredMachine()
        assertEquals(
            MonitorState.Cooldown(900_000L),
            machine.onEvent(MonitorEvent.ParentDismissedOverlay),
        )
    }

    @Test
    fun `a cooldown of zero ends at the dismissal time`() {
        settings.settings = PolicySettings(5, 0)
        val machine = triggeredMachine()
        assertEquals(
            MonitorState.Cooldown(300_000L),
            machine.onEvent(MonitorEvent.ParentDismissedOverlay),
        )
    }

    // Cooldown

    @Test
    fun `a tick before the cooldown ends stays in cooldown`() {
        val machine = triggeredMachine()
        machine.onEvent(MonitorEvent.ParentDismissedOverlay)
        clock.advanceMinutes(9)
        assertEquals(MonitorState.Cooldown(900_000L), machine.tick())
    }

    @Test
    fun `a tick one millisecond before the cooldown ends stays in cooldown`() {
        val machine = triggeredMachine()
        machine.onEvent(MonitorEvent.ParentDismissedOverlay)
        clock.advanceMillis(599_999L)
        assertEquals(MonitorState.Cooldown(900_000L), machine.tick())
    }

    @Test
    fun `a tick when the cooldown ends with the screen on watches with a fresh timer`() {
        val machine = triggeredMachine()
        machine.onEvent(MonitorEvent.ParentDismissedOverlay)
        clock.advanceMinutes(10)
        assertEquals(MonitorState.Watching(900_000L), machine.tick())
    }

    @Test
    fun `a tick when the cooldown ends with the screen off goes idle`() {
        val machine = triggeredMachine()
        machine.onEvent(MonitorEvent.ParentDismissedOverlay)
        machine.onEvent(MonitorEvent.ScreenTurnedOff)
        clock.advanceMinutes(10)
        assertEquals(MonitorState.Idle, machine.tick())
    }

    // Pause

    @Test
    fun `pause is accepted from every other state`() {
        val states = listOf(
            MonitorState.Idle,
            MonitorState.Watching(0L),
            MonitorState.Verifying(0L),
            MonitorState.Triggered,
            MonitorState.Cooldown(0L),
        )
        states.forEach {
            assertEquals(MonitorState.Paused, machine(it).onEvent(MonitorEvent.PauseRequested))
        }
    }

    @Test
    fun `pausing while the overlay shows removes it`() {
        assertEquals(
            MonitorState.Paused,
            triggeredMachine().onEvent(MonitorEvent.PauseRequested),
        )
    }

    @Test
    fun `paused ignores everything except resume`() {
        val machine = machine(MonitorState.Paused)
        val ignored = listOf(
            MonitorEvent.Tick,
            MonitorEvent.FrameChecked(MatchResult.Child),
            MonitorEvent.ParentDismissedOverlay,
            MonitorEvent.ScreenTurnedOn,
            MonitorEvent.ScreenTurnedOff,
        )
        ignored.forEach { assertEquals(MonitorState.Paused, machine.onEvent(it)) }
    }

    @Test
    fun `resume with the screen on watches with a fresh timer`() {
        val machine = machine(MonitorState.Paused, isScreenOn = true)
        clock.advanceMinutes(1)
        assertEquals(MonitorState.Watching(60_000L), machine.onEvent(MonitorEvent.ResumeRequested))
    }

    @Test
    fun `resume with the screen off goes idle`() {
        val machine = machine(MonitorState.Paused, isScreenOn = false)
        assertEquals(MonitorState.Idle, machine.onEvent(MonitorEvent.ResumeRequested))
    }

    @Test
    fun `screen changes while paused are remembered for resume`() {
        val machine = machine(MonitorState.Paused, isScreenOn = false)
        machine.onEvent(MonitorEvent.ScreenTurnedOn)
        assertEquals(MonitorState.Watching(0L), machine.onEvent(MonitorEvent.ResumeRequested))
    }

    @Test
    fun `pausing forgets earlier child frames`() {
        val machine = verifyingMachine()
        machine.seeChildFrames(4)
        machine.onEvent(MonitorEvent.PauseRequested)
        machine.onEvent(MonitorEvent.ResumeRequested)
        clock.advanceMinutes(5)
        machine.tick()
        assertEquals(MonitorState.Verifying(600_000L), machine.see(MatchResult.Child))
    }

    // Restored state

    @Test
    fun `a restored triggered state stays triggered and can be dismissed`() {
        val machine = machine(MonitorState.Triggered)
        assertEquals(MonitorState.Triggered, machine.state)
        assertTrue(listener.states.isEmpty())
        assertEquals(
            MonitorState.Cooldown(600_000L),
            machine.onEvent(MonitorEvent.ParentDismissedOverlay),
        )
    }

    // Listener

    @Test
    fun `the listener hears each change once and nothing for ignored events`() {
        val machine = machine()
        machine.onEvent(MonitorEvent.ScreenTurnedOn)
        machine.tick()
        machine.see(MatchResult.Child)
        assertEquals(listOf<MonitorState>(MonitorState.Watching(0L)), listener.states)
    }

    @Test
    fun `the listener hears the whole path to triggered`() {
        triggeredMachine()
        val expected = listOf(
            MonitorState.Watching(0L),
            MonitorState.Verifying(300_000L),
            MonitorState.Triggered,
        )
        assertEquals(expected, listener.states)
    }

    // Deadlines

    @Test
    fun `idle, triggered and paused have no deadline`() {
        assertNull(machine().nextDeadlineMillis())
        assertNull(triggeredMachine().nextDeadlineMillis())
        assertNull(machine(MonitorState.Paused).nextDeadlineMillis())
    }

    @Test
    fun `watching has a deadline at start plus the limit`() {
        assertEquals(300_000L, watchingMachine().nextDeadlineMillis())
    }

    @Test
    fun `the watching deadline follows a changed limit`() {
        val machine = watchingMachine()
        settings.settings = PolicySettings(10, 10)
        assertEquals(600_000L, machine.nextDeadlineMillis())
    }

    @Test
    fun `verifying has a deadline at start plus the verify window`() {
        assertEquals(420_000L, verifyingMachine().nextDeadlineMillis())
    }

    @Test
    fun `cooldown has a deadline at its end time`() {
        val machine = triggeredMachine()
        machine.onEvent(MonitorEvent.ParentDismissedOverlay)
        assertEquals(900_000L, machine.nextDeadlineMillis())
    }
}