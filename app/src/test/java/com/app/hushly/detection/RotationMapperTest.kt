package com.app.hushly.detection

import com.app.hushly.camera.ImageSize
import com.app.hushly.model.GrayImage
import com.app.hushly.model.Point
import com.app.hushly.preprocessing.GrayImageRotator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import kotlin.math.floor

class RotationMapperTest {

    private val size = ImageSize(4, 2)
    private val point = Point(1f, 0.5f)

    @Test
    fun `no turn keeps the point`() {
        assertEquals(point, RotationMapper.rotatePoint(point, size, 0))
    }

    @Test
    fun `a quarter turn gives the hand-computed point`() {
        assertEquals(Point(1.5f, 1f), RotationMapper.rotatePoint(point, size, 90))
    }

    @Test
    fun `a half turn gives the hand-computed point`() {
        assertEquals(Point(3f, 1.5f), RotationMapper.rotatePoint(point, size, 180))
    }

    @Test
    fun `three quarter turns give the hand-computed point`() {
        assertEquals(Point(0.5f, 3f), RotationMapper.rotatePoint(point, size, 270))
    }

    @Test
    fun `two quarter turns equal a half turn`() {
        val once = RotationMapper.rotatePoint(point, size, 90)
        val twice = RotationMapper.rotatePoint(once, ImageSize(2, 4), 90)
        assertEquals(RotationMapper.rotatePoint(point, size, 180), twice)
    }

    @Test
    fun `rotated pixel centres land on the pixels the image rotator moves`() {
        val image = GrayImage(4, 2, intArrayOf(1, 2, 3, 4, 5, 6, 7, 8))
        listOf(90, 180, 270).forEach { degrees ->
            val rotated = GrayImageRotator.rotate(image, degrees)
            for (y in 0 until 2) {
                for (x in 0 until 4) {
                    val moved = RotationMapper.rotatePoint(Point(x + 0.5f, y + 0.5f), size, degrees)
                    val landed = rotated.pixelAt(floor(moved.x).toInt(), floor(moved.y).toInt())
                    assertEquals(image.pixelAt(x, y), landed)
                }
            }
        }
    }

    @Test
    fun `a box is turned with the hand-computed result`() {
        val box = Box(1f, 0f, 3f, 1f)
        assertEquals(box, RotationMapper.rotateBox(box, size, 0))
        assertEquals(Box(1f, 1f, 2f, 3f), RotationMapper.rotateBox(box, size, 90))
        assertEquals(Box(1f, 1f, 3f, 2f), RotationMapper.rotateBox(box, size, 180))
        assertEquals(Box(0f, 1f, 1f, 3f), RotationMapper.rotateBox(box, size, 270))
    }

    @Test
    fun `a face turns its box and both eyes`() {
        val face = MappedFace(Box(1f, 0f, 3f, 1f), Point(1f, 0.5f), Point(2f, 0.5f))
        val turned = RotationMapper.rotateFace(face, size, 90)
        assertEquals(Box(1f, 1f, 2f, 3f), turned.box)
        assertEquals(Point(1.5f, 1f), turned.leftEye)
        assertEquals(Point(1.5f, 2f), turned.rightEye)
    }

    @Test
    fun `a missing eye stays missing`() {
        val face = MappedFace(Box(1f, 0f, 3f, 1f), null, Point(2f, 0.5f))
        val turned = RotationMapper.rotateFace(face, size, 180)
        assertEquals(null, turned.leftEye)
        assertEquals(Point(2f, 1.5f), turned.rightEye)
    }

    @Test
    fun `quarter turns swap the size and the others keep it`() {
        assertEquals(size, RotationMapper.rotatedSize(size, 0))
        assertEquals(ImageSize(2, 4), RotationMapper.rotatedSize(size, 90))
        assertEquals(size, RotationMapper.rotatedSize(size, 180))
        assertEquals(ImageSize(2, 4), RotationMapper.rotatedSize(size, 270))
    }

    @Test
    fun `angles that are not quarter turns are rejected`() {
        listOf(-90, 45, 360).forEach {
            assertThrows(IllegalArgumentException::class.java) {
                RotationMapper.rotatePoint(point, size, it)
            }
            assertThrows(IllegalArgumentException::class.java) {
                RotationMapper.rotatedSize(size, it)
            }
        }
    }
}