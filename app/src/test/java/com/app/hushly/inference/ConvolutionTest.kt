package com.app.hushly.inference

import java.util.concurrent.Executors
import org.junit.Assert.assertArrayEquals
import org.junit.Test

class ConvolutionTest {

    private val convolution = Convolution(Executors.newSingleThreadExecutor())
    private val image = Tensor(intArrayOf(1, 1, 3, 3), FloatArray(9) { it + 1f })
    private val ones = Tensor(intArrayOf(1, 1, 3, 3), FloatArray(9) { 1f })

    @Test
    fun `padding and stride sum the right neighbourhoods`() {
        val result = convolution.apply(image, ones, ConvSpec(2, 1, 1))
        assertArrayEquals(floatArrayOf(12f, 16f, 24f, 28f), result.data, 0f)
    }
}
