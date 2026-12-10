package com.app.hushly.camera

/** Result of looking for a usable front camera. */
internal sealed interface CameraLookup {

    /** A front camera that the app can use. */
    data class Found(val camera: FrontCamera) : CameraLookup

    /** No usable front camera. [error] says why. */
    data class Unavailable(val error: CameraError) : CameraLookup
}