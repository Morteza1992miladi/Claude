package com.example.system

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.graphics.ColorUtils
import com.example.data.CloneEntity
import com.example.data.CloneType
import com.example.data.IconStyle

object CloneIconRenderer {

    fun renderForClone(
        context: Context,
        clone: CloneEntity,
        sizePx: Int = 192
    ): Bitmap {
        val sourceBitmap = if (clone.resolvedType() == CloneType.NATIVE_APP) {
            AppIconCache.getOrLoad(context, clone.targetPackage)
        } else {
            null
        }
        return renderStyledIcon(
            sourceBitmap = sourceBitmap,
            accentColorArgb = clone.iconColorArgb,
            style = clone.resolvedStyle(),
            badgeText = clone.badgeText,
            fallbackLabel = webGlyphFor(clone.presetKey, clone.customName, clone.targetAppName),
            sizePx = sizePx
        )
    }

    fun renderStyledIcon(
        sourceBitmap: Bitmap?,
        accentColorArgb: Int,
        style: IconStyle,
        badgeText: String = "",
        fallbackLabel: String = "W",
        sizePx: Int = 192
    ): Bitmap {
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val s = sizePx.toFloat()
        val corner = s * 0.24f
        val outerRect = RectF(s * 0.04f, s * 0.04f, s * 0.96f, s * 0.96f)

        val darkerAccent = ColorUtils.blendARGB(accentColorArgb, Color.BLACK, 0.30f)
        val lighterAccent = ColorUtils.blendARGB(accentColorArgb, Color.WHITE, 0.24f)
        val softTint = ColorUtils.blendARGB(accentColorArgb, Color(0xFF0F172A.toInt()), 0.72f)

        when (style) {
            IconStyle.COLOR_FRAME -> {
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, s, s,
                        Color(0xFF1E293B.toInt()), Color(0xFF0F172A.toInt()),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(outerRect, corner, corner, bgPaint)

                val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorUtils.setAlphaComponent(accentColorArgb, 55)
                }
                canvas.drawRoundRect(outerRect, corner, corner, glowPaint)

                val strokeWidth = s * 0.075f
                val strokeRect = RectF(
                    outerRect.left + strokeWidth / 2f,
                    outerRect.top + strokeWidth / 2f,
                    outerRect.right - strokeWidth / 2f,
                    outerRect.bottom - strokeWidth / 2f
                )
                val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.style = Paint.Style.STROKE
                    this.strokeWidth = strokeWidth
                    shader = LinearGradient(
                        0f, 0f, s, s,
                        lighterAccent, darkerAccent,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(strokeRect, corner * 0.9f, corner * 0.9f, borderPaint)

                drawInnerContent(
                    canvas = canvas,
                    size = s,
                    insetRatio = 0.20f,
                    sourceBitmap = sourceBitmap,
                    tintColor = null,
                    fallbackLabel = fallbackLabel,
                    fallbackTextColor = Color.WHITE
                )
            }

            IconStyle.FULL_TINT -> {
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, s, s,
                        lighterAccent, darkerAccent,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(outerRect, corner, corner, bgPaint)

                val contentColor = if (ColorUtils.calculateLuminance(accentColorArgb) > 0.55) {
                    Color(0xFF0F172A.toInt())
                } else {
                    Color.WHITE
                }
                drawInnerContent(
                    canvas = canvas,
                    size = s,
                    insetRatio = 0.21f,
                    sourceBitmap = sourceBitmap,
                    tintColor = contentColor,
                    fallbackLabel = fallbackLabel,
                    fallbackTextColor = contentColor
                )
            }

            IconStyle.COLOR_BADGE -> {
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color(0xFF131B2E.toInt())
                }
                canvas.drawRoundRect(outerRect, corner, corner, bgPaint)

                val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.style = Paint.Style.STROKE
                    strokeWidth = s * 0.035f
                    color = ColorUtils.setAlphaComponent(accentColorArgb, 180)
                }
                canvas.drawRoundRect(outerRect, corner, corner, ringPaint)

                drawInnerContent(
                    canvas = canvas,
                    size = s,
                    insetRatio = 0.16f,
                    sourceBitmap = sourceBitmap,
                    tintColor = null,
                    fallbackLabel = fallbackLabel,
                    fallbackTextColor = Color.WHITE
                )
            }

