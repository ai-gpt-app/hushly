package com.app.hushly.monitoring

/** Runs one delayed task at a time. */
internal interface Scheduler {

    /** Runs [task] after [delayMillis], replacing any task still waiting. */
    fun schedule(delayMillis: Long, task: () -> Unit)

    /** Drops the waiting task, if any. */
    fun cancel()
}
