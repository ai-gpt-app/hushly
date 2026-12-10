package com.app.hushly.camera

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.hardware.display.DisplayManager
import androidx.test.platform.app.InstrumentationRegistry
import com.app.hushly.clock.AndroidClock
import com.app.hushly.logger.NoOpLogger
import com.app.hushly.model.isQuarterTurn
import com.app.hushly.ui.MainActivity
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.concurrent.CopyOnWriteArrayList

class Camera2FrameSourceTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val displays = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    private val rotation = DisplayManagerRotationProvider(displays)
    private val locator = FrontCameraLocator(manager, NoOpLogger)
    private val source = Camera2FrameSource(manager, locator, rotation, AndroidClock, NoOpLogger)
    private var activity: Activity? = null

    @Before
    fun grantPermissionAndShowTheApp() {
        instrumentation.uiAutomation.grantRuntimePermission(
            context.packageName,
            Manifest.permission.CAMERA,
        )
        // The real app starts monitoring while its screen is visible, so the test does too.
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        activity = instrumentation.startActivitySync(intent)
    }

    @After
    fun stopCameraAndCloseTheApp() {
        source.stop()
        activity?.finish()
    }

    @Test
    fun locatorFindsAUsableFrontCamera() {
        val lookup = locator.locate()
        assertTrue("Expected a front camera but got $lookup", lookup is CameraLookup.Found)
        val camera = (lookup as CameraLookup.Found).camera
        assertTrue(camera.outputSize.width >= 320 && camera.outputSize.height >= 240)
        assertTrue(camera.sensorOrientationDegrees.isQuarterTurn())
    }

    @Test
    fun displayRotationIsAQuarterTurn() {
        assertTrue(rotation.degrees().isQuarterTurn())
    }

    @Test
    fun framesArriveWithTheChosenSizeAndAValidRotation() {
        val listener = CollectingListener()
        source.start(listener)
        assertTrue("No frame in time. Errors: ${listener.errors}", waitFor { listener.frames.isNotEmpty() })
        val frame = listener.frames.first()
        val chosen = (locator.locate() as CameraLookup.Found).camera
        assertEquals(chosen.outputSize.width, frame.image.width)
        assertEquals(chosen.outputSize.height, frame.image.height)
        assertTrue(frame.uprightRotationDegrees.isQuarterTurn())
        assertEquals(chosen.sensorArea, frame.sensorSize)
    }

    @Test
    fun framesAreThinnedToAboutOnePerSecond() {
        val listener = CollectingListener()
        source.start(listener)
        Thread.sleep(THINNING_WINDOW_MILLIS)
        assertTrue("Errors: ${listener.errors}", listener.errors.isEmpty())
        assertTrue("Frames: ${listener.frames.size}", listener.frames.size in 1..5)
    }

    @Test
    fun startingTwiceIgnoresTheSecondListener() {
        val first = CollectingListener()
        val second = CollectingListener()
        source.start(first)
        source.start(second)
        assertTrue("Errors: ${first.errors}", waitFor { first.frames.isNotEmpty() })
        assertTrue(second.frames.isEmpty())
    }

    @Test
    fun noFramesArriveAfterStopping() {
        val listener = CollectingListener()
        source.start(listener)
        assertTrue("Errors: ${listener.errors}", waitFor { listener.frames.isNotEmpty() })
        source.stop()
        source.stop()
        Thread.sleep(SETTLE_MILLIS)
        val countAfterStop = listener.frames.size
        Thread.sleep(QUIET_WINDOW_MILLIS)
        assertEquals(countAfterStop, listener.frames.size)
    }

    @Test
    fun theSourceCanBeStartedAgainAfterStopping() {
        val first = CollectingListener()
        source.start(first)
        assertTrue("Errors: ${first.errors}", waitFor { first.frames.isNotEmpty() })
        source.stop()
        Thread.sleep(SETTLE_MILLIS)
        val second = CollectingListener()
        source.start(second)
        assertTrue("Errors: ${second.errors}", waitFor { second.frames.isNotEmpty() })
    }

    private fun waitFor(condition: () -> Boolean): Boolean {
        val deadline = System.currentTimeMillis() + WAIT_MILLIS
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return true
            Thread.sleep(POLL_MILLIS)
        }
        return condition()
    }

    private class CollectingListener : CameraListener {
        val frames = CopyOnWriteArrayList<CameraFrame>()
        val errors = CopyOnWriteArrayList<CameraError>()

        override fun onFrame(frame: CameraFrame) {
            frames.add(frame)
        }

        override fun onError(error: CameraError) {
            errors.add(error)
        }
    }

    private companion object {
        const val WAIT_MILLIS = 10_000L
        const val POLL_MILLIS = 50L
        const val THINNING_WINDOW_MILLIS = 3_500L
        const val SETTLE_MILLIS = 300L
        const val QUIET_WINDOW_MILLIS = 1_500L
    }
}