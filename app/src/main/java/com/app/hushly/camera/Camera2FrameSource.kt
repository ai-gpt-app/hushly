package com.app.hushly.camera

import android.hardware.camera2.CameraManager
import com.app.hushly.clock.Clock
import com.app.hushly.config.Config
import com.app.hushly.logger.Logger

/**
 * Front camera frames through Camera2: brightness only, thinned to about one per second.
 * Call [start] and [stop] from one thread, such as the main thread. The listener is called on
 * the camera's own thread. Nothing is saved: frames exist only in memory, and every camera
 * object is released when the source stops or fails.
 *
 * @param frameIntervalMillis shortest time between two delivered frames. The default gives
 *     about one frame per second. 0 delivers every frame the camera produces, which only the
 *     temporary check screen uses.
 */
internal class Camera2FrameSource(
    private val manager: CameraManager,
    private val locator: FrontCameraLocator,
    private val rotation: DisplayRotationProvider,
    private val clock: Clock,
    private val logger: Logger,
    private val frameIntervalMillis: Long = Config.FRAME_INTERVAL_MILLIS,
) : FrameSource {

    private val lock = Any()
    private var currentRun: CameraRun? = null

    override fun start(listener: CameraListener) {
        synchronized(lock) {
            if (currentRun != null) return
            val run = CameraRun(
                manager,
                locator,
                rotation,
                clock,
                frameIntervalMillis,
                logger,
                listener,
                ::runEnded,
            )
            currentRun = run
            run.begin()
        }
    }

    override fun stop() {
        val run = synchronized(lock) { currentRun.also { currentRun = null } }
        run?.release()
    }

    private fun runEnded(run: CameraRun) {
        synchronized(lock) { if (currentRun === run) currentRun = null }
    }
}