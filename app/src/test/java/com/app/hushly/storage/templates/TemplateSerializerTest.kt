package com.app.hushly.storage.templates

import com.app.hushly.matching.EnrolledTemplates
import com.app.hushly.model.FeatureVector
import com.app.hushly.storage.result.StorageResult
import com.app.hushly.storage.result.successValue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.DataOutputStream

class TemplateSerializerTest {

    private val templates = EnrolledTemplates(
        listOf(fullVector(1f), fullVector(2f)),
        listOf(fullVector(3f)),
    )

    private fun payload(version: Int, childCount: Int, vectorSize: Int): ByteArray {
        val buffer = ByteArrayOutputStream()
        DataOutputStream(buffer).use {
            it.writeInt(version)
            it.writeInt(childCount)
            it.writeInt(vectorSize)
        }
        return buffer.toByteArray()
    }

    @Test
    fun `templates survive a round trip`() {
        val bytes = TemplateSerializer.serialize(templates)
        assertSameTemplates(templates, TemplateSerializer.deserialize(bytes).successValue())
    }

    @Test
    fun `the byte length matches the hand-computed layout`() {
        assertEquals(45_336, TemplateSerializer.serialize(templates).size)
    }

    @Test
    fun `truncated bytes fail`() {
        val bytes = TemplateSerializer.serialize(templates)
        val result = TemplateSerializer.deserialize(bytes.copyOf(bytes.size - 1))
        assertEquals(StorageResult.Failure, result)
    }

    @Test
    fun `extra bytes at the end fail`() {
        val bytes = TemplateSerializer.serialize(templates) + byteArrayOf(0)
        assertEquals(StorageResult.Failure, TemplateSerializer.deserialize(bytes))
    }

    @Test
    fun `an empty input fails`() {
        assertEquals(StorageResult.Failure, TemplateSerializer.deserialize(ByteArray(0)))
    }

    @Test
    fun `an unknown format version fails`() {
        val bytes = TemplateSerializer.serialize(templates)
        bytes[3] = 2
        assertEquals(StorageResult.Failure, TemplateSerializer.deserialize(bytes))
    }

    @Test
    fun `a child count above the limit fails`() {
        assertEquals(StorageResult.Failure, TemplateSerializer.deserialize(payload(1, 51, 0)))
    }

    @Test
    fun `a negative child count fails`() {
        assertEquals(StorageResult.Failure, TemplateSerializer.deserialize(payload(1, -1, 0)))
    }

    @Test
    fun `a person with no templates fails`() {
        assertEquals(StorageResult.Failure, TemplateSerializer.deserialize(payload(1, 0, 0)))
    }

    @Test
    fun `a vector of the wrong size fails`() {
        assertEquals(StorageResult.Failure, TemplateSerializer.deserialize(payload(1, 1, 5)))
    }

    @Test
    fun `serializing a vector of the wrong size is rejected`() {
        val wrongSize = EnrolledTemplates(
            listOf(FeatureVector(floatArrayOf(1f))),
            listOf(fullVector(1f)),
        )
        assertThrows(IllegalArgumentException::class.java) { TemplateSerializer.serialize(wrongSize) }
    }

    @Test
    fun `serializing more than 50 templates for one person is rejected`() {
        val tooMany = EnrolledTemplates(List(51) { fullVector(1f) }, listOf(fullVector(1f)))
        assertThrows(IllegalArgumentException::class.java) { TemplateSerializer.serialize(tooMany) }
    }

    @Test
    fun `exactly 50 templates for one person are accepted`() {
        val atLimit = EnrolledTemplates(List(50) { fullVector(1f) }, listOf(fullVector(1f)))
        val bytes = TemplateSerializer.serialize(atLimit)
        assertEquals(50, TemplateSerializer.deserialize(bytes).successValue().child.size)
    }
}