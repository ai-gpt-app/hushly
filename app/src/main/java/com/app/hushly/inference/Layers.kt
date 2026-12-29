package com.app.hushly.inference

import kotlin.math.sqrt

/** The simpler steps of a network. Each returns a new tensor. */
internal object Layers {

    /** Scales and shifts each channel with the statistics learned in training. */
    fun normalise(
        input: Tensor,
        scale: Tensor,
        bias: Tensor,
        mean: Tensor,
        variance: Tensor,
        epsilon: Float,
    ): Tensor = perChannel(input) { channel, value ->
        val spread = sqrt(variance.data[channel] + epsilon)
        (value - mean.data[channel]) / spread * scale.data[channel] + bias.data[channel]
    }

    /** Keeps positive values and scales negative ones by the channel's slope. */
    fun parametricRelu(input: Tensor, slope: Tensor): Tensor = perChannel(input) { channel, value ->
        if (value >= 0f) value else value * slope.data[if (slope.data.size == 1) 0 else channel]
    }

    /** A fully connected layer. [weights] is outputs x inputs. */
    fun dense(input: Tensor, weights: Tensor, bias: Tensor): Tensor {
        val (outputs, inputs) = weights.shape[0] to weights.shape[1]
        require(input.data.size == inputs) { "Wrong input size" }
        val result = FloatArray(outputs) { out ->
            var sum = bias.data[out]
            for (i in 0 until inputs) sum += weights.data[out * inputs + i] * input.data[i]
            sum
        }
        return Tensor(intArrayOf(1, outputs), result)
    }

    /** Adds one number to each channel. Without a [bias] the input is returned. */
    fun addBias(input: Tensor, bias: Tensor?): Tensor =
        if (bias == null) input else perChannel(input) { channel, value ->
            value + bias.data[channel]
        }

    fun sum(first: Tensor, second: Tensor): Tensor {
        require(first.data.size == second.data.size) { "Sizes differ" }
        return Tensor(first.shape, FloatArray(first.data.size) { first.data[it] + second.data[it] })
    }

    /** Keeps the largest of each 2 x 2 block. */
    fun maxPool(input: Tensor): Tensor {
        val (_, channels, height, width) = input.shape
        val result = FloatArray(channels * (height / 2) * (width / 2))
        var to = 0
        for (channel in 0 until channels) {
            for (y in 0 until height / 2) {
                for (x in 0 until width / 2) {
                    val at = (channel * height + 2 * y) * width + 2 * x
                    val top = maxOf(input.data[at], input.data[at + 1])
                    val bottom = maxOf(input.data[at + width], input.data[at + width + 1])
                    result[to++] = maxOf(top, bottom)
                }
            }
        }
        return Tensor(intArrayOf(1, channels, height / 2, width / 2), result)
    }

    /** Doubles height and width by repeating each value. */
    fun doubleSize(input: Tensor): Tensor {
        val (_, channels, height, width) = input.shape
        val result = FloatArray(input.data.size * 4)
        var to = 0
        for (channel in 0 until channels) {
            for (y in 0 until height * 2) {
                for (x in 0 until width * 2) {
                    result[to++] = input.data[(channel * height + y / 2) * width + x / 2]
                }
            }
        }
        return Tensor(intArrayOf(1, channels, height * 2, width * 2), result)
    }

    /** Reorders 1 x channels x height x width so that each position's channels are together. */
    fun channelsLast(input: Tensor): Tensor {
        val channels = input.shape[1]
        val positions = input.data.size / channels
        val result = FloatArray(input.data.size) {
            input.data[(it % channels) * positions + it / channels]
        }
        return Tensor(intArrayOf(1, positions, channels), result)
    }

    /** Applies [change] to every value, telling it the channel the value belongs to. */
    private inline fun perChannel(input: Tensor, change: (Int, Float) -> Float): Tensor {
        val channels = input.shape[1]
        val size = input.data.size / channels
        val result = FloatArray(input.data.size)
        for (channel in 0 until channels) {
            for (i in channel * size until (channel + 1) * size) {
                result[i] = change(channel, input.data[i])
            }
        }
        return Tensor(input.shape, result)
    }
}
