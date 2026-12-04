package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CloneType(val storageValue: String) {
    NATIVE_APP("NATIVE_APP"),
    WEB_ISOLATED("WEB_ISOLATED");

    companion object {
        fun fromValue(value: String): CloneType =
            entries.firstOrNull { it.storageValue == value } ?: NATIVE_APP
    }
}

enum class IconStyle(val storageValue: String, val persianLabel: String) {
    COLOR_FRAME("COLOR_FRAME", "قاب رنگی"),
    FULL_TINT("FULL_TINT", "تغییر رنگ کامل"),
    COLOR_BADGE("COLOR_BADGE", "نشان رنگی"),
    DUOTONE_GLASS("DUOTONE_GLASS", "پس‌زمینه رنگی");

    companion object {
        fun fromValue(value: String): IconStyle =
            entries.firstOrNull { it.storageValue == value } ?: COLOR_FRAME
    }
}

@Entity(tableName = "clones")
data class CloneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cloneUuid: String,
    val customName: String,
    val targetPackage: String,
    val targetAppName: String,
    val targetUrl: String? = null,
    val cloneType: String,
    val iconColorArgb: Int,
    val iconStyle: String,
    val badgeText: String = "",
    val presetKey: String? = null,
    val launchCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val lastLaunchedAt: Long? = null
) {
    fun resolvedType(): CloneType = CloneType.fromValue(cloneType)
    fun resolvedStyle(): IconStyle = IconStyle.fromValue(iconStyle)
}

data class CloneColorPreset(
    val argb: Int,
    val labelFa: String
)

object ClonePalette {
    val colors: List<CloneColorPreset> = listOf(
        CloneColorPreset(0xFF06B6D4.toInt(), "فیروزه‌ای"),
        CloneColorPreset(0xFF3B82F6.toInt(), "آبی"),
        CloneColorPreset(0xFF6366F1.toInt(), "نیلی"),
        CloneColorPreset(0xFF8B5CF6.toInt(), "بنفش"),
        CloneColorPreset(0xFFD946EF.toInt(), "سرخابی"),
        CloneColorPreset(0xFFEC4899.toInt(), "صورتی"),
        CloneColorPreset(0xFFF43F5E.toInt(), "زرشکی"),
        CloneColorPreset(0xFFEF4444.toInt(), "قرمز"),
        CloneColorPreset(0xFFF97316.toInt(), "نارنجی"),
        CloneColorPreset(0xFFF59E0B.toInt(), "کهربایی"),
        CloneColorPreset(0xFFEAB308.toInt(), "طلایی"),
        CloneColorPreset(0xFF84CC16.toInt(), "لیمویی"),
        CloneColorPreset(0xFF22C55E.toInt(), "سبز"),
        CloneColorPreset(0xFF10B981.toInt(), "زمردی"),
        CloneColorPreset(0xFF14B8A6.toInt(), "کله‌غازی"),
        CloneColorPreset(0xFF0EA5E9.toInt(), "آسمانی"),
        CloneColorPreset(0xFF64748B.toInt(), "نقره‌ای"),
        CloneColorPreset(0xFF1E293B.toInt(), "ذغالی")
    )

    fun colorAt(index: Int): Int = colors[index % colors.size].argb
}

data class WebAppPreset(
    val key: String,
    val nameFa: String,
    val url: String,
    val defaultColorArgb: Int
)

object WebAppCatalog {
    val presets: List<WebAppPreset> = listOf(
        WebAppPreset("telegram", "تلگرام وب", "https://web.telegram.org/a/", 0xFF0EA5E9.toInt()),
        WebAppPreset("instagram", "اینستاگرام", "https://www.instagram.com/", 0xFFEC4899.toInt()),
        WebAppPreset("whatsapp", "واتساپ وب", "https://web.whatsapp.com/", 0xFF22C55E.toInt()),
        WebAppPreset("x", "ایکس (توییتر)", "https://x.com/", 0xFF3B82F6.toInt()),
        WebAppPreset("youtube", "یوتیوب", "https://m.youtube.com/", 0xFFEF4444.toInt()),
        WebAppPreset("gmail", "جیمیل", "https://mail.google.com/", 0xFFF97316.toInt()),
        WebAppPreset("github", "گیت‌هاب", "https://github.com/", 0xFF6366F1.toInt()),
        WebAppPreset("reddit", "ردیت", "https://www.reddit.com/", 0xFFF59E0B.toInt())
    )
}
