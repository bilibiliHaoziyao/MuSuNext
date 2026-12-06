package org.musu.next.ui.screen.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.Adb
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.data.model.BuiltinComponentId
import org.musu.next.ui.screen.builtin.builtinSummaryText

/** Feature switches. Status summaries and enabled flags are copied from SettingPagerMaterial. */
@Composable
internal fun FeatureSection(uiState: SettingsUiState, actions: SettingsScreenActions) {
    val suCompatModeItems = listOf(
        stringResource(R.string.settings_mode_enable_by_default),
        stringResource(R.string.settings_mode_disable_until_reboot),
        stringResource(R.string.settings_mode_disable_always),
    )

    Column {
        LifeModeSelector(
            icon = Icons.Filled.AdminPanelSettings,
            title = stringResource(R.string.settings_sucompat),
            subtitle = statusSummary(uiState.suCompatStatus, R.string.settings_sucompat_summary),
            items = suCompatModeItems,
            selectedIndex = uiState.suCompatMode,
            onItemSelected = actions.onSetSuCompatMode,
        )
        LifeToggleItem(
            icon = Icons.Filled.LayersClear,
            title = stringResource(R.string.settings_kernel_umount),
            subtitle = statusSummary(uiState.kernelUmountStatus, R.string.settings_kernel_umount_summary),
            checked = uiState.isKernelUmountEnabled,
            enabled = uiState.kernelUmountStatus == "supported",
            onCheckedChange = actions.onSetKernelUmountEnabled,
        )
        LifeToggleItem(
            icon = Icons.Filled.Security,
            title = stringResource(R.string.settings_selinux_hide),
            subtitle = statusSummary(uiState.selinuxHideStatus, R.string.settings_selinux_hide_summary),
            checked = uiState.isSelinuxHideEnabled,
            enabled = uiState.selinuxHideStatus == "supported",
            onCheckedChange = actions.onSetSelinuxHideEnabled,
        )
        LifeToggleItem(
            icon = Icons.AutoMirrored.Filled.Article,
            title = stringResource(R.string.settings_sulog),
            subtitle = statusSummary(uiState.sulogStatus, R.string.settings_sulog_summary),
            checked = uiState.isSulogEnabled,
            enabled = uiState.sulogStatus == "supported",
            onCheckedChange = actions.onSetSulogEnabled,
        )
        LifeToggleItem(
            icon = Icons.Filled.Adb,
            title = stringResource(R.string.settings_adb_root),
            subtitle = statusSummary(uiState.adbRootStatus, R.string.settings_adb_root_summary),
            checked = uiState.isAdbRootEnabled,
            enabled = uiState.adbRootStatus == "supported",
            onCheckedChange = actions.onSetAdbRootEnabled,
        )
        LifeToggleItem(
            icon = Icons.Filled.VerifiedUser,
            title = stringResource(R.string.settings_shell_su_adb_only),
            subtitle = statusSummary(uiState.shellSuAdbOnlyStatus, R.string.settings_shell_su_adb_only_summary),
            checked = uiState.isShellSuAdbOnlyEnabled,
            enabled = uiState.shellSuAdbOnlyStatus == "supported",
            onCheckedChange = actions.onSetShellSuAdbOnlyEnabled,
        )
        LifeToggleItem(
            icon = Icons.Filled.RestartAlt,
            title = stringResource(R.string.settings_soft_reboot),
            subtitle = stringResource(R.string.settings_soft_reboot_summary),
            checked = uiState.isLateLoadMode || uiState.useSoftReboot,
            enabled = !uiState.isLateLoadMode,
            onCheckedChange = actions.onSetUseSoftReboot,
        )
    }
}

/** Built-in components group: two navigation entries showing live state in their summaries. */
@Composable
internal fun BuiltinSection(uiState: SettingsUiState, actions: SettingsScreenActions) {
    Column {
        LifeNavItem(
            icon = Icons.Filled.Memory,
            title = stringResource(R.string.builtin_zygisk_title),
            subtitle = builtinSummaryText(uiState.builtin.component(BuiltinComponentId.Zygisk)),
            onClick = actions.onOpenBuiltinZygisk,
        )
        LifeNavItem(
            icon = Icons.Filled.Layers,
            title = stringResource(R.string.builtin_meta_title),
            subtitle = builtinSummaryText(uiState.builtin.component(BuiltinComponentId.Metamodule)),
            onClick = actions.onOpenBuiltinMetamodule,
        )
    }
}

@Composable
internal fun DynamicManagersSection(actions: SettingsScreenActions) {
    LifeNavItem(
        icon = Icons.Filled.AdminPanelSettings,
        title = stringResource(R.string.settings_dynamic_managers),
        subtitle = stringResource(R.string.settings_dynamic_managers_summary),
        onClick = actions.onOpenDynamicManagers,
    )
}

@Composable
internal fun SnapshotSection(actions: SettingsScreenActions) {
    LifeNavItem(
        icon = Icons.Filled.Backup,
        title = stringResource(R.string.snapshot_settings_entry),
        subtitle = stringResource(R.string.snapshot_settings_entry_summary),
        onClick = actions.onOpenSnapshot,
    )
}

@Composable
internal fun AdvancedSection(uiState: SettingsUiState, actions: SettingsScreenActions) {
    Column {
        LifeToggleItem(
            icon = Icons.AutoMirrored.Filled.Rule,
            title = stringResource(R.string.settings_umount_modules_default),
            subtitle = stringResource(R.string.settings_umount_modules_default_summary),
            checked = uiState.isDefaultUmountModules,
            onCheckedChange = actions.onSetDefaultUmountModules,
        )
        LifeToggleItem(
            icon = Icons.Filled.DeveloperMode,
            title = stringResource(R.string.enable_web_debugging),
            subtitle = stringResource(R.string.enable_web_debugging_summary),
            checked = uiState.enableWebDebugging,
            onCheckedChange = actions.onSetEnableWebDebugging,
        )
        LifeToggleItem(
            icon = Icons.Filled.FlashOn,
            title = stringResource(R.string.settings_auto_jailbreak),
            subtitle = stringResource(R.string.settings_auto_jailbreak_summary),
            checked = uiState.autoJailbreak,
            enabled = uiState.isLateLoadMode,
            onCheckedChange = actions.onSetAutoJailbreak,
        )
    }
}

@Composable
private fun statusSummary(status: String, normalRes: Int): String = when (status) {
    "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
    "managed" -> stringResource(R.string.feature_status_managed_summary)
    "forced" -> stringResource(R.string.feature_status_forced_summary)
    else -> stringResource(normalRes)
}
