package com.app.hushly.camera

/** An error raised while using the camera. */
internal sealed interface CameraError {
    data object PermissionDenied : CameraError
    data object NoFrontCamera : CameraError
    data object Unsupported : CameraError
    data object InUse : CameraError
    data object Disconnected : CameraError
    data object Failed : CameraError
}

/** Receives frames and camera errors. */
internal interface CameraListener {

    /** Called when a camera frame is available. */
    fun onFrame(frame: CameraFrame)

    /** Called when the camera can no longer continue. */
    fun onError(error: CameraError)
}

/** Provides camera frames. */
internal interface FrameSource {

    /** Starts frame delivery once. */
    fun start(listener: CameraListener)

    /** Stops frame delivery and releases camera resources. */
    fun stop()
}

/** Provides the display rotation in degrees. */
internal interface DisplayRotationProvider {

    /** Returns the clockwise display rotation. */
    fun degrees(): Int
}

