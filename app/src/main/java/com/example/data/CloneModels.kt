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
    val defaultColorArgb: Int,
    val aliases: List<String> = emptyList()
)

object WebAppCatalog {
    val presets: List<WebAppPreset> = listOf(
        WebAppPreset(
            key = "whatsapp",
            nameFa = "واتساپ وب",
            url = "https://web.whatsapp.com/",
            defaultColorArgb = 0xFF22C55E.toInt(),
            aliases = listOf("whatsapp", "wa", "واتس اپ", "واتساپ")
        ),
        WebAppPreset(
            key = "telegram",
            nameFa = "تلگرام وب",
            url = "https://web.telegram.org/a/",
            defaultColorArgb = 0xFF0EA5E9.toInt(),
            aliases = listOf("telegram", "tg", "تلگرام")
        ),
        WebAppPreset(
            key = "instagram",
            nameFa = "اینستاگرام",
            url = "https://www.instagram.com/",
            defaultColorArgb = 0xFFEC4899.toInt(),
            aliases = listOf("instagram", "insta", "ig", "اینستاگرام", "اینستا")
        ),
        WebAppPreset(
            key = "eitaa",
            nameFa = "ایتا وب",
            url = "https://web.eitaa.com/",
            defaultColorArgb = 0xFFF97316.toInt(),
            aliases = listOf("eitaa", "ایتا")
        ),
        WebAppPreset(
            key = "rubika",
            nameFa = "روبیکا وب",
            url = "https://web.rubika.ir/",
            defaultColorArgb = 0xFF8B5CF6.toInt(),
            aliases = listOf("rubika", "روبیکا")
        ),
        WebAppPreset(
            key = "bale",
            nameFa = "بله وب",
            url = "https://web.bale.ai/",
            defaultColorArgb = 0xFF10B981.toInt(),
            aliases = listOf("bale", "بله")
        ),
        WebAppPreset(
            key = "shad",
            nameFa = "شاد وب",
            url = "https://web.shad.ir/",
            defaultColorArgb = 0xFF06B6D4.toInt(),
            aliases = listOf("shad", "شاد")
        ),
        WebAppPreset(
            key = "soroush",
            nameFa = "سروش‌پلاس وب",
            url = "https://web.splus.ir/",
            defaultColorArgb = 0xFF14B8A6.toInt(),
            aliases = listOf("soroush", "splus", "سروش", "سروش پلاس")
        ),
        WebAppPreset(
            key = "x",
            nameFa = "ایکس (توییتر)",
            url = "https://x.com/",
            defaultColorArgb = 0xFF3B82F6.toInt(),
            aliases = listOf("twitter", "x", "توییتر", "ایکس")
        ),
        WebAppPreset(
            key = "youtube",
            nameFa = "یوتیوب",
            url = "https://m.youtube.com/",
            defaultColorArgb = 0xFFEF4444.toInt(),
            aliases = listOf("youtube", "yt", "یوتیوب")
        ),
        WebAppPreset(
            key = "gmail",
            nameFa = "جیمیل",
            url = "https://mail.google.com/",
            defaultColorArgb = 0xFFF97316.toInt(),
            aliases = listOf("gmail", "mail", "google", "جیمیل", "ایمیل")
        ),
        WebAppPreset(
            key = "discord",
            nameFa = "دیسکورد",
            url = "https://discord.com/app",
            defaultColorArgb = 0xFF6366F1.toInt(),
            aliases = listOf("discord", "دیسکورد")
        ),
        WebAppPreset(
            key = "github",
            nameFa = "گیت‌هاب",
            url = "https://github.com/",
            defaultColorArgb = 0xFF6366F1.toInt(),
            aliases = listOf("github", "گیت هاب", "گیتهاب")
        ),
        WebAppPreset(
            key = "reddit",
            nameFa = "ردیت",
            url = "https://www.reddit.com/",
            defaultColorArgb = 0xFFF59E0B.toInt(),
            aliases = listOf("reddit", "ردیت")
        ),
        WebAppPreset(
            key = "chatgpt",
            nameFa = "چت‌جی‌پی‌تی",
            url = "https://chatgpt.com/",
            defaultColorArgb = 0xFF10B981.toInt(),
            aliases = listOf("chatgpt", "openai", "gpt", "چت جی پی تی")
        )
    )

    fun matchForApp(packageName: String, normalizedAppName: String): WebAppPreset? {
        val pkg = packageName.lowercase()
        val compactName = normalizedAppName.replace(" ", "")
        return when {
            pkg.contains("whatsapp") || compactName.contains("whatsapp") || compactName.contains("واتساپ") ->
                presets.firstOrNull { it.key == "whatsapp" }
            pkg.contains("telegram") || pkg.contains("nekogram") || pkg.contains("plus") && compactName.contains("تلگرام") ||
                compactName.contains("telegram") || compactName.contains("تلگرام") ->
                presets.firstOrNull { it.key == "telegram" }
            pkg.contains("instagram") || compactName.contains("instagram") || compactName.contains("اینستا") ->
                presets.firstOrNull { it.key == "instagram" }
            pkg.contains("eitaa") || compactName.contains("eitaa") || compactName.contains("ایتا") ->
                presets.firstOrNull { it.key == "eitaa" }
            pkg.contains("rubika") || compactName.contains("rubika") || compactName.contains("روبیکا") ->
                presets.firstOrNull { it.key == "rubika" }
            pkg.contains("bale") || compactName.contains("bale") || compactName == "بله" ->
                presets.firstOrNull { it.key == "bale" }
            pkg.contains("shad") || compactName.contains("shad") || compactName == "شاد" ->
                presets.firstOrNull { it.key == "shad" }
            pkg.contains("soroush") || pkg.contains("splus") || compactName.contains("سروش") ->
                presets.firstOrNull { it.key == "soroush" }
            pkg.contains("twitter") || compactName.contains("twitter") || compactName == "x" ->
                presets.firstOrNull { it.key == "x" }
            pkg.contains("youtube") || compactName.contains("youtube") || compactName.contains("یوتیوب") ->
                presets.firstOrNull { it.key == "youtube" }
            pkg == "com.google.android.gm" || compactName.contains("gmail") || compactName.contains("جیمیل") ->
                presets.firstOrNull { it.key == "gmail" }
            pkg.contains("discord") || compactName.contains("discord") || compactName.contains("دیسکورد") ->
                presets.firstOrNull { it.key == "discord" }
            pkg.contains("github") || compactName.contains("github") ->
                presets.firstOrNull { it.key == "github" }
            pkg.contains("reddit") || compactName.contains("reddit") ->
                presets.firstOrNull { it.key == "reddit" }
            pkg.contains("openai.chatgpt") || compactName.contains("chatgpt") ->
                presets.firstOrNull { it.key == "chatgpt" }
            else -> null
        }
    }
}
