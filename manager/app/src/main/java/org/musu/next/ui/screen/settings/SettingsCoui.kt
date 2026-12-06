package org.musu.next.ui.screen.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.Adb
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.data.model.BuiltinComponentId
import org.musu.next.ui.UiMode
import org.musu.next.ui.component.KsuIsValid
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiRadioRow
import org.musu.next.ui.component.coui.CouiSingleSelectDialog
import org.musu.next.ui.component.coui.CouiSwitch
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.CouiSendLogSheet
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.uninstalldialog.UninstallDialog
import org.musu.next.ui.screen.builtin.builtinSummaryText
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI variant of [SettingPagerLife].
 *
 * 任务 B：页面层不被 KsuIsValid 整体拦截——Appearance / Theme / About / 发送日志在未安装时也可见可点；
 * 仅需 root 的 section（更新开关 / ProfileTemplate / Feature / Builtin / Snapshot / Advanced / 卸载）保留 KsuIsValid。
 * 不伪造 root 状态（AC-17）。
 */
@Composable
fun SettingPagerCoui(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    val snackBarHost = remember { SnackbarHostState() }
    val showUninstallDialog = rememberSaveable { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }

    UninstallDialog(
        show = showUninstallDialog.value,
        onDismissRequest = { showUninstallDialog.value = false },
    )

    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(title = stringResource(R.string.settings))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.md),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            // ---- 无需 root：未安装态可见可点 ----
            CouiAppearanceSection(uiState, actions)

            // ---- 需 root：保留 KsuIsValid 门控 ----
            KsuIsValid { CouiUpdateSection(uiState, actions) }
            KsuIsValid { CouiProfileTemplateSection(actions) }
            KsuIsValid {
                CouiFeatureSection(uiState, actions)
                CouiBuiltinSection(uiState, actions)
                CouiDynamicManagersSection(actions)
                CouiSnapshotSection(actions)
                CouiAdvancedSection(uiState, actions)
            }
            if (uiState.isLkmMode) {
                KsuIsValid {
                    CouiNavItem(
                        icon = Icons.Filled.Delete,
                        title = stringResource(R.string.settings_uninstall),
                        enabled = !uiState.isLateLoadMode,
                        onClick = { showUninstallDialog.value = true },
                    )
                }
            }

            CouiAboutSection(
                onSendLog = { showBottomSheet = true },
                onOpenAbout = actions.onOpenAbout,
            )

            Spacer(Modifier.height(bottomInnerPadding + CouiSpace.lg))
        }
    }

    if (showBottomSheet) {
        CouiSendLogSheet(
            onDismiss = { showBottomSheet = false },
            snackbarHostState = snackBarHost,
        )
    }
}

@Composable
private fun CouiUpdateSection(uiState: SettingsUiState, actions: SettingsScreenActions) {
    CouiCard {
        CouiToggleItem(
            icon = Icons.Filled.SystemUpdate,
            title = stringResource(R.string.settings_check_update),
            subtitle = stringResource(R.string.settings_check_update_summary),
            checked = uiState.checkUpdate,
            enabled = true,
            onCheckedChange = actions.onSetCheckUpdate,
            showDivider = true,
        )
        CouiToggleItem(
            icon = Icons.Filled.SystemUpdateAlt,
            title = stringResource(R.string.settings_module_check_update),
            subtitle = stringResource(R.string.settings_check_update_summary),
            checked = uiState.checkModuleUpdate,
            enabled = true,
            onCheckedChange = actions.onSetCheckModuleUpdate,
            showDivider = false,
        )
    }
}

