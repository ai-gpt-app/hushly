package com.app.hushly.inference

/** Reads the fields of one message in Protocol Buffers form, the form of ONNX files. */
internal class ProtoReader(
    private val bytes: ByteArray,
    private var position: Int = 0,
    private val end: Int = bytes.size,
) {

    /** Number of the field read last. */
    var field = 0
        private set

    private var wireType = 0

    /** Moves to the next field. Returns false at the end of the message. */
    fun next(): Boolean {
        if (position >= end) return false
        val key = varint()
        field = (key ushr TYPE_BITS).toInt()
        wireType = (key and TYPE_MASK).toInt()
        return true
    }

    /** Reads a whole number. */
    fun varint(): Long {
        var value = 0L
        var shift = 0
        do {
            val byte = bytes[position++].toInt()
            value = value or ((byte and LOW_BITS).toLong() shl shift)
            shift += SHIFT
        } while (byte and MORE != 0)
        return value
    }

    /** Reads a nested message without copying it. */
    fun message(): ProtoReader {
        val length = varint().toInt()
        require(length >= 0 && position + length <= end) { "Damaged model file" }
        val nested = ProtoReader(bytes, position, position + length)
        position += length
        return nested
    }

    /** Returns everything left in this message. */
    fun remaining(): ByteArray = bytes.copyOfRange(position, end).also { position = end }

    fun text(): String = message().remaining().decodeToString()

    /** Reads repeated whole numbers, written either packed or one at a time. */
    fun longs(into: MutableList<Long>) {
        if (wireType != LENGTH) {
            into.add(varint())
            return
        }
        val packed = message()
        while (packed.position < packed.end) into.add(packed.varint())
    }

    /** Returns the next [count] bytes without moving. */
    fun peek(count: Int): ByteArray = bytes.copyOfRange(position, position + count)

    /** Passes over the current field. */
    fun skip() {
        when (wireType) {
            VARINT -> varint()
            FIXED64 -> position += Long.SIZE_BYTES
            LENGTH -> message()
            FIXED32 -> position += Int.SIZE_BYTES
            else -> throw IllegalArgumentException("Unknown field type $wireType")
        }
    }

    private companion object {
        const val VARINT = 0
        const val FIXED64 = 1
        const val LENGTH = 2
        const val FIXED32 = 5
        const val TYPE_BITS = 3
        const val TYPE_MASK = 7L
        const val LOW_BITS = 0x7F
        const val MORE = 0x80
        const val SHIFT = 7
    }
}
