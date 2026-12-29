package com.app.hushly.inference

import java.util.concurrent.ExecutorService

/** Runs a [model] on one input. It supports only the steps that SFace uses. */
internal class Network(private val model: OnnxModel, pool: ExecutorService) {

    private val convolution = Convolution(pool)

    /**
     * Returns the output of the last step for an [image] of 1 x 3 x 112 x 112.
     *
     * @throws IllegalArgumentException if the model has an unsupported step
     */
    fun run(image: Tensor): Tensor {
        val values = HashMap<String, Tensor>(model.weights)
        values["data"] = image
        var last = image
        for (node in model.nodes) {
            val inputs = node.inputs.map { requireNotNull(values[it]) { "Missing $it" } }
            last = step(node, inputs)
            values[node.output] = last
        }
        return last
    }

    private fun step(node: Node, inputs: List<Tensor>): Tensor = when (node.type) {
        "Conv" -> convolution.apply(inputs[0], inputs[1], spec(node))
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
