package org.musu.next.ui.screen.module

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import org.musu.next.R
import org.musu.next.data.model.Module
import org.musu.next.data.model.ModuleUpdateInfo
import org.musu.next.data.repository.isSoftRebootPreferred
import org.musu.next.ui.component.ObserveAsEvents
import org.musu.next.ui.component.ScrollToTopOnChange
import org.musu.next.ui.component.SearchStatus
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiDialogActions
import org.musu.next.ui.component.coui.CouiDialogFrame
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiMenuPopup
import org.musu.next.ui.component.coui.CouiMenuItem
import org.musu.next.ui.component.coui.CouiStatusTag
import org.musu.next.ui.component.coui.CouiSwitch
import org.musu.next.ui.component.coui.CouiTag
import org.musu.next.ui.component.coui.CouiTextField
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTone
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.theme.LocalModuleDescriptionMaxLines
import org.musu.next.ui.util.reboot

/**
 * COUI variant of [ModulePagerLife]. 状态读取 / ViewModel / actions / 导航 / 效果与 Life 版逐字一致，
 * 仅视觉层换 COUI 组件（R24 大圆角卡片 + 三级标签灰阶 + 亮蓝主色）。
 */
@Composable
fun ModulePagerCoui(
    uiState: ModuleUiState,
    confirmDialogState: ModuleConfirmDialogState?,
    moduleEvent: Flow<ModuleEffect>,
    actions: ModuleActions,
    bottomInnerPadding: Dp,
) {
    val context = LocalContext.current
    val resource = LocalResources.current
    val scope = rememberCoroutineScope()
    val palette = LocalCouiPalette.current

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

    var snack by remember { mutableStateOf<CouiRebootSnack?>(null) }
    val snackJob = remember { mutableStateOf<Job?>(null) }
    ObserveAsEvents(moduleEvent) { event ->
        when (event) {
            is ModuleEffect.Toast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            is ModuleEffect.SnackBar -> {
                snackJob.value?.cancel()
                val softReboot = isSoftRebootPreferred()
                val label = resource.getString(if (softReboot) R.string.reboot_soft else R.string.reboot)
                snack = CouiRebootSnack(event.message, label) {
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
        if (result.resultCode != android.app.Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val data = result.data ?: return@rememberLauncherForActivityResult
        val clipData = data.clipData
        val uris = mutableListOf<Uri>()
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
        CouiModuleConfirmDialog(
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
        CouiModuleShortcutSheet(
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
        CouiTopBar(
            title = stringResource(R.string.module),
            navigationIcon = Icons.Outlined.Cloud,
            navigationIconContentDescription = stringResource(R.string.module_repos),
            onNavigationClick = actions.onOpenRepo,
            actions = {
                CouiSortMenu(
                    sortActionFirst = uiState.sortActionFirst,
                    sortEnabledFirst = uiState.sortEnabledFirst,
                    onToggleSortActionFirst = actions.onToggleSortActionFirst,
                    onToggleSortEnabledFirst = actions.onToggleSortEnabledFirst,
                )
                Box(
                    modifier = Modifier
                        .size(CouiSpace.touchTarget)
                        .couiPressable(
                            true,
                            { actions.onRefresh(); refreshTick.intValue++ },
                            palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r8,
                            showFocusRing = false,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    CouiIcon(Icons.Outlined.Refresh, null, palette.text, Modifier.size(24.dp))
                }
            },
        )

        CouiTextField(
            value = uiState.searchStatus.searchText,
            onValueChange = actions.onSearchTextChange,
            modifier = Modifier.padding(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.sm),
            singleLine = true,
        )

        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            if (uiState.magiskInstalled) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(CouiSpace.xl),
                    contentAlignment = Alignment.Center,
                ) {
                    CouiText(
                        text = stringResource(R.string.module_magisk_conflict),
                        color = palette.textMuted,
                        fontSize = CouiType.body,
                        lineHeight = CouiType.bodyLineHeight,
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
                            .padding(horizontal = CouiSpace.pageGutter),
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
                    CouiModuleList(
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
                CouiButton(
                    text = stringResource(R.string.module_install),
                    onClick = {
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            type = "application/zip"
                            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                        }
                        selectZipLauncher.launch(intent)
                    },
                    style = CouiButtonStyle.Primary,
                    icon = Icons.Filled.Add,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = bottomInnerPadding + CouiSpace.lg),
                )
            }

            snack?.let { data -> CouiRebootSnackbar(data, modifier = Modifier.align(Alignment.BottomCenter)) }
        }
    }
}

data class CouiRebootSnack(
    val message: String,
    val actionLabel: String,
    val onAction: () -> Unit,
)

@Composable
private fun CouiSortMenu(
    sortActionFirst: Boolean,
    sortEnabledFirst: Boolean,
    onToggleSortActionFirst: () -> Unit,
    onToggleSortEnabledFirst: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    var expanded by remember { mutableStateOf(false) }
    Box {
        Box(
            modifier = Modifier
                .size(CouiSpace.touchTarget)
                .couiPressable(true, { expanded = true }, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r8, showFocusRing = false),
            contentAlignment = Alignment.Center,
        ) {
            CouiIcon(Icons.Filled.MoreVert, null, palette.text, Modifier.size(24.dp))
        }
        CouiMenuPopup(expanded = expanded, onDismissRequest = { expanded = false }) {
            CouiMenuItem(
                text = stringResource(R.string.module_sort_action_first),
                onClick = { onToggleSortActionFirst(); expanded = false },
            )
            CouiMenuItem(
                text = stringResource(R.string.module_sort_enabled_first),
                onClick = { onToggleSortEnabledFirst(); expanded = false },
            )
        }
    }
}

@Composable
private fun CouiModuleList(
    bottomInnerPadding: Dp,
    listState: androidx.compose.foundation.lazy.LazyListState,
    displayModules: List<Module>,
    updateInfoMap: Map<String, ModuleUpdateInfo>,
    actions: ModuleActions,
    onModuleAddShortcut: (Module, ShortcutType) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        contentPadding = PaddingValues(
            start = CouiSpace.pageGutter,
            end = CouiSpace.pageGutter,
            top = CouiSpace.sm,
            bottom = bottomInnerPadding + CouiSpace.xl + CouiSpace.xl,
        ),
    ) {
        items(displayModules, key = { it.id }, contentType = { "module" }) { module ->
            CouiModuleItem(
                module = module,
                updateInfo = updateInfoMap[module.id] ?: ModuleUpdateInfo.Empty,
                actions = actions,
                onModuleAddShortcut = { type -> onModuleAddShortcut(module, type) },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CouiModuleItem(
    module: Module,
    updateInfo: ModuleUpdateInfo,
    actions: ModuleActions,
    onModuleAddShortcut: (ShortcutType) -> Unit,
) {
    val palette = LocalCouiPalette.current
    val maxLinesLimit = LocalModuleDescriptionMaxLines.current
    var expanded by androidx.compose.runtime.saveable.rememberSaveable(module.id) { mutableStateOf(false) }
    var descriptionCanExpand by androidx.compose.runtime.saveable.rememberSaveable(module.id) { mutableStateOf(true) }
    val canOpenWebUi = module.hasWebUi && !module.remove && module.enabled
    val blockedReason = module.blockedReason()

    CouiCard(onClick = {
        if (canOpenWebUi) actions.onOpenWebUi(module)
        else if (module.description.isNotBlank() && descriptionCanExpand) expanded = !expanded
    }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                CouiText(
                    module.name,
                    if (module.remove) palette.textMuted else palette.text,
                    CouiType.title, fontWeight = CouiType.medium, lineHeight = CouiType.titleLineHeight, maxLines = 1,
                )
                Spacer(Modifier.height(CouiSpace.xs))
                CouiText("${stringResource(R.string.module_version)}: ${module.version}", palette.textMuted, CouiType.caption, maxLines = 1)
                CouiText("${stringResource(R.string.module_author)}: ${module.author}", palette.textMuted, CouiType.caption, maxLines = 1)
                if (blockedReason != null) CouiText(blockedReason, palette.textMuted, CouiType.caption, maxLines = 2)
            }
            Spacer(Modifier.width(CouiSpace.sm))
            CouiSwitch(
                checked = module.enabled,
                onCheckedChange = { actions.onToggleModule(module) },
                enabled = !module.update && blockedReason == null,
            )
        }
        if (module.description.isNotBlank()) {
            Spacer(Modifier.height(CouiSpace.sm))
            CouiText(
                module.description,
                palette.textMuted,
                CouiType.body,
                lineHeight = CouiType.bodyLineHeight,
                maxLines = if (expanded) Int.MAX_VALUE else maxLinesLimit,
            )
        }
        val preinitWarning = module.preinitWarning()
        if (module.metamodule || preinitWarning != null) {
            Spacer(Modifier.height(CouiSpace.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
                if (module.metamodule) CouiStatusTag("META", tone = CouiTone.Info)
                if (preinitWarning != null) CouiStatusTag(stringResource(preinitWarning), tone = CouiTone.Warning)
            }
        }
        Spacer(Modifier.height(CouiSpace.sm))
        Box(Modifier.fillMaxWidth().height(CouiSpace.hairline).background(palette.dividerOnSurface))
        Spacer(Modifier.height(CouiSpace.sm))
        CouiModuleActions(module, updateInfo, actions, onModuleAddShortcut)
    }
}

@Composable
private fun CouiModuleActions(
    module: Module,
    updateInfo: ModuleUpdateInfo,
    actions: ModuleActions,
    onModuleAddShortcut: (ShortcutType) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val updateUrl = updateInfo.downloadUrl
    val actionButtonsEnabled = !module.remove && module.enabled
    val hasUpdate = updateUrl.isNotEmpty()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(visible = actionButtonsEnabled, enter = fadeIn(), exit = fadeOut()) {
            Row(horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
                if (module.hasActionScript) {
                    CouiButton(
                        text = stringResource(R.string.action),
                        onClick = { actions.onExecuteModuleAction(module) },
                        style = CouiButtonStyle.Secondary,
                        icon = Icons.Outlined.PlayArrow,
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .combinedClickable(
                                onClick = { actions.onExecuteModuleAction(module) },
                                onLongClick = { onModuleAddShortcut(ShortcutType.Action) },
                            ),
                    )
                }
                if (module.hasWebUi) {
                    CouiButton(
                        text = stringResource(R.string.open),
                        onClick = { actions.onOpenWebUi(module) },
                        style = CouiButtonStyle.Secondary,
                        icon = Icons.Outlined.Code,
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .combinedClickable(
                                onClick = { actions.onOpenWebUi(module) },
                                onLongClick = { onModuleAddShortcut(ShortcutType.WebUI) },
                            ),
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        if (hasUpdate) {
            CouiButton(
                text = stringResource(R.string.module_update),
                onClick = { scope.launch { actions.onRequestUpdateConfirmation(module, updateInfo) } },
                style = CouiButtonStyle.Primary,
                icon = Icons.Filled.Download,
                modifier = Modifier.heightIn(min = 36.dp),
            )
        }
        CouiButton(
            text = stringResource(if (module.remove) R.string.undo else R.string.uninstall),
            onClick = {
                if (module.remove) actions.onUndoUninstallModule(module)
                else actions.onRequestUninstallConfirmation(module)
            },
            style = CouiButtonStyle.Destructive,
            icon = if (module.remove) Icons.Outlined.Refresh else Icons.Filled.Delete,
            modifier = Modifier.heightIn(min = 36.dp),
        )
    }
}

@Composable
private fun CouiRebootSnackbar(data: CouiRebootSnack, modifier: Modifier = Modifier) {
    val palette = LocalCouiPalette.current
    CouiCard(modifier = modifier.padding(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CouiText(data.message, palette.text, CouiType.body, modifier = Modifier.weight(1f), maxLines = 3)
            Spacer(Modifier.width(CouiSpace.sm))
            CouiButton(data.actionLabel, data.onAction, style = CouiButtonStyle.Ghost)
        }
    }
}

@Composable
private fun CouiModuleConfirmDialog(
    state: ModuleConfirmDialogState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    CouiDialogFrame(
        visible = true,
        onDismissRequest = onDismiss,
        title = state.title,
    ) {
        if (state.content != null) {
            CouiText(state.content, LocalCouiPalette.current.textMuted, CouiType.body, lineHeight = CouiType.bodyLineHeight, maxLines = 12)
        }
        CouiDialogActions(
            confirmText = state.confirm ?: stringResource(android.R.string.ok),
            onConfirm = onConfirm,
            confirmDestructive = state.request is ModuleConfirmRequest.Uninstall,
            dismissText = state.dismiss ?: stringResource(android.R.string.cancel),
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun CouiModuleShortcutSheet(
    shortcutState: ModuleShortcutState,
    onDismiss: () -> Unit,
    onPickShortcutIcon: () -> Unit,
    onDeleteShortcut: () -> Unit,
    onConfirmShortcut: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val palette = LocalCouiPalette.current

    fun copyShortcutUrl() {
        val url = shortcutState.buildShortcutUrl() ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("MuSu Next deep link", url))
        Toast.makeText(context, resources.getString(R.string.module_shortcut_scheme_copied), Toast.LENGTH_SHORT).show()
    }

    CouiDialogFrame(
        visible = true,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.module_shortcut_title),
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .size(88.dp)
                .background(palette.bar, androidx.compose.foundation.shape.RoundedCornerShape(CouiRadius.r12)),
            contentAlignment = Alignment.Center,
        ) {
            val preview = shortcutState.previewIcon
            if (preview != null) {
                androidx.compose.foundation.Image(bitmap = preview, contentDescription = null, modifier = Modifier.size(80.dp))
            } else {
                androidx.compose.foundation.Image(
                    painter = painterResource(id = R.drawable.ic_logo_rounded),
                    contentDescription = null,
                    modifier = Modifier.size(80.dp),
                )
            }
        }
        Spacer(Modifier.height(CouiSpace.md))
        Row(horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
            CouiButton(stringResource(R.string.module_shortcut_icon_pick), onPickShortcutIcon, style = CouiButtonStyle.Secondary, modifier = Modifier.weight(1f))
            if (shortcutState.iconUri != shortcutState.defaultShortcutIconUri) {
                CouiButton(stringResource(R.string.module_shortcut_name_label), shortcutState::resetIconToDefault, style = CouiButtonStyle.Ghost, icon = Icons.Outlined.Refresh)
            }
        }
        Spacer(Modifier.height(CouiSpace.md))
        CouiTextField(
            value = shortcutState.name,
            onValueChange = shortcutState::updateName,
            label = stringResource(R.string.module_shortcut_name_label),
            singleLine = true,
        )
        Spacer(Modifier.height(CouiSpace.md))
        CouiButton(stringResource(R.string.module_shortcut_copy_scheme), ::copyShortcutUrl, style = CouiButtonStyle.Secondary, icon = Icons.Outlined.Link, modifier = Modifier.fillMaxWidth())
        if (shortcutState.hasExistingShortcut) {
            Spacer(Modifier.height(CouiSpace.sm))
            CouiButton(stringResource(R.string.module_shortcut_delete), onDeleteShortcut, style = CouiButtonStyle.Destructive, icon = Icons.Filled.Delete, modifier = Modifier.fillMaxWidth())
        }
        CouiDialogActions(
            confirmText = if (shortcutState.hasExistingShortcut) stringResource(R.string.module_update) else stringResource(android.R.string.ok),
            onConfirm = onConfirmShortcut,
            dismissText = stringResource(android.R.string.cancel),
            onDismiss = onDismiss,
        )
    }
}
