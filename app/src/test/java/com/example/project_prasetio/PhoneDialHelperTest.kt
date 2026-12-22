package com.example.project_prasetio

import com.example.project_prasetio.util.PhoneDialHelper
import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneDialHelperTest {

    @Test
    fun `sanitizePhoneNumber strips dashes and spaces`() {
        assertEquals("081234567890", PhoneDialHelper.sanitizePhoneNumber("0812-3456-7890"))
    }

    @Test
    fun `sanitizePhoneNumber preserves international plus sign`() {
        assertEquals("+6281398765432", PhoneDialHelper.sanitizePhoneNumber("+62 813-9876-5432"))
    }

    @Test
    fun `sanitizePhoneNumber keeps short emergency numbers`() {
        assertEquals("112", PhoneDialHelper.sanitizePhoneNumber("112"))
        assertEquals("119", PhoneDialHelper.sanitizePhoneNumber("119"))
    }

    @Test
    fun `sanitizePhoneNumber preserves star and hash characters`() {
        assertEquals("*123#", PhoneDialHelper.sanitizePhoneNumber("*123#"))
    }

    @Test
    fun `sanitizePhoneNumber returns empty for blank or letters only`() {
        assertEquals("", PhoneDialHelper.sanitizePhoneNumber("   "))
        assertEquals("", PhoneDialHelper.sanitizePhoneNumber("abc"))
    }
}
