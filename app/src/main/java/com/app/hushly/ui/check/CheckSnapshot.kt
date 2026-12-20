package com.app.hushly.ui.check

import android.graphics.Bitmap
import com.app.hushly.detection.Box
import com.app.hushly.model.FaceLocation

/** TEMPORARY. Everything the check screen shows for one frame, built off the main thread. */
internal class CheckSnapshot(
    val bitmap: Bitmap,
    val location: FaceLocation?,
    candidates: List<Box>,
    lines: List<String>,
) {
    val candidates: List<Box> = candidates.toList()
    val lines: List<String> = lines.toList()
}