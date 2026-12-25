package com.app.hushly.preprocessing

import com.app.hushly.model.GrayImage

/** A face ready for feature extraction, with the light measured before it was corrected. */
internal class PreparedFace(val face: GrayImage, val stats: BrightnessStats)
