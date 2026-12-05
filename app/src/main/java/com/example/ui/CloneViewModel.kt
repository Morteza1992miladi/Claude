package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.CloneDatabase
import com.example.data.CloneEntity
import com.example.data.ClonePalette
import com.example.data.CloneRepository
import com.example.data.CloneType
import com.example.data.IconStyle
import com.example.data.WebAppCatalog
import com.example.data.WebAppPreset
import com.example.system.CloneShortcutHelper
import com.example.system.InstalledAppInfo
import com.example.system.InstalledAppScanner
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class CloneFilter(val labelFa: String) {
    ALL("همه"),
    NATIVE("برنامه‌های گوشی"),
    WEB("وب‌اپ ایزوله")
}

enum class CatalogMode(val labelFa: String) {
    WEB_APPS("وب‌اپ ایزوله (اکانت مجزا)"),
    INSTALLED_APPS("میانبر برنامه‌های گوشی")
}

fun normalizeSearchText(input: String): String {
    return input.trim()
        .lowercase()
        .replace('\u064A', '\u06CC') // Arabic Yeh -> Persian Yeh
        .replace('\u0649', '\u06CC') // Alef Maksura -> Persian Yeh
        .replace('\u0643', '\u06A9') // Arabic Kaf -> Persian Kaf
        .replace("\u200C", "")       // Remove ZWNJ
        .replace("\u0640", "")       // Remove Tatweel
        .replace(Regex("\\s+"), " ")
}

data class CloneDraftItem(
    val index: Int,
    val customName: String,
    val colorArgb: Int,
    val badgeText: String
)

data class BatchCloneTarget(
    val cloneType: CloneType,
    val targetPackage: String,
    val targetAppName: String,
    val targetUrl: String? = null,
    val presetKey: String? = null,
    val defaultColorArgb: Int? = null
)

data class BatchCloneStudioState(
    val target: BatchCloneTarget,
    val count: Int,
    val namePrefix: String,
    val iconStyle: IconStyle,
    val items: List<CloneDraftItem>
)

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
    data class OpenCreatedPinSheet(val createdClones: List<CloneEntity>) : UiEvent
}

class CloneViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = CloneRepository(CloneDatabase.getInstance(application).cloneDao())

    private val _installedApps = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppInfo>> = _installedApps.asStateFlow()

    private val _isScanningApps = MutableStateFlow(true)
    val isScanningApps: StateFlow<Boolean> = _isScanningApps.asStateFlow()

    private val _vaultFilter = MutableStateFlow(CloneFilter.ALL)
    val vaultFilter: StateFlow<CloneFilter> = _vaultFilter.asStateFlow()

    private val _vaultSearchQuery = MutableStateFlow("")
    val vaultSearchQuery: StateFlow<String> = _vaultSearchQuery.asStateFlow()

    private val _catalogMode = MutableStateFlow(CatalogMode.WEB_APPS)
    val catalogMode: StateFlow<CatalogMode> = _catalogMode.asStateFlow()

    private val _catalogSearchQuery = MutableStateFlow("")
    val catalogSearchQuery: StateFlow<String> = _catalogSearchQuery.asStateFlow()

    private val _batchStudio = MutableStateFlow<BatchCloneStudioState?>(null)
    val batchStudio: StateFlow<BatchCloneStudioState?> = _batchStudio.asStateFlow()

    private val _editingClone = MutableStateFlow<CloneEntity?>(null)
    val editingClone: StateFlow<CloneEntity?> = _editingClone.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events = _events.asSharedFlow()

    val allClones: StateFlow<List<CloneEntity>> = repository.allClones.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredClones: StateFlow<List<CloneEntity>> = combine(
        allClones,
        _vaultFilter,
        _vaultSearchQuery
    ) { clones, filter, query ->
        val q = normalizeSearchText(query)
        val qCompact = q.replace(" ", "")
        clones.filter { clone ->
            val matchesFilter = when (filter) {
                CloneFilter.ALL -> true
                CloneFilter.NATIVE -> clone.resolvedType() == CloneType.NATIVE_APP
                CloneFilter.WEB -> clone.resolvedType() == CloneType.WEB_ISOLATED
            }
            val customNorm = normalizeSearchText(clone.customName)
            val targetNorm = normalizeSearchText(clone.targetAppName)
            val pkgNorm = clone.targetPackage.lowercase()
            val matchesQuery = q.isEmpty() ||
                customNorm.contains(q) ||
                customNorm.replace(" ", "").contains(qCompact) ||
                targetNorm.contains(q) ||
                targetNorm.replace(" ", "").contains(qCompact) ||
                pkgNorm.contains(q)
            matchesFilter && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredInstalledApps: StateFlow<List<InstalledAppInfo>> = combine(
        _installedApps,
        _catalogSearchQuery
    ) { apps, query ->
        val q = normalizeSearchText(query)
        val qCompact = q.replace(" ", "")
        if (q.isEmpty()) apps
        else apps.filter { app ->
            val nameNorm = normalizeSearchText(app.appName)
            val pkgNorm = app.packageName.lowercase()
            nameNorm.contains(q) ||
                nameNorm.replace(" ", "").contains(qCompact) ||
                pkgNorm.contains(q)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun findMatchingWebPreset(app: InstalledAppInfo): WebAppPreset? {
        val pkg = app.packageName.lowercase()
        val name = normalizeSearchText(app.appName)
        return when {
            pkg.contains("whatsapp") || name.contains("whatsapp") || name.contains("واتساپ") ->
                WebAppCatalog.presets.firstOrNull { it.key == "whatsapp" }
            pkg.contains("telegram") || pkg.contains("nekogram") || name.contains("telegram") || name.contains("تلگرام") ->
                WebAppCatalog.presets.firstOrNull { it.key == "telegram" }
            pkg.contains("instagram") || name.contains("instagram") || name.contains("اینستاگرام") ->
                WebAppCatalog.presets.firstOrNull { it.key == "instagram" }
            pkg.contains("twitter") || name.contains("twitter") || name == "x" ->
                WebAppCatalog.presets.firstOrNull { it.key == "x" }
            pkg.contains("youtube") || name.contains("youtube") || name.contains("یوتیوب") ->
                WebAppCatalog.presets.firstOrNull { it.key == "youtube" }
            pkg == "com.google.android.gm" || name.contains("gmail") || name.contains("جیمیل") ->
                WebAppCatalog.presets.firstOrNull { it.key == "gmail" }
            pkg.contains("github") || name.contains("github") ->
                WebAppCatalog.presets.firstOrNull { it.key == "github" }
            pkg.contains("reddit") || name.contains("reddit") ->
                WebAppCatalog.presets.firstOrNull { it.key == "reddit" }
            else -> null
        }
    }

    init {
        refreshInstalledApps()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isScanningApps.value = true
            _installedApps.value = InstalledAppScanner.scanLaunchableApps(getApplication())
            _isScanningApps.value = false
        }
    }

    fun setVaultFilter(filter: CloneFilter) {
        _vaultFilter.value = filter
    }

    fun setVaultSearchQuery(query: String) {
        _vaultSearchQuery.value = query
    }

    fun setCatalogMode(mode: CatalogMode) {
        _catalogMode.value = mode
    }

    fun setCatalogSearchQuery(query: String) {
        _catalogSearchQuery.value = query
    }

    fun openBatchStudioForApp(app: InstalledAppInfo, initialCount: Int = 5) {
        openBatchStudio(
            target = BatchCloneTarget(
                cloneType = CloneType.NATIVE_APP,
                targetPackage = app.packageName,
                targetAppName = app.appName
            ),
            initialCount = initialCount
        )
    }

    fun openBatchStudioForWebPreset(preset: WebAppPreset, initialCount: Int = 5) {
        openBatchStudio(
            target = BatchCloneTarget(
                cloneType = CloneType.WEB_ISOLATED,
                targetPackage = "web.${preset.key}",
                targetAppName = preset.nameFa,
                targetUrl = preset.url,
                presetKey = preset.key,
                defaultColorArgb = preset.defaultColorArgb
            ),
            initialCount = initialCount
        )
    }

    fun openBatchStudioForCustomUrl(rawName: String, rawUrl: String, initialCount: Int = 5) {
        val trimmedUrl = rawUrl.trim().let {
            if (it.startsWith("http://") || it.startsWith("https://")) it else "https://$it"
        }
        val cleanName = rawName.trim().ifBlank {
            trimmedUrl.removePrefix("https://").removePrefix("http://").substringBefore("/")
        }
        openBatchStudio(
            target = BatchCloneTarget(
                cloneType = CloneType.WEB_ISOLATED,
                targetPackage = "web.custom.${cleanName.lowercase().take(16)}",
                targetAppName = cleanName,
                targetUrl = trimmedUrl,
                presetKey = "custom"
            ),
            initialCount = initialCount
        )
    }

    private fun openBatchStudio(target: BatchCloneTarget, initialCount: Int) {
        val count = initialCount.coerceIn(1, 20)
        val existingCount = allClones.value.count {
            it.targetPackage == target.targetPackage && it.cloneType == target.cloneType.storageValue
        }
        val prefix = target.targetAppName
        val items = (1..count).map { idx ->
            val displayNum = existingCount + idx
            CloneDraftItem(
                index = idx - 1,
                customName = "$prefix $displayNum",
                colorArgb = ClonePalette.colorAt(existingCount + idx - 1),
                badgeText = displayNum.toString()
            )
        }
        _batchStudio.value = BatchCloneStudioState(
            target = target,
            count = count,
            namePrefix = prefix,
            iconStyle = IconStyle.COLOR_FRAME,
            items = items
        )
    }

    fun closeBatchStudio() {
        _batchStudio.value = null
    }

    fun updateBatchCount(newCount: Int) {
        val clamped = newCount.coerceIn(1, 20)
        _batchStudio.update { current ->
            if (current == null) return@update null
            val existingCount = allClones.value.count {
                it.targetPackage == current.target.targetPackage &&
                    it.cloneType == current.target.cloneType.storageValue
            }
            val updatedItems = (0 until clamped).map { idx ->
                current.items.getOrNull(idx) ?: run {
                    val displayNum = existingCount + idx + 1
                    CloneDraftItem(
                        index = idx,
                        customName = "${current.namePrefix.ifBlank { current.target.targetAppName }} $displayNum",
                        colorArgb = ClonePalette.colorAt(existingCount + idx),
                        badgeText = displayNum.toString()
                    )
                }
            }
            current.copy(count = clamped, items = updatedItems)
        }
    }

    fun updateBatchNamePrefix(prefix: String) {
        _batchStudio.update { current ->
            if (current == null) return@update null
            val existingCount = allClones.value.count {
                it.targetPackage == current.target.targetPackage &&
                    it.cloneType == current.target.cloneType.storageValue
            }
            val base = prefix.ifBlank { current.target.targetAppName }
            val renamed = current.items.mapIndexed { idx, item ->
                item.copy(customName = "$base ${existingCount + idx + 1}")
            }
            current.copy(namePrefix = prefix, items = renamed)
        }
    }

    fun updateBatchIconStyle(style: IconStyle) {
        _batchStudio.update { it?.copy(iconStyle = style) }
    }

    fun updateDraftItemName(index: Int, name: String) {
        _batchStudio.update { current ->
            if (current == null) return@update null
            current.copy(
                items = current.items.mapIndexed { i, item ->
                    if (i == index) item.copy(customName = name) else item
                }
            )
        }
    }

    fun updateDraftItemColor(index: Int, colorArgb: Int) {
        _batchStudio.update { current ->
            if (current == null) return@update null
            current.copy(
                items = current.items.mapIndexed { i, item ->
                    if (i == index) item.copy(colorArgb = colorArgb) else item
                }
            )
        }
    }

    fun updateDraftItemBadge(index: Int, badge: String) {
        _batchStudio.update { current ->
            if (current == null) return@update null
            current.copy(
                items = current.items.mapIndexed { i, item ->
                    if (i == index) item.copy(badgeText = badge.take(3)) else item
                }
            )
        }
    }

    fun randomizeBatchColors(offset: Int) {
        _batchStudio.update { current ->
            if (current == null) return@update null
            current.copy(
                items = current.items.mapIndexed { idx, item ->
                    item.copy(colorArgb = ClonePalette.colorAt(idx + offset))
                }
            )
        }
    }

    fun commitBatchClones() {
        val state = _batchStudio.value ?: return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val entities = state.items.mapIndexed { idx, draft ->
                CloneEntity(
                    cloneUuid = "clone_${UUID.randomUUID().toString().replace("-", "").take(16)}",
                    customName = draft.customName.trim().ifBlank { "${state.target.targetAppName} ${idx + 1}" },
                    targetPackage = state.target.targetPackage,
                    targetAppName = state.target.targetAppName,
                    targetUrl = state.target.targetUrl,
                    cloneType = state.target.cloneType.storageValue,
                    iconColorArgb = draft.colorArgb,
                    iconStyle = state.iconStyle.storageValue,
                    badgeText = draft.badgeText.trim(),
                    presetKey = state.target.presetKey,
                    createdAt = now + idx
                )
            }
            val insertedIds = repository.insertBatch(entities)
            val savedClones = entities.mapIndexed { idx, entity ->
                entity.copy(id = insertedIds.getOrNull(idx) ?: 0L)
            }
            _batchStudio.value = null
            _events.emit(UiEvent.OpenCreatedPinSheet(savedClones))
        }
    }

    fun startEditingClone(clone: CloneEntity) {
        _editingClone.value = clone
    }

    fun dismissEditingClone() {
        _editingClone.value = null
    }

    fun saveEditedClone(
        clone: CloneEntity,
        newName: String,
        newColorArgb: Int,
        newStyle: IconStyle,
        newBadgeText: String
    ) {
        viewModelScope.launch {
            val updated = clone.copy(
                customName = newName.trim().ifBlank { clone.targetAppName },
                iconColorArgb = newColorArgb,
                iconStyle = newStyle.storageValue,
                badgeText = newBadgeText.trim().take(3)
            )
            repository.update(updated)
            CloneShortcutHelper.updatePinnedShortcutIfExists(getApplication(), updated)
            _editingClone.value = null
            _events.emit(UiEvent.ShowMessage("تغییرات «${updated.customName}» ذخیره شد"))
        }
    }

    fun deleteClone(clone: CloneEntity) {
        viewModelScope.launch {
            repository.deleteById(clone.id)
            CloneShortcutHelper.removeShortcut(getApplication(), clone.cloneUuid)
            _events.emit(UiEvent.ShowMessage("«${clone.customName}» حذف شد"))
        }
    }

    fun deleteCloneGroup(targetPackage: String, cloneType: CloneType, targetAppName: String) {
        viewModelScope.launch {
            val matching = allClones.value.filter {
                it.targetPackage == targetPackage && it.resolvedType() == cloneType
            }
            matching.forEach { CloneShortcutHelper.removeShortcut(getApplication(), it.cloneUuid) }
            repository.deleteGroup(targetPackage, cloneType)
            _events.emit(UiEvent.ShowMessage("همه کلون‌های $targetAppName حذف شدند"))
        }
    }

    fun pinCloneToHomeScreen(clone: CloneEntity) {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            if (!CloneShortcutHelper.isPinSupported(ctx)) {
                _events.emit(UiEvent.ShowMessage(ctx.getString(R.string.pin_not_supported)))
                return@launch
            }
            val requested = CloneShortcutHelper.pinCloneToHomeScreen(ctx, clone)
            val msg = if (requested) {
                ctx.getString(R.string.pinned_success, clone.customName)
            } else {
                ctx.getString(R.string.pin_not_supported)
            }
            _events.emit(UiEvent.ShowMessage(msg))
        }
    }

    fun launchClone(clone: CloneEntity) {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            repository.recordLaunch(clone.id)
            when (clone.resolvedType()) {
                CloneType.WEB_ISOLATED -> {
                    val intent = CloneShortcutHelper.buildWebCloneIntent(ctx, clone.id, clone.cloneUuid)
                    ctx.startActivity(intent)
                }

                CloneType.NATIVE_APP -> {
                    val launchIntent = ctx.packageManager.getLaunchIntentForPackage(clone.targetPackage)
                    if (launchIntent != null) {
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        ctx.startActivity(launchIntent)
                    } else {
                        _events.emit(UiEvent.ShowMessage(ctx.getString(R.string.app_not_found)))
                    }
                }
            }
        }
    }
}
