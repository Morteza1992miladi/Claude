package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.CloneEntity
import com.example.data.ClonePalette
import com.example.data.CloneType
import com.example.data.IconStyle
import com.example.system.AppIconCache
import com.example.system.CloneIconRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun CloneIconBitmapPreview(
    clone: CloneEntity,
    size: Dp = 60.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = clone.targetPackage,
        key2 = clone.iconColorArgb,
        key3 = "${clone.iconStyle}_${clone.badgeText}_${clone.customName}"
    ) {
        value = withContext(Dispatchers.Default) {
            CloneIconRenderer.renderForClone(context, clone, sizePx = 192)
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
            .background(Color(clone.iconColorArgb).copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = clone.customName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Apps,
                contentDescription = null,
                tint = Color(clone.iconColorArgb)
            )
        }
    }
}

@Composable
fun DraftCloneIconPreview(
    cloneType: CloneType,
    targetPackage: String,
    targetAppName: String,
    presetKey: String?,
    customName: String,
    colorArgb: Int,
    style: IconStyle,
    badgeText: String,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = targetPackage,
        key2 = colorArgb,
        key3 = "${style.storageValue}_${badgeText}_${customName}"
    ) {
        value = withContext(Dispatchers.Default) {
            val source = if (cloneType == CloneType.NATIVE_APP) {
                AppIconCache.getOrLoad(context, targetPackage)
            } else {
                null
            }
            val fallback = when (presetKey) {
                "telegram" -> "TG"
                "instagram" -> "IG"
                "whatsapp" -> "WA"
                "x" -> "X"
                "youtube" -> "YT"
                "gmail" -> "M"
                "github" -> "GH"
                "reddit" -> "R"
                else -> customName.ifBlank { targetAppName }.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "W"
            }
            CloneIconRenderer.renderStyledIcon(
                sourceBitmap = source,
                accentColorArgb = colorArgb,
                style = style,
                badgeText = badgeText,
                fallbackLabel = fallback,
                sizePx = 192
            )
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
            .background(Color(colorArgb).copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = customName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
fun InstalledAppIcon(
    packageName: String,
    appName: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = packageName) {
        value = withContext(Dispatchers.IO) {
            AppIconCache.getOrLoad(context, packageName)
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = appName,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Icon(
                imageVector = Icons.Filled.Apps,
                contentDescription = appName,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorPalettePicker(
    selectedColorArgb: Int,
    onColorSelected: (Int) -> Unit,
    showCustomHueSlider: Boolean = true,
    modifier: Modifier = Modifier
) {
    val hsv = remember(selectedColorArgb) {
        FloatArray(3).also { AndroidColor.colorToHSV(selectedColorArgb, it) }
    }
    var hue by remember(selectedColorArgb) { mutableFloatStateOf(hsv[0]) }

    Column(modifier = modifier.fillMaxWidth()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            ClonePalette.colors.forEach { preset ->
                val isSelected = preset.argb == selectedColorArgb
                val swatchColor = Color(preset.argb)
                val checkTint = if (swatchColor.luminance() > 0.55f) Color(0xFF0F172A) else Color.White
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.25f),
                            shape = CircleShape
                        )
                        .clickable { onColorSelected(preset.argb) },
                    contentAlignment = Alignment.Center
                ) {
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = preset.labelFa,
                            tint = checkTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (showCustomHueSlider) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "طیف دلخواه:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = hue,
                    onValueChange = { newHue ->
                        hue = newHue
                        val customArgb = AndroidColor.HSVToColor(floatArrayOf(newHue, 0.85f, 0.94f))
                        onColorSelected(customArgb)
                    },
                    valueRange = 0f..360f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = Color(selectedColorArgb),
                        activeTrackColor = Color(selectedColorArgb)
                    )
                )
            }
        }
    }
}
