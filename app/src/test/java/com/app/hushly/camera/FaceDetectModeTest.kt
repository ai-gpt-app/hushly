package com.app.hushly.camera

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FaceDetectModeTest {

    @Test
    fun `full is preferred over simple and off`() {
        assertEquals(2, FaceDetectMode.best(intArrayOf(0, 1, 2)))
    }

    @Test
    fun `the order of the list does not matter`() {
        assertEquals(2, FaceDetectMode.best(intArrayOf(2, 0, 1)))
    }

    @Test
    fun `simple is used when full is missing`() {
        assertEquals(1, FaceDetectMode.best(intArrayOf(0, 1)))
    }

    @Test
    fun `only off gives off`() {
        assertEquals(0, FaceDetectMode.best(intArrayOf(0)))
    }

    @Test
    fun `an empty list gives off`() {
        assertEquals(0, FaceDetectMode.best(IntArray(0)))
    }

    @Test
    fun `only full gives full`() {
        assertEquals(2, FaceDetectMode.best(intArrayOf(2)))
    }

    @Test
    fun `off is not enabled and the others are`() {
        assertFalse(FaceDetectMode.isEnabled(0))
        assertTrue(FaceDetectMode.isEnabled(1))
        assertTrue(FaceDetectMode.isEnabled(2))
    }
}