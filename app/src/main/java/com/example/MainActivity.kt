package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CloneEntity
import com.example.data.WebAppPreset
import com.example.system.InstalledAppInfo
import com.example.ui.CloneViewModel
import com.example.ui.UiEvent
import com.example.ui.screens.AppCatalogScreen
import com.example.ui.screens.BatchCloneStudioScreen
import com.example.ui.screens.CreatedClonesPinSheet
import com.example.ui.screens.CustomUrlDialog
import com.example.ui.screens.EditCloneBottomSheet
import com.example.ui.screens.MyClonesScreen
import com.example.ui.screens.NativeAppCloneNoticeDialog
import com.example.ui.theme.CloneSazTheme

private enum class MainTab(val routeTag: String) {
    MY_CLONES("tab_my_clones"),
    CREATE_CLONE("tab_create_clone")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CloneSazTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    CloneSazRoot()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloneSazRoot(viewModel: CloneViewModel = viewModel()) {
    val allClones by viewModel.allClones.collectAsStateWithLifecycle()
    val filteredClones by viewModel.filteredClones.collectAsStateWithLifecycle()
    val vaultFilter by viewModel.vaultFilter.collectAsStateWithLifecycle()
    val vaultSearch by viewModel.vaultSearchQuery.collectAsStateWithLifecycle()

    val catalogMode by viewModel.catalogMode.collectAsStateWithLifecycle()
    val catalogSearch by viewModel.catalogSearchQuery.collectAsStateWithLifecycle()
    val filteredInstalledApps by viewModel.filteredInstalledApps.collectAsStateWithLifecycle()
    val isScanningApps by viewModel.isScanningApps.collectAsStateWithLifecycle()

    val batchStudioState by viewModel.batchStudio.collectAsStateWithLifecycle()
    val editingClone by viewModel.editingClone.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(MainTab.MY_CLONES) }
    var newlyCreatedForPinning by remember { mutableStateOf<List<CloneEntity>?>(null) }
    var pendingInstalledAppChoice by remember { mutableStateOf<Pair<InstalledAppInfo, WebAppPreset?>?>(null) }
    var customUrlInitialName by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
                is UiEvent.OpenCreatedPinSheet -> {
                    newlyCreatedForPinning = event.createdClones
                    currentTab = MainTab.MY_CLONES
                }
            }
        }
    }

    val activeBatch = batchStudioState
    if (activeBatch != null) {
        BatchCloneStudioScreen(
            state = activeBatch,
            onClose = viewModel::closeBatchStudio,
            onCountChange = viewModel::updateBatchCount,
            onNamePrefixChange = viewModel::updateBatchNamePrefix,
            onStyleChange = viewModel::updateBatchIconStyle,
            onAutoPalette = viewModel::randomizeBatchColors,
            onItemNameChange = viewModel::updateDraftItemName,
            onItemColorChange = viewModel::updateDraftItemColor,
            onItemBadgeChange = viewModel::updateDraftItemBadge,
            onCommit = viewModel::commitBatchClones
        )
        return
    }

    if (currentTab == MainTab.CREATE_CLONE) {
        BackHandler {
            currentTab = MainTab.MY_CLONES
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        floatingActionButton = {
            if (currentTab == MainTab.MY_CLONES) {
                FloatingActionButton(
                    onClick = { currentTab = MainTab.CREATE_CLONE },
                    modifier = Modifier.testTag("fab_new_clone"),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddCircle,
                        contentDescription = stringResource(R.string.tab_create_clone)
                    )
                }
            }
        },
        bottomBar = {
            if (!useNavRail) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentTab == MainTab.MY_CLONES,
                        onClick = { currentTab = MainTab.MY_CLONES },
                        modifier = Modifier.testTag(MainTab.MY_CLONES.routeTag),
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.MY_CLONES) Icons.Filled.Layers else Icons.Outlined.Layers,
                                contentDescription = stringResource(R.string.tab_my_clones)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_my_clones)) }
                    )
                    NavigationBarItem(
                        selected = currentTab == MainTab.CREATE_CLONE,
                        onClick = { currentTab = MainTab.CREATE_CLONE },
                        modifier = Modifier.testTag(MainTab.CREATE_CLONE.routeTag),
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.CREATE_CLONE) Icons.Filled.AddCircle else Icons.Outlined.AddCircleOutline,
                                contentDescription = stringResource(R.string.tab_create_clone)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_create_clone)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (useNavRail) {
                NavigationRail(modifier = Modifier.fillMaxHeight()) {
                    NavigationRailItem(
                        selected = currentTab == MainTab.MY_CLONES,
                        onClick = { currentTab = MainTab.MY_CLONES },
                        modifier = Modifier.testTag(MainTab.MY_CLONES.routeTag),
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.MY_CLONES) Icons.Filled.Layers else Icons.Outlined.Layers,
                                contentDescription = stringResource(R.string.tab_my_clones)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_my_clones)) }
                    )
                    NavigationRailItem(
                        selected = currentTab == MainTab.CREATE_CLONE,
                        onClick = { currentTab = MainTab.CREATE_CLONE },
                        modifier = Modifier.testTag(MainTab.CREATE_CLONE.routeTag),
                        icon = {
                            Icon(
                                imageVector = if (currentTab == MainTab.CREATE_CLONE) Icons.Filled.AddCircle else Icons.Outlined.AddCircleOutline,
                                contentDescription = stringResource(R.string.tab_create_clone)
                            )
                        },
                        label = { Text(stringResource(R.string.tab_create_clone)) }
                    )
                }
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                when (currentTab) {
                    MainTab.MY_CLONES -> MyClonesScreen(
                        allClones = allClones,
                        filteredClones = filteredClones,
                        activeFilter = vaultFilter,
                        searchQuery = vaultSearch,
                        onFilterChange = viewModel::setVaultFilter,
                        onSearchChange = viewModel::setVaultSearchQuery,
                        onLaunchClone = viewModel::launchClone,
                        onPinClone = viewModel::pinCloneToHomeScreen,
                        onEditClone = viewModel::startEditingClone,
                        onDeleteClone = viewModel::deleteClone,
                        onDeleteGroup = viewModel::deleteCloneGroup,
                        onNavigateToCatalog = { currentTab = MainTab.CREATE_CLONE }
                    )

                    MainTab.CREATE_CLONE -> AppCatalogScreen(
                        mode = catalogMode,
                        searchQuery = catalogSearch,
                        installedApps = filteredInstalledApps,
                        isScanningApps = isScanningApps,
                        onModeChange = viewModel::setCatalogMode,
                        onSearchChange = viewModel::setCatalogSearchQuery,
                        onRefreshApps = viewModel::refreshInstalledApps,
                        onSelectInstalledApp = { app ->
                            val webPreset = viewModel.findMatchingWebPreset(app)
                            pendingInstalledAppChoice = app to webPreset
                        },
                        onSelectWebPreset = { preset -> viewModel.openBatchStudioForWebPreset(preset, initialCount = 10) },
                        onCreateCustomWebUrl = { name, url ->
                            viewModel.openBatchStudioForCustomUrl(name, url, initialCount = 10)
                        }
                    )
                }
            }
        }
    }
    }

    val activeEdit = editingClone
    if (activeEdit != null) {
        EditCloneBottomSheet(
            clone = activeEdit,
            onDismiss = viewModel::dismissEditingClone,
            onSave = { name, colorArgb, style, badgeText ->
                viewModel.saveEditedClone(activeEdit, name, colorArgb, style, badgeText)
            },
            onPinToHome = {
                viewModel.pinCloneToHomeScreen(activeEdit)
            }
        )
    }

    val createdList = newlyCreatedForPinning
    if (!createdList.isNullOrEmpty()) {
        CreatedClonesPinSheet(
            createdClones = createdList,
            onPinClone = viewModel::pinCloneToHomeScreen,
            onDismiss = { newlyCreatedForPinning = null }
        )
    }

    val pendingChoice = pendingInstalledAppChoice
    if (pendingChoice != null) {
        val (app, matchedWeb) = pendingChoice
        NativeAppCloneNoticeDialog(
            appName = app.appName,
            matchedWebPreset = matchedWeb,
            onUseIsolatedWeb = if (matchedWeb != null) {
                {
                    pendingInstalledAppChoice = null
                    viewModel.openBatchStudioForWebPreset(matchedWeb, initialCount = 10)
                }
            } else null,
            onUseCustomWebUrl = {
                pendingInstalledAppChoice = null
                customUrlInitialName = app.appName
            },
            onContinueShortcutOnly = {
                pendingInstalledAppChoice = null
                viewModel.openBatchStudioForApp(app, initialCount = 1)
            },
            onDismiss = { pendingInstalledAppChoice = null }
        )
    }

    val initialCustomName = customUrlInitialName
    if (initialCustomName != null) {
        CustomUrlDialog(
            initialName = initialCustomName,
            onDismiss = { customUrlInitialName = null },
            onConfirm = { name, url ->
                customUrlInitialName = null
                viewModel.openBatchStudioForCustomUrl(name, url, initialCount = 10)
            }
        )
    }
}
