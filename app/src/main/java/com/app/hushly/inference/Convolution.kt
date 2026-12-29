package com.app.hushly.inference

import java.util.concurrent.Callable
import java.util.concurrent.ExecutorService

/** Sizes of one square convolution. Channels are split into [groups]. */
internal class ConvSpec(val stride: Int, val padding: Int, val groups: Int)

/** A two dimensional convolution of a 1 x channels x height x width tensor. */
internal class Convolution(private val pool: ExecutorService) {

    /** The output channels are shared between the threads of the pool. */
    fun apply(input: Tensor, weights: Tensor, spec: ConvSpec): Tensor {
        val channels = weights.shape[0]
        val kernel = weights.shape[2]
        val height = (input.shape[2] + 2 * spec.padding - kernel) / spec.stride + 1
        val width = (input.shape[3] + 2 * spec.padding - kernel) / spec.stride + 1
        val shape = intArrayOf(1, channels, height, width)
        val output = Tensor(shape, FloatArray(channels * height * width))
        val tasks = (0 until channels).map { channel ->
            Callable { fill(input, weights, spec, output, channel) }
        }
        pool.invokeAll(tasks).forEach { it.get() }
        return output
    }

    private fun fill(input: Tensor, weights: Tensor, spec: ConvSpec, output: Tensor, out: Int) {
        val perGroup = weights.shape[1]
        val kernel = weights.shape[2]
        val group = out / (weights.shape[0] / spec.groups)
        for (index in 0 until perGroup) {
            val channel = group * perGroup + index
            for (ky in 0 until kernel) {
                for (kx in 0 until kernel) {
                    val row = (out * perGroup + index) * kernel + ky
                    val weight = weights.data[row * kernel + kx]
                    val offsetY = ky - spec.padding
                    val offsetX = kx - spec.padding
                    add(input, channel, weight, offsetY, offsetX, spec, output, out)
                }
            }
        }
    }

    /** Adds one input channel, moved by the offset and scaled by [weight], to one output. */
    private fun add(
        input: Tensor,
        channel: Int,
        weight: Float,
        offsetY: Int,
        offsetX: Int,
        spec: ConvSpec,
        output: Tensor,
        out: Int,
    ) {
        val inHeight = input.shape[2]
        val inWidth = input.shape[3]
        val height = output.shape[2]
        val width = output.shape[3]
        val first = if (offsetX < 0) (-offsetX + spec.stride - 1) / spec.stride else 0
        val last = minOf(width - 1, (inWidth - 1 - offsetX) / spec.stride)
        for (y in 0 until height) {
            val row = y * spec.stride + offsetY
            if (row < 0 || row >= inHeight) continue
            var from = (channel * inHeight + row) * inWidth + first * spec.stride + offsetX
            val start = (out * height + y) * width
            for (to in start + first..start + last) {
                output.data[to] += weight * input.data[from]
                from += spec.stride
            }
        }
    }
}
