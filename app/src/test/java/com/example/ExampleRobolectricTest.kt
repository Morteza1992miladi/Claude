package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CloneDatabase
import com.example.data.CloneEntity
import com.example.data.ClonePalette
import com.example.data.CloneRepository
import com.example.data.CloneType
import com.example.data.IconStyle
import com.example.system.CloneIconRenderer
import com.example.ui.normalizeSearchText
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var db: CloneDatabase
    private lateinit var repository: CloneRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, CloneDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = CloneRepository(db.cloneDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun `app name matches localized title`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("کلون‌ساز", appName)
    }

    @Test
    fun `batch insert twenty clones with unique names and colors`() = runTest {
        val batch = (1..20).map { idx ->
            CloneEntity(
                cloneUuid = "clone_test_$idx",
                customName = "اکانت شماره $idx",
                targetPackage = "web.telegram",
                targetAppName = "تلگرام وب",
                targetUrl = "https://web.telegram.org/a/",
                cloneType = CloneType.WEB_ISOLATED.storageValue,
                iconColorArgb = ClonePalette.colorAt(idx - 1),
                iconStyle = IconStyle.entries[(idx - 1) % IconStyle.entries.size].storageValue,
                badgeText = idx.toString(),
                presetKey = "telegram"
            )
        }

        val ids = repository.insertBatch(batch)
        assertEquals(20, ids.size)

        val stored = repository.allClones.first()
        assertEquals(20, stored.size)
        assertTrue(stored.map { it.customName }.toSet().size == 20)
        assertTrue(stored.map { it.iconColorArgb }.toSet().size >= 18)
    }

    @Test
    fun `render styled icons for all four icon styles`() {
        IconStyle.entries.forEachIndexed { index, style ->
            val bitmap = CloneIconRenderer.renderStyledIcon(
                sourceBitmap = null,
                accentColorArgb = ClonePalette.colorAt(index),
                style = style,
                badgeText = "${index + 1}",
                fallbackLabel = "TG",
                sizePx = 128
            )
            assertNotNull(bitmap)
            assertEquals(128, bitmap.width)
            assertEquals(128, bitmap.height)
        }
    }
}
