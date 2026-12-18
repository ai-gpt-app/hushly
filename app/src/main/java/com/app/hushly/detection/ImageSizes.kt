package com.app.hushly.detection

import com.app.hushly.camera.ImageSize
import com.app.hushly.model.GrayImage

/** Returns the width and height of this image as an [ImageSize]. */
internal fun GrayImage.toImageSize(): ImageSize = ImageSize(width, height)