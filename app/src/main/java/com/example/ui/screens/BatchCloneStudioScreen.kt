package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CloneType
import com.example.data.IconStyle
import com.example.ui.BatchCloneStudioState
import com.example.ui.components.ColorPalettePicker
import com.example.ui.components.DraftCloneIconPreview
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun BatchCloneStudioScreen(
    state: BatchCloneStudioState,
    onClose: () -> Unit,
    onCountChange: (Int) -> Unit,
    onNamePrefixChange: (String) -> Unit,
    onStyleChange: (IconStyle) -> Unit,
    onAutoPalette: (Int) -> Unit,
    onItemNameChange: (Int, String) -> Unit,
    onItemColorChange: (Int, Int) -> Unit,
    onItemBadgeChange: (Int, String) -> Unit,
    onCommit: () -> Unit
) {
    BackHandler(onBack = onClose)

    var expandedColorPickerIndex by remember { mutableStateOf<Int?>(null) }
    var paletteShuffleOffset by remember { mutableIntStateOf(3) }

    val isIsolatedWeb = state.target.cloneType == CloneType.WEB_ISOLATED

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = if (isIsolatedWeb) {
                                "ساخت کلون مجزا: ${state.target.targetAppName}"
                            } else {
                                "ساخت میانبر رنگی: ${state.target.targetAppName}"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "تنظیم رنگ و اسم جداگانه برای ${state.count} آیکون",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("studio_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = onCommit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .height(52.dp)
                            .testTag("create_batch_clones_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(
                                if (isIsolatedWeb) R.string.create_all_button else R.string.create_shortcuts_button,
                                state.count
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isIsolatedWeb) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    } else {
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                    }
                ) {
                    Text(
                        text = if (isIsolatedWeb) {
                            "فضای ایزوله فعال است: هر نسخه کوکی، حافظه و نشست جداگانه دارد و می‌توانید در هر کلون با یک حساب مستقل وارد شوید."
                        } else {
                            "هشدار: برنامه‌های نصب‌شده گوشی دیتای جداگانه ندارند. این میانبرها فقط با رنگ و نام اختصاصی همان برنامه اصلی گوشی را باز می‌کنند."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isIsolatedWeb) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onErrorContainer
                        },
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // Live preview strip of all 1..20 icons
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "پیش‌نمایش زنده آیکون‌ها (${state.count} عدد)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(state.items, key = { it.index }) { draft ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.width(66.dp)
                                ) {
                                    DraftCloneIconPreview(
                                        cloneType = state.target.cloneType,
                                        targetPackage = state.target.targetPackage,
                                        targetAppName = state.target.targetAppName,
                                        presetKey = state.target.presetKey,
                                        customName = draft.customName,
                                        colorArgb = draft.colorArgb,
                                        style = state.iconStyle,
                                        badgeText = draft.badgeText,
                                        size = 54.dp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = draft.customName,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Count selector (1 to 20)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.clone_count_label),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onCountChange(state.count - 1) },
                                    enabled = state.count > 1,
                                    modifier = Modifier.testTag("count_minus_button")
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "کاهش تعداد")
                                }
                                Text(
                                    text = "${state.count}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(
                                    onClick = { onCountChange(state.count + 1) },
                                    enabled = state.count < 20,
                                    modifier = Modifier.testTag("count_plus_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "افزایش تعداد")
                                }
                            }
                        }

                        Slider(
                            value = state.count.toFloat(),
                            onValueChange = { onCountChange(it.roundToInt()) },
                            valueRange = 1f..20f,
                            steps = 18,
                            modifier = Modifier.testTag("clone_count_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(1, 5, 10, 15, 20).forEach { quickCount ->
                                FilterChip(
                                    selected = state.count == quickCount,
                                    onClick = { onCountChange(quickCount) },
                                    label = { Text("$quickCount") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("quick_count_$quickCount")
                                )
                            }
                        }
                    }
                }
            }

            // Naming prefix + Icon style + Auto palette
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        OutlinedTextField(
                            value = state.namePrefix,
                            onValueChange = onNamePrefixChange,
                            label = { Text("پیشوند نام همه نسخه‌ها") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("batch_name_prefix_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = stringResource(R.string.icon_style_label),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconStyle.entries.forEach { style ->
                                FilterChip(
                                    selected = state.iconStyle == style,
                                    onClick = { onStyleChange(style) },
                                    label = { Text(style.persianLabel) },
                                    modifier = Modifier.testTag("style_${style.name.lowercase()}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                onAutoPalette(paletteShuffleOffset)
                                paletteShuffleOffset += 5
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auto_palette_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.auto_palette_button))
                        }
                    }
                }
            }

            item {
                Text(
                    text = "سفارشی‌سازی جداگانه هر آیکون (نام و رنگ):",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Individual clone customizer cards (1..20)
            items(state.items, key = { it.index }) { draft ->
                val isPickerExpanded = expandedColorPickerIndex == draft.index
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("draft_clone_row_${draft.index}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, Color(draft.colorArgb).copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DraftCloneIconPreview(
                                cloneType = state.target.cloneType,
                                targetPackage = state.target.targetPackage,
                                targetAppName = state.target.targetAppName,
                                presetKey = state.target.presetKey,
                                customName = draft.customName,
                                colorArgb = draft.colorArgb,
                                style = state.iconStyle,
                                badgeText = draft.badgeText,
                                size = 50.dp
                            )

                            OutlinedTextField(
                                value = draft.customName,
                                onValueChange = { onItemNameChange(draft.index, it) },
                                label = { Text("نام نسخه ${draft.index + 1}") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("draft_name_input_${draft.index}")
                            )

                            OutlinedTextField(
                                value = draft.badgeText,
                                onValueChange = { onItemBadgeChange(draft.index, it) },
                                label = { Text("نشان") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .width(68.dp)
                                    .testTag("draft_badge_input_${draft.index}")
                            )

                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(draft.colorArgb))
                                    .border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                                        shape = CircleShape
                                    )
                                    .testTag("draft_color_button_${draft.index}")
                                    .clickable {
                                        expandedColorPickerIndex =
                                            if (isPickerExpanded) null else draft.index
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Palette,
                                    contentDescription = "انتخاب رنگ نسخه ${draft.index + 1}",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        AnimatedVisibility(visible = isPickerExpanded) {
                            Column(modifier = Modifier.padding(top = 12.dp)) {
                                ColorPalettePicker(
                                    selectedColorArgb = draft.colorArgb,
                                    onColorSelected = { newColor ->
                                        onItemColorChange(draft.index, newColor)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
