package com.app.hushly.monitoring

import com.app.hushly.camera.CameraError

/** How the latest camera check went. */
internal sealed interface CheckReport {

    /** No check has run since monitoring started. */
    data object None : CheckReport

    /** The camera was asked to start and has sent no picture yet. */
    data object Waiting : CheckReport

    /** Pictures arrived. */
    data object Working : CheckReport

    /** The camera could not be used. */
    data class Failed(val error: CameraError) : CheckReport
}
