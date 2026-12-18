package com.app.hushly.detection

import android.graphics.Bitmap
import android.graphics.PointF
import android.media.FaceDetector as AndroidFaceDetector
import com.app.hushly.config.Config
import com.app.hushly.logger.Logger
import com.app.hushly.model.GrayImage
import com.app.hushly.model.Point

/**
 * Finds faces with the phone's built-in detector. It is the only class that uses it. The
 * detector wants an RGB_565 bitmap with an even width, so an odd last column is left out,
 * which does not move any coordinates. It finds only roughly upright, frontal faces, so the
 * image given to it must already be turned upright. Nothing is kept: the bitmap is released
 * after every search. If the detector rejects the image, the result is no faces.
 *
 * @param maxFaces most faces to look for, at least 1
 * @throws IllegalArgumentException if [maxFaces] is below 1
 */
internal class AndroidFaceFinder(
    private val logger: Logger,
    private val maxFaces: Int = Config.PLATFORM_MAX_FACES,
) : PlatformFaceFinder {

    init {
        require(maxFaces >= 1) { "At least one face must be searched for" }
    }

    override fun find(image: GrayImage): List<FoundFace> {
        val width = GrayArgbConverter.evenWidth(image.width)
        if (width < 1) return emptyList()
        val bitmap = Bitmap.createBitmap(width, image.height, Bitmap.Config.RGB_565)
        return try {
            val colors = GrayArgbConverter.toOpaqueGray(image, width)
            bitmap.setPixels(colors, 0, width, 0, 0, width, image.height)
            search(bitmap)
        } catch (error: IllegalArgumentException) {
            logger.error(TAG, error)
            emptyList()
        } finally {
            bitmap.recycle()
        }
    }

    private fun search(bitmap: Bitmap): List<FoundFace> {
        val detector = AndroidFaceDetector(bitmap.width, bitmap.height, maxFaces)
        val faces = arrayOfNulls<AndroidFaceDetector.Face>(maxFaces)
        val count = detector.findFaces(bitmap, faces).coerceIn(0, maxFaces)
        return faces.take(count).mapNotNull { face -> face?.let { toFoundFace(it) } }
    }

    private fun toFoundFace(face: AndroidFaceDetector.Face): FoundFace? {
        val middle = PointF()
        face.getMidPoint(middle)
        return FoundFace.orNull(Point(middle.x, middle.y), face.eyesDistance(), face.confidence())
    }

    private companion object {
        const val TAG = "AndroidFaceFinder"
    }
}