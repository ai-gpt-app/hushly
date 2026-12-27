package com.app.hushly.overlay

import android.os.SystemClock
import android.view.MotionEvent
import android.view.View
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** The parent must always be able to remove the broken screen. */
@RunWith(AndroidJUnit4::class)
class BrokenScreenEscapeTest {

    private val gesture = DismissGesture()
    private var isDismissed = false

    @Test
    fun cornerTapsOnTheViewCompleteTheGesture() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.runOnMainSync {
            val view = createView()
            tap(view, 10f, 10f)
            tap(view, 990f, 10f)
            tap(view, 990f, 1990f)
            tap(view, 10f, 1990f)
        }
        assertTrue(isDismissed)
    }

    private fun createView(): View {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val view = BrokenScreenView(
            context,
            BrokenLook(BrokenStyle.ColourLines, 0, 1),
            { corner, at -> if (gesture.onTap(corner, at)) isDismissed = true },
            {},
        )
        view.layout(0, 0, 1000, 2000)
        return view
    }

    private fun tap(view: View, x: Float, y: Float) {
        val now = SystemClock.uptimeMillis()
        val event = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, x, y, 0)
        view.dispatchTouchEvent(event)
        event.recycle()
    }
}