            IconStyle.DUOTONE_GLASS -> {
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f, 0f, s, s,
                        ColorUtils.setAlphaComponent(accentColorArgb, 235),
                        softTint,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRoundRect(outerRect, corner, corner, bgPaint)

                val barHeight = s * 0.11f
                val barRect = RectF(s * 0.22f, s * 0.81f, s * 0.78f, s * 0.81f + barHeight)
                val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = lighterAccent
                }
                canvas.drawRoundRect(barRect, barHeight / 2f, barHeight / 2f, barPaint)

                drawInnerContent(
                    canvas = canvas,
                    size = s,
                    insetRatio = 0.22f,
                    sourceBitmap = sourceBitmap,
                    tintColor = null,
                    fallbackLabel = fallbackLabel,
                    fallbackTextColor = Color.WHITE
                )
            }
        }

        // Draw numbered or colored badge pill when badgeText is present or style is COLOR_BADGE
        val normalizedBadge = badgeText.trim().take(3)
        if (normalizedBadge.isNotEmpty() || style == IconStyle.COLOR_BADGE) {
            val badgeRadius = s * 0.155f
            val cx = s * 0.80f
            val cy = s * 0.20f

            val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color(0xFF090E1A.toInt())
            }
            canvas.drawCircle(cx, cy, badgeRadius + s * 0.025f, outlinePaint)

            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColorArgb
            }
            canvas.drawCircle(cx, cy, badgeRadius, pillPaint)

            if (normalizedBadge.isNotEmpty()) {
                val textColor = if (ColorUtils.calculateLuminance(accentColorArgb) > 0.55) {
                    Color(0xFF0F172A.toInt())
                } else {
                    Color.WHITE
                }
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = textColor
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textSize = if (normalizedBadge.length <= 2) s * 0.16f else s * 0.12f
                }
                val fontMetrics = textPaint.fontMetrics
                val baseline = cy - (fontMetrics.ascent + fontMetrics.descent) / 2f
                canvas.drawText(normalizedBadge, cx, baseline, textPaint)
            }
        }

        return output
    }

    private fun drawInnerContent(
        canvas: Canvas,
        size: Float,
        insetRatio: Float,
        sourceBitmap: Bitmap?,
        tintColor: Int?,
        fallbackLabel: String,
        fallbackTextColor: Int
    ) {
        val inset = size * insetRatio
        val targetRect = RectF(inset, inset, size - inset, size - inset)
        if (sourceBitmap != null) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                if (tintColor != null) {
                    colorFilter = PorterDuffColorFilter(tintColor, PorterDuff.Mode.SRC_ATOP)
                }
            }
            canvas.drawBitmap(sourceBitmap, null, targetRect, paint)
        } else {
            val glyph = fallbackLabel.ifBlank { "C" }.take(2)
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fallbackTextColor
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textSize = if (glyph.length == 1) size * 0.42f else size * 0.30f
            }
            val fm = textPaint.fontMetrics
            val baseline = size / 2f - (fm.ascent + fm.descent) / 2f
            canvas.drawText(glyph, size / 2f, baseline, textPaint)
        }
    }

    private fun Color(argb: Int): Int = argb

    private fun webGlyphFor(presetKey: String?, customName: String, targetAppName: String): String {
        return when (presetKey) {
            "telegram" -> "TG"
            "instagram" -> "IG"
            "whatsapp" -> "WA"
            "eitaa" -> "ET"
            "rubika" -> "RB"
            "bale" -> "BL"
            "shad" -> "SH"
            "soroush" -> "SP"
            "x" -> "X"
            "youtube" -> "YT"
            "gmail" -> "M"
            "discord" -> "DC"
            "github" -> "GH"
            "reddit" -> "R"
            "chatgpt" -> "AI"
            else -> {
                val base = customName.ifBlank { targetAppName }.trim()
                base.firstOrNull()?.uppercaseChar()?.toString() ?: "W"
            }
        }
    }
}
