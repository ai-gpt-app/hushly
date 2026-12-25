package com.app.hushly.ui.check

import android.graphics.Bitmap
import com.app.hushly.model.FaceLocation

/** TEMPORARY. One frame as the check screen shows it. */
internal class CheckSnapshot(
    val bitmap: Bitmap,
    locations: List<FaceLocation>,
    lines: List<String>,
) {
    val locations: List<FaceLocation> = locations.toList()
    val lines: List<String> = lines.toList()
}
