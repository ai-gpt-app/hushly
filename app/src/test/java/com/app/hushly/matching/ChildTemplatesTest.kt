package com.app.hushly.matching

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class ChildTemplatesTest {

    @Test
    fun `keeps all samples`() {
        val templates = ChildTemplates(listOf(vectorOf(1f), vectorOf(2f), vectorOf(3f)))
        assertEquals(3, templates.samples.size)
    }

    @Test
    fun `is not changed when the source list changes later`() {
        val source = mutableListOf(vectorOf(1f))
        val templates = ChildTemplates(source)
        source.add(vectorOf(5f))
        assertEquals(1, templates.samples.size)
    }

    @Test
    fun `rejects an empty list`() {
        assertThrows(IllegalArgumentException::class.java) { ChildTemplates(emptyList()) }
    }
}