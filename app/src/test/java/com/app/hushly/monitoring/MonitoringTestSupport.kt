package com.app.hushly.monitoring

import com.app.hushly.camera.CameraListener
import com.app.hushly.camera.FrameSource
import com.app.hushly.overlay.OverlayController

/** Test camera that keeps its listener so a test can send frames. */
internal class RecordingFrameSource : FrameSource {

    var listener: CameraListener? = null
    var starts = 0

    override fun start(listener: CameraListener) {
        starts++
        this.listener = listener
    }

    override fun stop() {
        listener = null
    }
}

/** Test scheduler that holds the waiting task instead of timing it. */
internal class FakeScheduler : Scheduler {

    var delayMillis: Long? = null
    var task: (() -> Unit)? = null

    override fun schedule(delayMillis: Long, task: () -> Unit) {
        this.delayMillis = delayMillis
        this.task = task
    }

    override fun cancel() {
        delayMillis = null
        task = null
    }
}

/** Test overlay that remembers whether it is showing. */
internal class RecordingOverlay : OverlayController {

    var isShowing = false

    override fun show() {
        isShowing = true
    }

    override fun hide() {
        isShowing = false
    }
}