@Composable
private fun CouiAppearanceSection(uiState: SettingsUiState, actions: SettingsScreenActions) {
    val items = listOf(
        stringResource(R.string.settings_ui_mode_miuix),
        stringResource(R.string.settings_ui_mode_material),
        stringResource(R.string.settings_ui_mode_life_design),
        stringResource(R.string.settings_ui_mode_coui),
    )
    val selectedIndex = UiMode.entries.indexOfFirst { it.value == uiState.uiMode }.coerceAtLeast(0)
    val currentSummary = when (UiMode.entries.getOrNull(selectedIndex)) {
        UiMode.Life -> stringResource(R.string.settings_ui_mode_life_design_summary)
        UiMode.Coui -> stringResource(R.string.settings_ui_mode_coui_summary)
        else -> stringResource(R.string.settings_ui_mode_summary)
    }
    var showModeDialog by remember { mutableStateOf(false) }
    if (showModeDialog) {
        CouiSingleSelectDialog(
            visible = true,
            title = stringResource(R.string.settings_ui_mode),
            items = UiMode.entries.toList(),
            selectedItem = UiMode.entries.getOrNull(selectedIndex) ?: UiMode.Miuix,
            itemTitle = { items[it.ordinal] },
            onConfirm = { actions.onSetUiModeIndex(it.ordinal); showModeDialog = false },
            onDismiss = { showModeDialog = false },
        )
    }
    CouiCard {
        CouiListItem(
            title = stringResource(R.string.settings_ui_mode),
            subtitle = currentSummary,
            icon = Icons.Filled.DisplaySettings,
            value = items.getOrNull(selectedIndex),
            onClick = { showModeDialog = true },
            showChevron = true,
            showDivider = true,
        )
        CouiListItem(
            title = stringResource(R.string.settings_theme),
            subtitle = stringResource(R.string.settings_theme_summary),
            icon = Icons.Filled.Palette,
            onClick = actions.onOpenTheme,
            showChevron = true,
            showDivider = true,
        )
        CouiListItem(
            title = stringResource(R.string.settings_manager_title),
            subtitle = stringResource(R.string.settings_manager_title_summary),
            icon = Icons.Filled.Description,
            onClick = actions.onOpenManagerTitleDialog,
            showChevron = true,
            showDivider = false,
        )
    }
}

@Composable
private fun CouiProfileTemplateSection(actions: SettingsScreenActions) {
    CouiCard {
        CouiNavItem(
            icon = Icons.Filled.Description,
            title = stringResource(R.string.settings_profile_template),
            subtitle = stringResource(R.string.settings_profile_template_summary),
            onClick = actions.onOpenProfileTemplate,
            showDivider = false,
        )
    }
}

@Composable
private fun CouiFeatureSection(uiState: SettingsUiState, actions: SettingsScreenActions) {
    val suCompatItems = listOf(
        stringResource(R.string.settings_mode_enable_by_default),
        stringResource(R.string.settings_mode_disable_until_reboot),
        stringResource(R.string.settings_mode_disable_always),
    )
    var showSuCompatDialog by remember { mutableStateOf(false) }
    if (showSuCompatDialog) {
        CouiSingleSelectDialog(
            visible = true,
            title = stringResource(R.string.settings_sucompat),
            items = suCompatItems.indices.toList(),
            selectedItem = uiState.suCompatMode,
            itemTitle = { suCompatItems[it] },
            onConfirm = { actions.onSetSuCompatMode(it); showSuCompatDialog = false },
            onDismiss = { showSuCompatDialog = false },
        )
    }
    CouiCard {
        CouiListItem(
            title = stringResource(R.string.settings_sucompat),
            subtitle = couiStatusSummary(uiState.suCompatStatus, R.string.settings_sucompat_summary),
            icon = Icons.Filled.AdminPanelSettings,
            value = suCompatItems.getOrNull(uiState.suCompatMode),
            onClick = { showSuCompatDialog = true },
            showChevron = true,
            showDivider = true,
        )
        CouiToggleItem(Icons.Filled.LayersClear, stringResource(R.string.settings_kernel_umount),
            couiStatusSummary(uiState.kernelUmountStatus, R.string.settings_kernel_umount_summary),
            uiState.isKernelUmountEnabled, uiState.kernelUmountStatus == "supported", actions.onSetKernelUmountEnabled, true)
        CouiToggleItem(Icons.Filled.Security, stringResource(R.string.settings_selinux_hide),
            couiStatusSummary(uiState.selinuxHideStatus, R.string.settings_selinux_hide_summary),
            uiState.isSelinuxHideEnabled, uiState.selinuxHideStatus == "supported", actions.onSetSelinuxHideEnabled, true)
        CouiToggleItem(Icons.AutoMirrored.Filled.Article, stringResource(R.string.settings_sulog),
            couiStatusSummary(uiState.sulogStatus, R.string.settings_sulog_summary),
            uiState.isSulogEnabled, uiState.sulogStatus == "supported", actions.onSetSulogEnabled, true)
        CouiToggleItem(Icons.Filled.Adb, stringResource(R.string.settings_adb_root),
            couiStatusSummary(uiState.adbRootStatus, R.string.settings_adb_root_summary),
            uiState.isAdbRootEnabled, uiState.adbRootStatus == "supported", actions.onSetAdbRootEnabled, true)
        CouiToggleItem(Icons.Filled.VerifiedUser, stringResource(R.string.settings_shell_su_adb_only),
            couiStatusSummary(uiState.shellSuAdbOnlyStatus, R.string.settings_shell_su_adb_only_summary),
            uiState.isShellSuAdbOnlyEnabled, uiState.shellSuAdbOnlyStatus == "supported", actions.onSetShellSuAdbOnlyEnabled, true)
        CouiToggleItem(Icons.Filled.RestartAlt, stringResource(R.string.settings_soft_reboot),
            stringResource(R.string.settings_soft_reboot_summary),
            uiState.isLateLoadMode || uiState.useSoftReboot, !uiState.isLateLoadMode, actions.onSetUseSoftReboot, false)
    }
}

