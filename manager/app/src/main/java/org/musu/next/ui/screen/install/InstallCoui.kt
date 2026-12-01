package org.musu.next.ui.screen.install

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiRadioRow
import org.musu.next.ui.component.coui.CouiSwitch
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.component.dialog.rememberConfirmDialog
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.util.LkmSelection

/** COUI variant of [InstallScreenLife]. 状态 / 条件 / actions 与 Life 版逐字一致。 */
@Composable
internal fun InstallScreenCoui(
    uiState: InstallUiState,
    actions: InstallScreenActions,
    snackBarHost: SnackbarHostState,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
            title = stringResource(R.string.install),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.md),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            CouiSelectInstallMethod(uiState = uiState, actions = actions)
            CouiPartitionSection(uiState = uiState, onSelectPartition = actions.onSelectPartition)
            CouiLkmSection(uiState = uiState, actions = actions)
            CouiBackupSection(uiState = uiState, onSelectForceBackup = actions.onSelectForceBackup)
            CouiAdvancedSection(uiState = uiState, actions = actions)
            CouiButton(
                text = stringResource(R.string.install_next),
                onClick = actions.onNext,
                enabled = uiState.installMethod != null,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(CouiSpace.sm))
        }
    }
}

@Composable
private fun CouiSelectInstallMethod(uiState: InstallUiState, actions: InstallScreenActions) {
    val confirmDialog = rememberConfirmDialog(
        onConfirm = { actions.onSelectMethod(InstallMethod.DirectInstallToInactiveSlot) },
        onDismiss = null,
    )
    val dialogTitle = stringResource(android.R.string.dialog_alert_title)
    val dialogContent = stringResource(R.string.install_inactive_slot_warning)

    fun onClick(option: InstallMethod) {
        when (option) {
            is InstallMethod.SelectFile -> actions.onSelectBootImage()
            is InstallMethod.DownloadFile -> actions.onDownloadFile()
            is InstallMethod.DirectInstall -> actions.onSelectMethod(option)
            is InstallMethod.DirectInstallToInactiveSlot -> confirmDialog.showConfirm(dialogTitle, dialogContent)
        }
    }

    CouiCard {
        key(uiState.installMethodOptions.size) {
            uiState.installMethodOptions.forEachIndexed { index, option ->
                val selected = option.javaClass == uiState.installMethod?.javaClass
                CouiRadioRow(
                    title = stringResource(option.label),
                    selected = selected,
                    summary = option.summary,
                    onClick = { onClick(option) },
                )
            }
        }
    }
}

@Composable
private fun CouiPartitionSection(uiState: InstallUiState, onSelectPartition: (Int) -> Unit) {
    val isDownload = uiState.installMethod is InstallMethod.DownloadFile
    val partitionItems = if (isDownload) uiState.remoteDisplayPartitions else uiState.displayPartitions
    val partitionIndex = if (isDownload) uiState.remotePartitionSelectionIndex else uiState.partitionSelectionIndex
    if (partitionItems.isEmpty()) return
    val title = if (isDownload) {
        stringResource(R.string.install_select_partition)
    } else {
        "${stringResource(R.string.install_select_partition)} (${uiState.slotSuffix})"
    }
    CouiCard {
        CouiListItem(
            title = title,
            value = partitionItems.getOrNull(partitionIndex),
            icon = Icons.Filled.Edit,
            enabled = uiState.canSelectPartition,
            onClick = if (uiState.canSelectPartition) {
                { onSelectPartition((partitionIndex + 1) % partitionItems.size) }
            } else null,
            showDivider = false,
        )
    }
}

@Composable
private fun CouiLkmSection(uiState: InstallUiState, actions: InstallScreenActions) {
    val palette = LocalCouiPalette.current
    val selectedName = (uiState.lkmSelection as? LkmSelection.LkmUri)?.uri?.lastPathSegment ?: "(file)"
    val isUri = uiState.lkmSelection is LkmSelection.LkmUri
    CouiCard {
        CouiListItem(
            title = stringResource(R.string.install_upload_lkm_file),
            subtitle = if (isUri) stringResource(R.string.selected_lkm, selectedName) else null,
            icon = Icons.AutoMirrored.Filled.DriveFileMove,
            showChevron = !isUri,
            trailing = if (isUri) {
                {
                    CouiIcon(
                        Icons.Filled.Close,
                        stringResource(android.R.string.cancel),
                        palette.textMuted,
                        Modifier.size(20.dp),
                    )
                }
            } else null,
            onClick = { if (isUri) actions.onClearLkm() else actions.onUploadLkm() },
            showDivider = false,
        )
    }
}

@Composable
private fun CouiBackupSection(uiState: InstallUiState, onSelectForceBackup: (Boolean) -> Unit) {
    if (!uiState.canForceBackup) return
    CouiCard {
        CouiListItem(
            title = stringResource(R.string.install_force_backup),
            subtitle = stringResource(R.string.install_force_backup_summary),
            trailing = { CouiSwitch(checked = uiState.forceBackup, onCheckedChange = onSelectForceBackup) },
            showDivider = false,
        )
    }
}

@Composable
private fun CouiAdvancedSection(uiState: InstallUiState, actions: InstallScreenActions) {
    val palette = LocalCouiPalette.current
    CouiCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .couiPressable(true, actions.onAdvancedOptionsClicked, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r4),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CouiSpace.listItemHorizontal, vertical = CouiSpace.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CouiText(
                    text = stringResource(R.string.advanced_options),
                    color = palette.text,
                    fontSize = CouiType.body,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                )
                CouiIcon(
                    Icons.Filled.ExpandMore,
                    stringResource(R.string.expand),
                    palette.textMuted,
                    Modifier
                        .size(24.dp)
                        .rotate(if (uiState.advancedOptionsShown) 180f else 0f),
                )
            }
        }
        AnimatedVisibility(
            visible = uiState.advancedOptionsShown,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column {
                CouiSwitchRow(
                    title = stringResource(R.string.allow_shell),
                    subtitle = stringResource(R.string.allow_shell_summary),
                    checked = uiState.allowShell,
                    onCheckedChange = actions.onSelectAllowShell,
                    showDivider = true,
                )
                CouiSwitchRow(
                    title = stringResource(R.string.enable_adb),
                    subtitle = stringResource(R.string.enable_adb_summary),
                    checked = uiState.enableAdb,
                    onCheckedChange = actions.onSelectEnableAdb,
                    showDivider = false,
                )
            }
        }
    }
}

@Composable
private fun CouiSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean,
) {
    CouiListItem(
        title = title,
        subtitle = subtitle,
        trailing = { CouiSwitch(checked = checked, onCheckedChange = onCheckedChange) },
        showDivider = showDivider,
    )
}
