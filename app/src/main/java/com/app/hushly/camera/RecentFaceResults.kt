package com.app.hushly.camera

import com.app.hushly.config.Config
import kotlin.math.abs

/**
 * Remembers the last few face-detection results, so each image can be paired with the result
 * taken closest in time. The camera delivers images and results separately. Not thread-safe:
 * use it from the camera thread only.
 *
 * @param capacity how many results to keep, at least 1. The oldest is dropped first.
 * @param maxGapNanos largest time gap that still counts as the same moment
 * @throws IllegalArgumentException if [capacity] is below 1 or [maxGapNanos] is negative
 */
internal class RecentFaceResults(
    private val capacity: Int = Config.FACE_RESULT_HISTORY,
    private val maxGapNanos: Long = Config.FACE_RESULT_MAX_GAP_NANOS,
) {
    private val entries = ArrayDeque<Entry>()

    init {
        require(capacity >= 1) { "Capacity must be at least 1" }
        require(maxGapNanos >= 0L) { "Gap must not be negative" }
    }

    /** Remembers [faces] seen at [timestampNanos]. The list is copied. */
    fun add(timestampNanos: Long, faces: List<HardwareFace>) {
        entries.addLast(Entry(timestampNanos, faces.toList()))
        while (entries.size > capacity) entries.removeFirst()
    }

    /**
     * Returns the faces of the result closest in time to [timestampNanos], or an empty list if
     * none is within the allowed gap. A tie goes to the older result.
     */
    fun nearest(timestampNanos: Long): List<HardwareFace> {
        val best = entries.minByOrNull { gapTo(it, timestampNanos) } ?: return emptyList()
        return if (gapTo(best, timestampNanos) <= maxGapNanos) best.faces else emptyList()
    }

    /** Forgets every result. */
    fun clear() {
        entries.clear()
    }

    private fun gapTo(entry: Entry, timestampNanos: Long): Long =
        abs(entry.timestampNanos - timestampNanos)

    private class Entry(val timestampNanos: Long, val faces: List<HardwareFace>)
}