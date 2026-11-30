package com.app.hushly.storage.templates

import com.app.hushly.config.Config
import com.app.hushly.matching.EnrolledTemplates
import com.app.hushly.model.FeatureVector
import com.app.hushly.storage.result.StorageResult
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException

/**
 * Turns enrolled templates into bytes and back. Only feature vectors are written, never
 * photos. Layout: format version, then the child set and the parent set. Each set is a
 * count followed by vectors, and each vector is its size followed by its values.
 */
internal object TemplateSerializer {

    /**
     * Returns the bytes for [templates].
     *
     * @throws IllegalArgumentException if a person has more than
     *     [Config.MAX_STORED_TEMPLATES_PER_PERSON] vectors, or a vector is not
     *     [Config.FEATURE_VECTOR_SIZE] long
     */
    fun serialize(templates: EnrolledTemplates): ByteArray {
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use { output ->
            output.writeInt(Config.TEMPLATE_FORMAT_VERSION)
            writeSet(output, templates.child)
            writeSet(output, templates.parent)
        }
        return buffer.toByteArray()
    }

    /** Returns the templates stored in [bytes], or Failure if the bytes are not valid. */
    fun deserialize(bytes: ByteArray): StorageResult<EnrolledTemplates> = try {
        DataInputStream(ByteArrayInputStream(bytes)).use { readTemplates(it) }
    } catch (error: IOException) {
        StorageResult.Failure
    } catch (error: IllegalArgumentException) {
        StorageResult.Failure
    }

    private fun writeSet(output: DataOutputStream, vectors: List<FeatureVector>) {
        require(vectors.size <= Config.MAX_STORED_TEMPLATES_PER_PERSON) { "Too many templates" }
        output.writeInt(vectors.size)
        vectors.forEach { writeVector(output, it) }
    }

    private fun writeVector(output: DataOutputStream, vector: FeatureVector) {
        require(vector.size == Config.FEATURE_VECTOR_SIZE) { "Unexpected vector size" }
        output.writeInt(vector.size)
        for (index in 0 until vector.size) output.writeFloat(vector.valueAt(index))
    }

    private fun readTemplates(input: DataInputStream): StorageResult<EnrolledTemplates> {
        if (input.readInt() != Config.TEMPLATE_FORMAT_VERSION) return StorageResult.Failure
        val child = readSet(input)
        val parent = readSet(input)
        if (input.available() != 0) return StorageResult.Failure
        return StorageResult.Success(EnrolledTemplates(child, parent))
    }

    private fun readSet(input: DataInputStream): List<FeatureVector> {
        val count = input.readInt()
        require(count in 0..Config.MAX_STORED_TEMPLATES_PER_PERSON) { "Bad template count" }
        return List(count) { readVector(input) }
    }

    private fun readVector(input: DataInputStream): FeatureVector {
        require(input.readInt() == Config.FEATURE_VECTOR_SIZE) { "Bad vector size" }
        return FeatureVector(FloatArray(Config.FEATURE_VECTOR_SIZE) { input.readFloat() })
    }
}