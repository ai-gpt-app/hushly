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