@Composable
private fun CouiBuiltinSection(uiState: SettingsUiState, actions: SettingsScreenActions) {
    CouiCard {
        CouiNavItem(
            icon = Icons.Filled.Memory,
            title = stringResource(R.string.builtin_zygisk_title),
            subtitle = builtinSummaryText(uiState.builtin.component(BuiltinComponentId.Zygisk)),
            onClick = actions.onOpenBuiltinZygisk,
            showDivider = true,
        )
        CouiNavItem(
            icon = Icons.Filled.Layers,
            title = stringResource(R.string.builtin_meta_title),
            subtitle = builtinSummaryText(uiState.builtin.component(BuiltinComponentId.Metamodule)),
            onClick = actions.onOpenBuiltinMetamodule,
            showDivider = false,
        )
    }
}

@Composable
private fun CouiDynamicManagersSection(actions: SettingsScreenActions) {
    CouiCard {
        CouiNavItem(
            icon = Icons.Filled.AdminPanelSettings,
            title = stringResource(R.string.settings_dynamic_managers),
            subtitle = stringResource(R.string.settings_dynamic_managers_summary),
            onClick = actions.onOpenDynamicManagers,
            showDivider = false,
        )
    }
}

@Composable
private fun CouiSnapshotSection(actions: SettingsScreenActions) {
    CouiCard {
        CouiNavItem(
            icon = Icons.Filled.Backup,
            title = stringResource(R.string.snapshot_settings_entry),
            subtitle = stringResource(R.string.snapshot_settings_entry_summary),
            onClick = actions.onOpenSnapshot,
            showDivider = false,
        )
    }
}

@Composable
private fun CouiAdvancedSection(uiState: SettingsUiState, actions: SettingsScreenActions) {
    CouiCard {
        CouiToggleItem(Icons.AutoMirrored.Filled.Rule, stringResource(R.string.settings_umount_modules_default),
            stringResource(R.string.settings_umount_modules_default_summary), uiState.isDefaultUmountModules,
            true, actions.onSetDefaultUmountModules, true)
        CouiToggleItem(Icons.Filled.DeveloperMode, stringResource(R.string.enable_web_debugging),
            stringResource(R.string.enable_web_debugging_summary), uiState.enableWebDebugging,
            true, actions.onSetEnableWebDebugging, true)
        CouiToggleItem(Icons.Filled.FlashOn, stringResource(R.string.settings_auto_jailbreak),
            stringResource(R.string.settings_auto_jailbreak_summary), uiState.autoJailbreak,
            uiState.isLateLoadMode, actions.onSetAutoJailbreak, false)
    }
}

@Composable
private fun CouiAboutSection(onSendLog: () -> Unit, onOpenAbout: () -> Unit) {
    CouiCard {
        CouiNavItem(Icons.Filled.BugReport, stringResource(R.string.send_log),
            onClick = onSendLog, showDivider = true)
        CouiNavItem(Icons.Filled.Info, stringResource(R.string.about),
            onClick = onOpenAbout, showDivider = false)
    }
}

@Composable
private fun CouiToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean,
) {
    CouiListItem(
        title = title,
        subtitle = subtitle,
        icon = icon,
        enabled = enabled,
        trailing = { CouiSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled) },
        showDivider = showDivider,
    )
}

@Composable
private fun CouiNavItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    enabled: Boolean = true,
    showDivider: Boolean = true,
    onClick: () -> Unit,
) {
    CouiListItem(
        title = title,
        subtitle = subtitle,
        icon = icon,
        enabled = enabled,
        onClick = if (enabled) onClick else null,
        showChevron = enabled,
        showDivider = showDivider,
    )
}

@Composable
private fun couiStatusSummary(status: String, normalRes: Int): String = when (status) {
    "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
    "managed" -> stringResource(R.string.feature_status_managed_summary)
    "forced" -> stringResource(R.string.feature_status_forced_summary)
    else -> stringResource(normalRes)
}
