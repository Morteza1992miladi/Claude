package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CloneEntity
import com.example.data.IconStyle
import com.example.data.WebAppPreset
import com.example.ui.components.CloneIconBitmapPreview
import com.example.ui.components.ColorPalettePicker
import com.example.ui.components.DraftCloneIconPreview

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun EditCloneBottomSheet(
    clone: CloneEntity,
    onDismiss: () -> Unit,
    onSave: (name: String, colorArgb: Int, style: IconStyle, badgeText: String) -> Unit,
    onPinToHome: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(clone.id) { mutableStateOf(clone.customName) }
    var colorArgb by remember(clone.id) { mutableIntStateOf(clone.iconColorArgb) }
    var style by remember(clone.id) { mutableStateOf(clone.resolvedStyle()) }
    var badgeText by remember(clone.id) { mutableStateOf(clone.badgeText) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DraftCloneIconPreview(
                    cloneType = clone.resolvedType(),
                    targetPackage = clone.targetPackage,
                    targetAppName = clone.targetAppName,
                    presetKey = clone.presetKey,
                    customName = name,
                    colorArgb = colorArgb,
                    style = style,
                    badgeText = badgeText,
                    size = 64.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "ویرایش کلون",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = clone.targetAppName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام آیکون") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_clone_name_input")
                )
                OutlinedTextField(
                    value = badgeText,
                    onValueChange = { badgeText = it.take(3) },
                    label = { Text("نشان") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .width(84.dp)
                        .testTag("edit_clone_badge_input")
                )
            }

            Text(
                text = stringResource(R.string.icon_style_label),
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconStyle.entries.forEach { itemStyle ->
                    FilterChip(
                        selected = style == itemStyle,
                        onClick = { style = itemStyle },
                        label = { Text(itemStyle.persianLabel) }
                    )
                }
            }

            Text(
                text = "رنگ اختصاصی آیکون",
                style = MaterialTheme.typography.titleSmall
            )
            ColorPalettePicker(
                selectedColorArgb = colorArgb,
                onColorSelected = { colorArgb = it }
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onPinToHome,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_sheet_pin_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.PushPin, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("سنجاق")
                }

                Button(
                    onClick = { onSave(name, colorArgb, style, badgeText) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("edit_sheet_save_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ذخیره تغییرات")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatedClonesPinSheet(
    createdClones: List<CloneEntity>,
    onPinClone: (CloneEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = "${createdClones.size} کلون با موفقیت ساخته شد!",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "می‌توانید هر کدام را با رنگ و اسم اختصاصی روی صفحه اصلی گوشی سنجاق کنید:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(createdClones, key = { it.cloneUuid }) { clone ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, Color(clone.iconColorArgb).copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CloneIconBitmapPreview(clone = clone, size = 44.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = clone.customName,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            FilledTonalButton(
                                onClick = { onPinClone(clone) },
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.PushPin, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("سنجاق")
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("close_created_pin_sheet_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("انجام شد")
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun CustomUrlDialog(
    initialName: String = "",
    onDismiss: () -> Unit,
    onConfirm: (name: String, url: String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var url by remember { mutableStateOf("https://") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("کلون وب‌سایت دلخواه") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "آدرس وب‌سایت را وارد کنید تا تا ۲۰ کلون ایزوله با پروفایل مجزا بسازید.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("نام برنامه (مثلاً پنل کار)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_url_name_input")
                )
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text("آدرس اینترنتی (URL)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_url_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, url) },
                enabled = url.trim().length > 8,
                modifier = Modifier.testTag("custom_url_confirm_button")
            ) {
                Text("ادامه")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        }
    )
}

@Composable
fun NativeAppCloneNoticeDialog(
    appName: String,
    matchedWebPreset: WebAppPreset?,
    onUseIsolatedWeb: (() -> Unit)?,
    onUseCustomWebUrl: () -> Unit,
    onContinueShortcutOnly: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("نحوه ساخت برای «$appName»") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "برنامه‌های نصب‌شده گوشی فضای مجزا ندارند؛ یعنی اگر میانبر برنامه گوشی بسازید، همیشه همان اپ اصلی و اکانت فعلی گوشی باز می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                if (matchedWebPreset != null) {
                    Text(
                        text = "برای اینکه ۱۰ اکانت کاملاً جداگانه (مثل ورود مستقل به هر حساب) داشته باشید، از نسخه «${matchedWebPreset.nameFa}» استفاده کنید که در پروفایل وب مجزا اجرا می‌شود.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Text(
                        text = "اگر «$appName» نسخه وب یا سایت دارد، با وارد کردن آدرس سایت می‌توانید تا ۲۰ نسخه کاملاً مجزا با نشست مستقل بسازید.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            if (matchedWebPreset != null && onUseIsolatedWeb != null) {
                Button(
                    onClick = onUseIsolatedWeb,
                    modifier = Modifier.testTag("choice_use_isolated_web")
                ) {
                    Text("ساخت ۱۰ کلون مجزا (${matchedWebPreset.nameFa})")
                }
            } else {
                Button(
                    onClick = onUseCustomWebUrl,
                    modifier = Modifier.testTag("choice_use_custom_web")
                ) {
                    Text("کلون مجزا با آدرس سایت")
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onDismiss) {
                    Text("انصراف")
                }
                TextButton(
                    onClick = onContinueShortcutOnly,
                    modifier = Modifier.testTag("choice_continue_shortcut")
                ) {
                    Text("فقط میانبر اپ اصلی")
                }
            }
        }
    )
}
