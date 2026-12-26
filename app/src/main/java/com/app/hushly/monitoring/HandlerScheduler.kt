package com.app.hushly.monitoring

import android.os.Handler

/** A [Scheduler] on the thread of [handler], which must be used by this class only. */
internal class HandlerScheduler(private val handler: Handler) : Scheduler {

    override fun schedule(delayMillis: Long, task: () -> Unit) {
        cancel()
        handler.postDelayed({ task() }, delayMillis)
    }

    override fun cancel() {
        handler.removeCallbacksAndMessages(null)
    }
}
