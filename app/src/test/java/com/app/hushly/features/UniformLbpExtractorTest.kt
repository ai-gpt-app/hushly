package com.app.hushly.features

import com.app.hushly.model.FeatureVector
import com.app.hushly.model.GrayImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class UniformLbpExtractorTest {

    private val extractor = UniformLbpExtractor()
    private val binsPerCell = 59

    private fun flatImage(width: Int, height: Int) =
        GrayImage(width, height, IntArray(width * height) { 5 })

    private fun valueOf(vector: FeatureVector, cell: Int, bin: Int) =
        vector.valueAt(cell * binsPerCell + bin)

    private fun sumOfCell(vector: FeatureVector, cell: Int): Double =
        (0 until binsPerCell).sumOf { valueOf(vector, cell, it).toDouble() }

    private fun sumOfAll(vector: FeatureVector): Double =
        (0 until vector.size).sumOf { vector.valueAt(it).toDouble() }

    @Test
    fun `vector has 64 cells of 59 bins`() {
        assertEquals(3776, extractor.extract(flatImage(128, 128)).size)
    }

    @Test
    fun `flat image puts every pixel in bin 57 of every cell`() {
        val vector = extractor.extract(flatImage(128, 128))
        assertEquals(1f, valueOf(vector, 0, 57), 0f)
        assertEquals(1f, valueOf(vector, 63, 57), 0f)
        assertEquals(0f, valueOf(vector, 0, 0), 0f)
    }

    @Test
    fun `single usable pixel lands in cell 0 with its hand-computed bin`() {
        val image = GrayImage(3, 3, intArrayOf(6, 2, 7, 8, 5, 5, 3, 9, 1))
        val vector = extractor.extract(image)
        assertEquals(1f, valueOf(vector, 0, 58), 0f)
        assertEquals(0f, valueOf(vector, 0, 57), 0f)
    }

    @Test
    fun `cells without pixels are all zeros`() {
        val vector = extractor.extract(flatImage(3, 3))
        assertEquals(0.0, sumOfCell(vector, 1), 0.0)
        assertEquals(0.0, sumOfCell(vector, 63), 0.0)
        assertEquals(1.0, sumOfAll(vector), 0.0)
    }

    @Test
    fun `usable pixels are spread over the grid in proportion`() {
        val vector = extractor.extract(flatImage(10, 3))
        assertEquals(1f, valueOf(vector, 0, 57), 0f)
        assertEquals(1f, valueOf(vector, 7, 57), 0f)
        assertEquals(0.0, sumOfCell(vector, 8), 0.0)
    }

    @Test
    fun `every filled cell sums to one`() {
        val pixels = IntArray(128 * 128) { ((it % 128) * 7 + (it / 128) * 13) % 256 }
        val vector = extractor.extract(GrayImage(128, 128, pixels))
        assertEquals(1.0, sumOfCell(vector, 0), 1e-5)
        assertEquals(1.0, sumOfCell(vector, 35), 1e-5)
        assertEquals(64.0, sumOfAll(vector), 1e-3)
    }

    @Test
    fun `the same image gives the same vector`() {
        val image = flatImage(20, 20)
        val first = extractor.extract(image)
        val second = extractor.extract(image)
        assertEquals(sumOfAll(first), sumOfAll(second), 0.0)
        assertEquals(valueOf(first, 5, 57), valueOf(second, 5, 57), 0f)
    }

    @Test
    fun `rejects an image narrower than 3 pixels`() {
        assertThrows(IllegalArgumentException::class.java) {
            extractor.extract(GrayImage(2, 5, IntArray(10)))
        }
    }

    @Test
    fun `rejects an image shorter than 3 pixels`() {
        assertThrows(IllegalArgumentException::class.java) {
            extractor.extract(GrayImage(5, 2, IntArray(10)))
        }
    }
}