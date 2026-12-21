package com.example.project_prasetio

import org.junit.Assert.assertEquals
import org.junit.Test

class TextSizePrefTest {

    @Test
    fun `scaleForTextSize returns expected font scale for valid options`() {
        assertEquals(0.85f, SharedPrefManager.scaleForTextSize(SharedPrefManager.TEXT_SIZE_SMALL), 0.001f)
        assertEquals(1.0f, SharedPrefManager.scaleForTextSize(SharedPrefManager.TEXT_SIZE_MEDIUM), 0.001f)
        assertEquals(1.2f, SharedPrefManager.scaleForTextSize(SharedPrefManager.TEXT_SIZE_LARGE), 0.001f)
    }

    @Test
    fun `scaleForTextSize falls back to medium scale for invalid or empty input`() {
        assertEquals(1.0f, SharedPrefManager.scaleForTextSize(""), 0.001f)
        assertEquals(1.0f, SharedPrefManager.scaleForTextSize("huge"), 0.001f)
    }
}
