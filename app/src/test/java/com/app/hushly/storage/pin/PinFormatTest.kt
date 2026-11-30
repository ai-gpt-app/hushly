package com.app.hushly.storage.pin

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinFormatTest {

    private fun isValid(text: String) = PinFormat.isValid(text.toCharArray())

    @Test
    fun `four digits are valid`() = assertTrue(isValid("1234"))

    @Test
    fun `twelve digits are valid`() = assertTrue(isValid("123456789012"))

    @Test
    fun `three digits are too short`() = assertFalse(isValid("123"))

    @Test
    fun `thirteen digits are too long`() = assertFalse(isValid("1234567890123"))

    @Test
    fun `an empty PIN is invalid`() = assertFalse(isValid(""))

    @Test
    fun `letters are invalid`() = assertFalse(isValid("12a4"))

    @Test
    fun `spaces are invalid`() = assertFalse(isValid("12 34"))

    @Test
    fun `digits from other scripts are invalid`() = assertFalse(isValid("\u0661\u0662\u0663\u0664"))
}