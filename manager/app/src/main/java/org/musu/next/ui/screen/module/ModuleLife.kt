package org.musu.next.ui.screen.module

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.musu.next.R
import org.musu.next.data.model.Module
import org.musu.next.data.repository.isSoftRebootPreferred
import org.musu.next.ui.component.ObserveAsEvents
import org.musu.next.ui.component.ScrollToTopOnChange
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.reboot
import androidx.compose.ui.unit.Dp

/**
 * Life Design variant of [ModulePagerMaterial]. All state reads, ViewModel/action callbacks,
 * navigation and effects are copied verbatim; only the visual layer uses Life tokens/components.
 */
@Composable
fun ModulePagerLife(
    uiState: ModuleUiState,
    confirmDialogState: ModuleConfirmDialogState?,
    moduleEvent: Flow<ModuleEffect>,
    actions: ModuleActions,
    bottomInnerPadding: Dp,
) {
    val context = LocalContext.current
    val resource = LocalResources.current
    val scope = rememberCoroutineScope()
    val palette = LocalLifePalette.current

    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }

    val shortcutState = rememberModuleShortcutState(context)
    var showShortcutDialog by remember { mutableStateOf(false) }
    val pickShortcutIconLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> shortcutState.updateIconUri(uri?.toString()) }

    fun openShortcutDialogForType(type: ShortcutType) {
        shortcutState.selectType(type)
        showShortcutDialog = true
    }

    fun onModuleAddShortcut(module: Module, type: ShortcutType) {
        shortcutState.bindModule(module)
        openShortcutDialogForType(type)
    }

    // Life-native reboot snackbar overlay (Material SnackbarHost is an appearance component).
    var snack by remember { mutableStateOf<LifeRebootSnack?>(null) }
    val snackJob = remember { mutableStateOf<Job?>(null) }
    ObserveAsEvents(moduleEvent) { event ->
        when (event) {
            is ModuleEffect.Toast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            is ModuleEffect.SnackBar -> {
                snackJob.value?.cancel()
                val softReboot = isSoftRebootPreferred()
                val label = resource.getString(if (softReboot) R.string.reboot_soft else R.string.reboot)
                snack = LifeRebootSnack(event.message, label) {
                    reboot(if (softReboot) "soft_reboot" else "")
                }
                snackJob.value = scope.launch {
                    delay(6000L)
                    snack = null
                }
            }
        }
    }

    val selectZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != RESULT_OK) return@rememberLauncherForActivityResult
        val data = result.data ?: return@rememberLauncherForActivityResult
        val clipData = data.clipData
        val uris = mutableListOf<android.net.Uri>()
        if (clipData != null) {
            for (i in 0 until clipData.itemCount) {
                clipData.getItemAt(i)?.uri?.let { uris.add(it) }
            }
        } else {
            data.data?.let { uris.add(it) }
        }
        actions.onOpenFlash(uris)
    }

    confirmDialogState?.let { dialogState ->
        ModuleLifeConfirmDialog(
            state = dialogState,
            onConfirm = {
                when (val request = dialogState.request) {
                    is ModuleConfirmRequest.Uninstall -> actions.onUninstallModule(request.module)
                    is ModuleConfirmRequest.Update -> actions.onConfirmUpdate(request)
                    null -> Unit
                }
            },
            onDismiss = actions.onDismissConfirmRequest,
        )
    }

    if (showShortcutDialog) {
        ModuleShortcutSheetLife(
            shortcutState = shortcutState,
            onDismiss = { showShortcutDialog = false },
            onPickShortcutIcon = { pickShortcutIconLauncher.launch("image/*") },
            onDeleteShortcut = {
                shortcutState.deleteShortcut(context)
                showShortcutDialog = false
            },
            onConfirmShortcut = {
                shortcutState.createShortcut(context)
                showShortcutDialog = false
            },
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(R.string.module),
            navigationIcon = Icons.Outlined.Cloud,
            navigationIconContentDescription = stringResource(R.string.module_repos),
            onNavigationClick = actions.onOpenRepo,
            actions = {
                SortMenuLife(
                    sortActionFirst = uiState.sortActionFirst,
                    sortEnabledFirst = uiState.sortEnabledFirst,
                    onToggleSortActionFirst = actions.onToggleSortActionFirst,
                    onToggleSortEnabledFirst = actions.onToggleSortEnabledFirst,
                )
                Box(
                    modifier = Modifier
                        .size(LifeSpace.touchTarget)
                        .clickable {
                            actions.onRefresh()
                            refreshTick.intValue++
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    LifeIcon(Icons.Outlined.Refresh, null, palette.text, Modifier.size(24.dp))
                }
            },
        )

        LifeSearchField(
            text = uiState.searchStatus.searchText,
            onTextChange = actions.onSearchTextChange,
            onClear = actions.onClearSearch,
        )

        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            if (uiState.magiskInstalled) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(LifeSpace.xxxl),
                    contentAlignment = Alignment.Center,
                ) {
                    LifeText(
                        text = stringResource(R.string.module_magisk_conflict),
                        color = palette.textMuted,
                        fontSize = LifeType.body,
                        lineHeight = LifeType.bodyLineHeight,
                        maxLines = 6,
                    )
                }
            } else {
                val isSearching = uiState.searchStatus.searchText.isNotBlank()
                val displayModules = if (isSearching) uiState.searchResults else uiState.moduleList
                val latestList = rememberUpdatedState(displayModules)
                val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
                ScrollToTopOnChange(
                    if (isSearching) searchListState else listState,
                    uiState.sortEnabledFirst,
                    uiState.sortActionFirst,
                    refreshTick.intValue,
                    isBusy = { latestRefreshing.value },
                ) { latestList.value }
                // 读取失败（error 非空且列表为空）不是「没有模块」：渲染错误态 + 重试，不冒充空态。
                if (uiState.error != null && uiState.moduleList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = LifeSpace.gutter),
                        contentAlignment = Alignment.Center,
                    ) {
                        ModuleLoadErrorState(
                            message = uiState.error,
                            onRetry = {
                                actions.onRefresh()
                                refreshTick.intValue++
                            },
                        )
                    }
                } else {
                    ModuleListLife(
                        bottomInnerPadding = bottomInnerPadding,
                        listState = if (isSearching) searchListState else listState,
                        displayModules = displayModules,
                        updateInfoMap = uiState.updateInfo,
                        actions = actions,
                        onModuleAddShortcut = { module, type -> onModuleAddShortcut(module, type) },
                    )
                }
            }

            if (uiState.installButtonVisible) {
                LifeButton(
                    text = stringResource(R.string.module_install),
                    onClick = {
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            type = "application/zip"
                            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                        }
                        selectZipLauncher.launch(intent)
                    },
                    style = LifeButtonStyle.Primary,
                    icon = Icons.Filled.Add,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = bottomInnerPadding + LifeSpace.lg),
                )
            }

            snack?.let { data ->
                LifeRebootSnackbar(data, modifier = Modifier.align(Alignment.BottomCenter))
            }
        }
    }
}

data class LifeRebootSnack(
    val message: String,
    val actionLabel: String,
    val onAction: () -> Unit,
)
