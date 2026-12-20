package com.app.hushly.camera

import com.app.hushly.clock.Clock
import com.app.hushly.config.Config
import com.app.hushly.model.GrayImage
import java.nio.ByteBuffer
import com.app.hushly.model.isQuarterTurn

/** Picks the available camera size nearest to the requested size. */
internal object ResolutionChooser {

    /** Returns the closest size, preferring sizes that are not smaller than the target. */
    fun choose(available: List<ImageSize>, target: ImageSize): ImageSize? {
        if (available.isEmpty()) return null
        val covering = available.filter { it.width >= target.width && it.height >= target.height }
        val choices = if (covering.isEmpty()) available else covering
        return choices.minWithOrNull(compareBy<ImageSize> {
            kotlin.math.abs(it.width - target.width) + kotlin.math.abs(it.height - target.height)
        }.thenBy { it.width * it.height })
    }
}

/** Throttles frame delivery to about one frame per second. */
internal class FrameThrottle(
    private val clock: Clock,
    private val intervalMillis: Long = Config.CAMERA_THROTTLE_MILLIS,
) {
    private var lastMillis: Long? = null

    /** Returns true once for the first frame and then only after the interval. */
    fun shouldProcess(): Boolean {
        val now = clock.elapsedRealtimeMillis()
        val previous = lastMillis
        if (previous != null && now - previous < intervalMillis) return false
        lastMillis = now
        return true
    }
}

/** Converts a camera Y plane into a grayscale image. */
internal object YPlaneConverter {

    /** Reads the Y sample plane, respecting row and pixel strides. */
    fun convert(buffer: ByteBuffer, width: Int, height: Int, rowStride: Int, pixelStride: Int): GrayImage {
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val rowStart = y * rowStride
            for (x in 0 until width) {
                pixels[y * width + x] = buffer.get(rowStart + x * pixelStride).toInt() and 0xff
            }
        }
        return GrayImage(width, height, pixels)
    }
}

/** Works out how far a camera image must be turned to make faces stand upright. */
internal object UprightRotation {

    /**
     * Returns the clockwise turn, 0, 90, 180 or 270 degrees, that makes a face upright.
     * For a front camera the sensor and display angles add up, and for a back camera the
     * display angle is subtracted.
     *
     * @param sensorOrientation how the sensor is mounted, as the camera reports it
     * @param displayRotation how far the screen is turned from its natural position
     * @throws IllegalArgumentException if an angle is not 0, 90, 180 or 270
     */
    fun degrees(sensorOrientation: Int, displayRotation: Int, isFrontFacing: Boolean): Int {
        require(sensorOrientation.isQuarterTurn() && displayRotation.isQuarterTurn()) {
            "Angles must be 0, 90, 180 or 270"
        }
        val total = if (isFrontFacing) {
            sensorOrientation + displayRotation
        } else {
            sensorOrientation - displayRotation
        }
        return total.mod(Config.FULL_TURN_DEGREES)
    }
}

