package com.app.hushly.detection

import com.app.hushly.model.GrayImage

/** Finds faces with the phone's built-in detector. It is the only user of that detector. */
internal fun interface PlatformFaceFinder {

    /** Returns the faces found in [image], which is already upright. Empty if there are none. */
    fun find(image: GrayImage): List<FoundFace>
}