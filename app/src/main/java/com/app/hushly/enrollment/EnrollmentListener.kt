package com.app.hushly.enrollment

/** Told about changes of an enrollment. */
internal fun interface EnrollmentListener {

    /**
     * Called with each new [state], on the thread that caused it and while the session is
     * locked, so it must return quickly, for example by posting to the main thread.
     */
    fun onStateChanged(state: EnrollmentState)
}
