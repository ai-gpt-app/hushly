package com.app.hushly.matching

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EnrolledTemplatesTest {

    @Test
    fun `keeps both lists`() {
        val templates = EnrolledTemplates(listOf(vectorOf(1f)), listOf(vectorOf(2f), vectorOf(3f)))
        assertEquals(1, templates.child.size)
        assertEquals(2, templates.parent.size)
    }

    @Test
    fun `is not changed when the source list changes later`() {
        val source = mutableListOf(vectorOf(1f))
        val templates = EnrolledTemplates(source, listOf(vectorOf(2f)))
        source.add(vectorOf(5f))
        assertEquals(1, templates.child.size)
    }

    @Test
    fun `rejects an empty child list`() {
        assertThrows(IllegalArgumentException::class.java) {
            EnrolledTemplates(emptyList(), listOf(vectorOf(1f)))
        }
    }

    @Test
    fun `rejects an empty parent list`() {
        assertThrows(IllegalArgumentException::class.java) {
            EnrolledTemplates(listOf(vectorOf(1f)), emptyList())
        }
    }
}