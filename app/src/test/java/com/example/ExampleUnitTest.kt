package com.example

import com.example.ui.normalizeSearchText
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun normalizeSearchText_handlesPersianAndArabicVariants() {
        assertEquals("واتساپ وب", normalizeSearchText("واتس\u200Cاپ وب"))
        assertEquals("تلگرام ی ک", normalizeSearchText("  تلگرام ي ك  "))
    }
}
