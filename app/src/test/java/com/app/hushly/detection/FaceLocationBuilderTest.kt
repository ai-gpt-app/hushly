package com.app.hushly.detection

import com.app.hushly.camera.ImageSize
import com.app.hushly.model.EyePair
import com.app.hushly.model.FaceLocation
import com.app.hushly.model.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FaceLocationBuilderTest {

    private val image = ImageSize(100, 100)
    private val box = Box(20f, 20f, 70f, 80f)

    private fun build(box: Box, left: Point? = null, right: Point? = null) =
        FaceLocationBuilder.build(box, left, right, image)

    @Test
    fun `a plain box becomes a location without eyes`() {
        assertEquals(FaceLocation(20, 20, 50, 60), build(box))
    }

    @Test
    fun `edges are rounded outwards`() {
        assertEquals(
            FaceLocation(20, 20, 51, 61),
            build(Box(20.4f, 20.6f, 70.2f, 80.1f)),
        )
    }

    @Test
    fun `a box touching all four edges is accepted`() {
        assertEquals(FaceLocation(0, 0, 100, 100), build(Box(0f, 0f, 100f, 100f)))
    }

    @Test
    fun `a face narrower than a fifth of the image is refused`() {
        assertNull(build(Box(10f, 10f, 29f, 60f)))
    }

    @Test
    fun `a face exactly a fifth of the image wide is accepted`() {
        assertEquals(FaceLocation(10, 10, 20, 50), build(Box(10f, 10f, 30f, 60f)))
    }

    @Test
    fun `a box reaching past any edge is refused`() {
        assertNull(build(Box(-0.5f, 10f, 40f, 60f)))
        assertNull(build(Box(10f, -0.5f, 60f, 60f)))
        assertNull(build(Box(10f, 10f, 100.5f, 60f)))
        assertNull(build(Box(10f, 10f, 60f, 100.5f)))
    }

    @Test
    fun `level eyes inside the box are kept`() {
        val location = build(box, Point(35f, 40f), Point(55f, 40f))
        assertEquals(
            FaceLocation(20, 20, 50, 60, EyePair(Point(35f, 40f), Point(55f, 40f))),
            location,
        )
    }

    @Test
    fun `eyes given the other way round are put in order by x`() {
        val location = build(box, Point(55f, 40f), Point(35f, 40f))
        assertEquals(
            FaceLocation(20, 20, 50, 60, EyePair(Point(35f, 40f), Point(55f, 40f))),
            location,
        )
    }

    @Test
    fun `eyes exactly a fifth of the box width apart are kept`() {
        val location = build(box, Point(40f, 40f), Point(50f, 40f))
        assertEquals(EyePair(Point(40f, 40f), Point(50f, 40f)), location?.eyes)
    }

    @Test
    fun `eyes closer than a fifth of the box width are dropped`() {
        assertNull(build(box, Point(40f, 40f), Point(49.9f, 40f))?.eyes)
    }

    @Test
    fun `eyes at the same position are dropped without an error`() {
        assertEquals(FaceLocation(20, 20, 50, 60), build(box, Point(45f, 40f), Point(45f, 40f)))
    }

    @Test
    fun `one missing eye drops both`() {
        assertEquals(FaceLocation(20, 20, 50, 60), build(box, Point(35f, 40f), null))
        assertEquals(FaceLocation(20, 20, 50, 60), build(box, null, Point(55f, 40f)))
    }

    @Test
    fun `an eye outside the box drops both`() {
        assertEquals(FaceLocation(20, 20, 50, 60), build(box, Point(35f, 40f), Point(75f, 40f)))
    }

    @Test
    fun `an eye that is not a number drops both`() {
        assertEquals(
            FaceLocation(20, 20, 50, 60),
            build(box, Point(Float.NaN, 40f), Point(55f, 40f)),
        )
    }

    @Test
    fun `a tilted face that still fits when levelled keeps its eyes`() {
        val location = build(Box(20f, 20f, 80f, 80f), Point(35f, 50f), Point(65f, 55f))
        assertEquals(EyePair(Point(35f, 50f), Point(65f, 55f)), location?.eyes)
    }

    @Test
    fun `a tilted face that would not fit when levelled falls back to the plain box`() {
        val location = build(Box(0f, 0f, 100f, 100f), Point(10f, 50f), Point(90f, 60f))
        assertEquals(FaceLocation(0, 0, 100, 100), location)
    }
}