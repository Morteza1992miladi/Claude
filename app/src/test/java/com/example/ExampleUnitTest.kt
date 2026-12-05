package com.example

import com.example.data.WebAppCatalog
import com.example.ui.normalizeSearchText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

    @Test
    fun webAppCatalog_matchesInstalledMessagingApps() {
        val whatsapp = WebAppCatalog.matchForApp("com.whatsapp", normalizeSearchText("واتس\u200Cاپ"))
        assertNotNull(whatsapp)
        assertEquals("whatsapp", whatsapp?.key)

        val telegram = WebAppCatalog.matchForApp("org.telegram.messenger", normalizeSearchText("Telegram"))
        assertNotNull(telegram)
        assertEquals("telegram", telegram?.key)

        val eitaa = WebAppCatalog.matchForApp("ir.eitaa.messenger", normalizeSearchText("ایتا"))
        assertNotNull(eitaa)
        assertEquals("eitaa", eitaa?.key)

        val unrelated = WebAppCatalog.matchForApp("com.android.calculator2", normalizeSearchText("ماشین حساب"))
        assertNull(unrelated)
    }
}
