package com.app.hushly.preprocessing

import com.app.hushly.config.Config
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.GrayImage

/**
 * Crops, levels and resizes a face to [Config.FACE_SIZE] square in one pass, so the image is
 * resampled only once and stays as sharp as possible.
 */
internal class FaceGeometryNormalizer {

    /**
     * Returns the face at [location] as a [Config.FACE_SIZE] square image.
     *
     * @throws IllegalArgumentException if any part of the face region lies outside [frame].
     *     No pixels are invented, so the caller should treat the frame as unusable.
     */
    fun normalize(frame: GrayImage, location: FaceLocation): GrayImage {
        val mapper = FaceRegionMapper(location)
        require(mapper.fitsInside(frame.width, frame.height)) { "Face region is outside the frame" }
        val pixels = IntArray(Config.FACE_SIZE * Config.FACE_SIZE) { index ->
            val point = mapper.sourcePointFor(index % Config.FACE_SIZE, index / Config.FACE_SIZE)
            BilinearSampler.sample(frame, point.x, point.y)
        }
        return GrayImage(Config.FACE_SIZE, Config.FACE_SIZE, pixels)
    }
}