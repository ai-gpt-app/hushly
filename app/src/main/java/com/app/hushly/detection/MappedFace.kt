package com.app.hushly.detection

import com.app.hushly.model.Point

/** A face as a box and two optional eye positions, all in the same image's pixel coordinates. */
internal data class MappedFace(val box: Box, val leftEye: Point?, val rightEye: Point?)