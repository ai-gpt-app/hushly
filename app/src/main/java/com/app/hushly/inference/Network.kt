package com.app.hushly.inference

import java.util.concurrent.ExecutorService
import kotlin.math.exp

/** Runs a [model] on one input. It supports only the steps that SFace uses. */
internal class Network(private val model: OnnxModel, pool: ExecutorService) {

    private val convolution = Convolution(pool)

    /**
     * Returns the output of the last step for an [image] of 1 x 3 x 112 x 112.
     *
     * @throws IllegalArgumentException if the model has an unsupported step
     */
    fun run(image: Tensor): Tensor =
        requireNotNull(runAll("data", image)[model.nodes.last().output])

    /**
     * Runs every step on [image], given to the input called [inputName], and returns the
     * result of each step by name.
     */
    fun runAll(inputName: String, image: Tensor): Map<String, Tensor> {
        val values = HashMap<String, Tensor>(model.weights)
        values[inputName] = image
        for (node in model.nodes) {
            val inputs = node.inputs.filter { it.isNotEmpty() }
                .map { requireNotNull(values[it]) { "Missing $it" } }
            values[node.output] = step(node, inputs)
        }
        return values
    }

    private fun step(node: Node, inputs: List<Tensor>): Tensor = when (node.type) {
        "Conv" -> Layers.addBias(
            convolution.apply(inputs[0], inputs[1], spec(node)),
            inputs.getOrNull(2),
        )
        "Relu" -> each(inputs[0]) { maxOf(it, 0f) }
        "Sigmoid" -> each(inputs[0]) { 1f / (1f + exp(-it)) }
        "Add" -> Layers.sum(inputs[0], inputs[1])
        "MaxPool" -> Layers.maxPool(inputs[0])
        "Resize" -> Layers.doubleSize(inputs[0])
        "Transpose" -> Layers.channelsLast(inputs[0])
        "Reshape" -> inputs[0]
        "BatchNormalization" ->
            Layers.normalise(inputs[0], inputs[1], inputs[2], inputs[3], inputs[4], node.epsilon)
        "PRelu" -> Layers.parametricRelu(inputs[0], inputs[1])
        "Gemm" -> Layers.dense(inputs[0], inputs[1], inputs[2])
        "Sub" -> each(inputs[0]) { it - inputs[1].data[0] }
        "Mul" -> each(inputs[0]) { it * inputs[1].data[0] }
        "Dropout", "Flatten" -> inputs[0]
        else -> throw IllegalArgumentException("Unsupported step ${node.type}")
    }

    private fun spec(node: Node): ConvSpec = ConvSpec(
        stride = node.numbers["strides"]?.first()?.toInt() ?: 1,
        padding = node.numbers["pads"]?.first()?.toInt() ?: 0,
        groups = node.numbers["group"]?.first()?.toInt() ?: 1,
    )

    private inline fun each(input: Tensor, change: (Float) -> Float): Tensor =
        Tensor(input.shape, FloatArray(input.data.size) { change(input.data[it]) })
}
