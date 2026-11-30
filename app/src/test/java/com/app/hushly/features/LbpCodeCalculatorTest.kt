package com.app.hushly.features

import com.app.hushly.model.GrayImage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LbpCodeCalculatorTest {

    private fun image3x3(vararg pixels: Int) = GrayImage(3, 3, pixels)

    private fun codeOfCentre(image: GrayImage) = LbpCodeCalculator.codeAt(image, 1, 1)

    @Test
    fun `flat image sets every bit`() {
        assertEquals(255, codeOfCentre(image3x3(5, 5, 5, 5, 5, 5, 5, 5, 5)))
    }

    @Test
    fun `brighter centre sets no bit`() {
        assertEquals(0, codeOfCentre(image3x3(0, 0, 0, 0, 10, 0, 0, 0, 0)))
    }

    @Test
    fun `top-left neighbour is bit 0`() {
        assertEquals(1, codeOfCentre(image3x3(9, 0, 0, 0, 5, 0, 0, 0, 0)))
    }

    @Test
    fun `top neighbour is bit 1`() {
        assertEquals(2, codeOfCentre(image3x3(0, 9, 0, 0, 5, 0, 0, 0, 0)))
    }

    @Test
    fun `right neighbour is bit 3`() {
        assertEquals(8, codeOfCentre(image3x3(0, 0, 0, 0, 5, 9, 0, 0, 0)))
    }

    @Test
    fun `bottom-right neighbour is bit 4`() {
        assertEquals(16, codeOfCentre(image3x3(0, 0, 0, 0, 5, 0, 0, 0, 9)))
    }

    @Test
    fun `left neighbour is bit 7`() {
        assertEquals(128, codeOfCentre(image3x3(0, 0, 0, 9, 5, 0, 0, 0, 0)))
    }

    @Test
    fun `neighbour equal to the centre sets its bit`() {
        assertEquals(1, codeOfCentre(image3x3(5, 0, 0, 0, 5, 0, 0, 0, 0)))
    }

    @Test
    fun `neighbour one below the centre does not set its bit`() {
        assertEquals(0, codeOfCentre(image3x3(4, 0, 0, 0, 5, 0, 0, 0, 0)))
    }

    @Test
    fun `mixed neighbours give the hand-computed code`() {
        assertEquals(173, codeOfCentre(image3x3(6, 2, 7, 8, 5, 5, 3, 9, 1)))
    }

    @Test
    fun `works away from the image origin`() {
        val image = GrayImage(4, 3, intArrayOf(0, 9, 0, 0, 0, 9, 5, 0, 0, 9, 0, 0))
        assertEquals(193, LbpCodeCalculator.codeAt(image, 2, 1))
    }

    @Test
    fun `rejects a pixel on the left border`() {
        val image = image3x3(0, 0, 0, 0, 0, 0, 0, 0, 0)
        assertThrows(IllegalArgumentException::class.java) {
            LbpCodeCalculator.codeAt(image, 0, 1)
        }
    }

    @Test
    fun `rejects a pixel on the bottom border`() {
        val image = image3x3(0, 0, 0, 0, 0, 0, 0, 0, 0)
        assertThrows(IllegalArgumentException::class.java) {
            LbpCodeCalculator.codeAt(image, 1, 2)
        }
    }

    @Test
    fun `rejects any pixel of an image smaller than 3x3`() {
        val image = GrayImage(2, 2, intArrayOf(1, 2, 3, 4))
        assertThrows(IllegalArgumentException::class.java) {
            LbpCodeCalculator.codeAt(image, 1, 1)
        }
    }
}