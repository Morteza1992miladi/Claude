package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.WebAppCatalog
import com.example.data.WebAppPreset
import com.example.system.InstalledAppInfo
import com.example.ui.CatalogMode
import com.example.ui.components.InstalledAppIcon
import com.example.ui.normalizeSearchText
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun AppCatalogScreen(
    mode: CatalogMode,
    searchQuery: String,
    installedApps: List<InstalledAppInfo>,
    isScanningApps: Boolean,
    onModeChange: (CatalogMode) -> Unit,
    onSearchChange: (String) -> Unit,
    onRefreshApps: () -> Unit,
    onSelectInstalledApp: (InstalledAppInfo) -> Unit,
    onSelectWebPreset: (WebAppPreset) -> Unit,
    onCreateCustomWebUrl: (name: String, url: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCustomUrlDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                CatalogMode.entries.forEachIndexed { index, itemMode ->
                    SegmentedButton(
                        selected = mode == itemMode,
                        onClick = { onModeChange(itemMode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = CatalogMode.entries.size
                        ),
                        modifier = Modifier.testTag("catalog_mode_${itemMode.name.lowercase()}"),
                        icon = {
                            Icon(
                                imageVector = if (itemMode == CatalogMode.INSTALLED_APPS) Icons.Filled.Apps else Icons.Filled.Language,
                                contentDescription = null
                            )
                        }
                    ) {
                        Text(
                            text = itemMode.labelFa,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item {
            ModeExplanationBanner(mode = mode)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("search_catalog_input"),
                    placeholder = { Text(stringResource(R.string.search_apps_hint)) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "پاک کردن")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )

                if (mode == CatalogMode.INSTALLED_APPS) {
                    IconButton(
                        onClick = onRefreshApps,
                        modifier = Modifier.testTag("refresh_installed_apps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "به‌روزرسانی لیست برنامه‌ها"
                        )
                    }
                }
            }
        }

        if (mode == CatalogMode.INSTALLED_APPS) {
            if (isScanningApps) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "در حال اسکن برنامه‌های نصب‌شده…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (installedApps.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text(
                            text = "برنامه‌ای با این نام یافت نشد",
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                items(installedApps, key = { it.packageName }) { app ->
                    InstalledAppRowCard(
                        app = app,
                        onCloneClick = { onSelectInstalledApp(app) }
                    )
                }
            }
        } else {
            item {
                CustomWebUrlCard(onClick = { showCustomUrlDialog = true })
            }

            val q = normalizeSearchText(searchQuery)
            val qCompact = q.replace(" ", "")
            val presets = WebAppCatalog.presets.filter { preset ->
                val nameNorm = normalizeSearchText(preset.nameFa)
                val aliasMatch = preset.aliases.any { alias ->
                    val aliasNorm = normalizeSearchText(alias)
                    aliasNorm.contains(q) || aliasNorm.replace(" ", "").contains(qCompact)
                }
                q.isEmpty() ||
                    nameNorm.contains(q) ||
                    nameNorm.replace(" ", "").contains(qCompact) ||
                    aliasMatch ||
                    preset.url.lowercase().contains(q) ||
                    preset.key.lowercase().contains(q)
            }
            if (presets.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text(
                            text = "وب‌اپی با این نام یافت نشد؛ می‌توانید از کارت بالا آدرس دلخواه اضافه کنید.",
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                items(presets, key = { it.key }) { preset ->
                    WebPresetRowCard(
                        preset = preset,
                        onCloneClick = { onSelectWebPreset(preset) }
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    if (showCustomUrlDialog) {
        CustomUrlDialog(
            onDismiss = { showCustomUrlDialog = false },
            onConfirm = { name, url ->
                showCustomUrlDialog = false
                onCreateCustomWebUrl(name, url)
            }
        )
    }
}

@Composable
private fun ModeExplanationBanner(mode: CatalogMode) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (mode == CatalogMode.INSTALLED_APPS) {
                    "این بخش میانبرهای رنگی با نام دلخواه روی صفحه اصلی می‌سازد که همان برنامه نصب‌شده گوشی را باز می‌کنند (برای داشتن اکانت‌های جداگانه، از تب «وب‌اپ ایزوله» استفاده کنید)."
                } else {
                    "هر کلون وب‌اپ در یک پروفایل و پنجره کاملاً مجزا (کوکی و نشست جداگانه) باز می‌شود؛ می‌توانید از واتساپ وب، تلگرام، اینستاگرام و هر سایت دیگر ۱۰ تا ۲۰ اکانت همزمان بسازید."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun InstalledAppRowCard(
    app: InstalledAppInfo,
    onCloneClick: () -> Unit
) {
    val matchedPreset = remember(app.packageName, app.appName) {
        WebAppCatalog.matchForApp(app.packageName, normalizeSearchText(app.appName))
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("installed_app_${app.packageName}")
            .clickable(onClick = onCloneClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InstalledAppIcon(packageName = app.packageName, appName = app.appName, size = 48.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.appName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (matchedPreset != null) {
                        "دارای نسخه وب ایزوله (${matchedPreset.nameFa})"
                    } else {
                        "فقط میانبر رنگی (بدون اکانت مجزا)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (matchedPreset != null) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceGroteskFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onCloneClick,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("select_app_${app.packageName}")
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (matchedPreset != null) "کلون مجزا" else "میانبر")
            }
        }
    }
}

@Composable
private fun CustomWebUrlCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("custom_web_url_card")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Link,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "آدرس وب‌سایت دلخواه",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "هر لینک دلخواه را تا ۲۰ بار با پروفایل مجزا کلون کنید",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Button(onClick = onClick, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun WebPresetRowCard(
    preset: WebAppPreset,
    onCloneClick: () -> Unit
) {
    val accent = Color(preset.defaultColorArgb)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("web_preset_${preset.key}")
            .clickable(onClick = onCloneClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = preset.nameFa,
                    tint = accent
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = preset.nameFa,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = preset.url,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = SpaceGroteskFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FilledTonalButton(
                onClick = onCloneClick,
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("کلون")
            }
        }
    }
}
