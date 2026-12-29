package com.app.hushly.inference

import java.nio.ByteBuffer
import java.nio.ByteOrder

/** One step of a network. [numbers] holds its whole number settings. */
internal class Node(
    val type: String,
    val inputs: List<String>,
    val output: String,
    val numbers: Map<String, List<Long>>,
    val epsilon: Float,
)

/** The steps and trained weights of an ONNX file. */
internal class OnnxModel(val nodes: List<Node>, val weights: Map<String, Tensor>) {

    companion object {

        /** @throws IllegalArgumentException if [bytes] is not a supported model */
        fun parse(bytes: ByteArray): OnnxModel {
            val model = ProtoReader(bytes)
            while (model.next()) {
                if (model.field == GRAPH) return graph(model.message()) else model.skip()
            }
            throw IllegalArgumentException("No graph in the model")
        }

        private fun graph(reader: ProtoReader): OnnxModel {
            val nodes = mutableListOf<Node>()
            val weights = HashMap<String, Tensor>()
            while (reader.next()) {
                when (reader.field) {
                    NODE -> nodes.add(node(reader.message()))
                    INITIALIZER -> tensor(reader.message()).let { weights[it.first] = it.second }
                    else -> reader.skip()
                }
            }
            return OnnxModel(nodes, weights)
        }

        private fun node(reader: ProtoReader): Node {
            val inputs = mutableListOf<String>()
            val numbers = HashMap<String, List<Long>>()
            var output = ""
            var type = ""
            var epsilon = DEFAULT_EPSILON
            while (reader.next()) {
                when (reader.field) {
                    1 -> inputs.add(reader.text())
                    2 -> output = reader.text()
                    4 -> type = reader.text()
                    5 -> attribute(reader.message(), numbers)?.let { epsilon = it }
                    else -> reader.skip()
                }
            }
            return Node(type, inputs, output, numbers, epsilon)
        }

        /** Stores whole numbers into [numbers]. Returns the value of an epsilon setting. */
        private fun attribute(
            reader: ProtoReader,
            numbers: MutableMap<String, List<Long>>,
        ): Float? {
            var name = ""
            var decimal: Float? = null
            val values = mutableListOf<Long>()
            while (reader.next()) {
                when (reader.field) {
                    1 -> name = reader.text()
                    2 -> decimal = fixedFloat(reader)
                    3, 8 -> reader.longs(values)
                    else -> reader.skip()
                }
            }
            numbers[name] = values
            return decimal.takeIf { name == "epsilon" }
        }

        /** A decimal setting is four bytes. The field is skipped after reading them. */
        private fun fixedFloat(reader: ProtoReader): Float {
            val start = reader.peek(Float.SIZE_BYTES)
            reader.skip()
            return ByteBuffer.wrap(start).order(ByteOrder.LITTLE_ENDIAN).float
        }

        private fun tensor(reader: ProtoReader): Pair<String, Tensor> {
            val dims = mutableListOf<Long>()
            var name = ""
            var raw = ByteArray(0)
            var type = FLOAT_TYPE
            while (reader.next()) {
                when (reader.field) {
                    1 -> reader.longs(dims)
                    2 -> type = reader.varint()
                    4, 9 -> raw = reader.message().remaining()
                    8 -> name = reader.text()
                    else -> reader.skip()
                }
            }
            // Whole number tensors only hold shapes, which this runner does not need.
            if (type != FLOAT_TYPE) return name to Tensor(intArrayOf(0), FloatArray(0))
            val floats = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asFloatBuffer()
            val data = FloatArray(floats.remaining()).also { floats.get(it) }
            val shape = dims.map { it.toInt() }.toIntArray()
            require(data.size == shape.fold(1, Int::times)) { "Unsupported weights: $name" }
            return name to Tensor(shape, data)
        }

        private const val GRAPH = 7
        private const val FLOAT_TYPE = 1L
        private const val NODE = 1
        private const val INITIALIZER = 5
        private const val DEFAULT_EPSILON = 1e-5f
    }
}
