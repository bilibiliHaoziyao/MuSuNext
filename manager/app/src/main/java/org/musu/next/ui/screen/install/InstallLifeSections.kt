package org.musu.next.ui.screen.install

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.dialog.rememberConfirmDialog
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeSwitch
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.LkmSelection

@Composable
internal fun SelectInstallMethodLife(uiState: InstallUiState, actions: InstallScreenActions) {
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

    Column(modifier = Modifier.fillMaxWidth()) {
        key(uiState.installMethodOptions.size) {
            uiState.installMethodOptions.forEach { option ->
                val selected = option.javaClass == uiState.installMethod?.javaClass
                RadioRow(
                    label = stringResource(option.label),
                    summary = option.summary,
                    selected = selected,
                    onClick = { onClick(option) },
                )
            }
        }
    }
}

@Composable
private fun RadioRow(label: String, summary: String?, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalLifePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(LifeSpace.lg)
                .border(
                    LifeSpace.hairline,
                    if (selected) palette.primary else palette.outline,
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(LifeSpace.sm)
                        .background(palette.primary, CircleShape),
                )
            }
        }
        Spacer(Modifier.width(LifeSpace.md))
        Column(modifier = Modifier.weight(1f)) {
            LifeText(
                text = label,
                color = if (selected) palette.primary else palette.text,
                fontSize = LifeType.body,
                fontWeight = if (selected) LifeType.semiBold else LifeType.regular,
                lineHeight = LifeType.bodyLineHeight,
                maxLines = 1,
            )
            if (!summary.isNullOrEmpty()) {
                Spacer(Modifier.height(LifeSpace.xs))
                LifeText(
                    text = summary,
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    lineHeight = LifeType.captionLineHeight,
                    maxLines = 3,
                )
            }
        }
    }
}

@Composable
internal fun PartitionSectionLife(uiState: InstallUiState, onSelectPartition: (Int) -> Unit) {
    val isDownload = uiState.installMethod is InstallMethod.DownloadFile
    val partitionItems = if (isDownload) uiState.remoteDisplayPartitions else uiState.displayPartitions
    val partitionIndex = if (isDownload) uiState.remotePartitionSelectionIndex else uiState.partitionSelectionIndex
    if (partitionItems.isEmpty()) return
    val title = if (isDownload) {
        stringResource(R.string.install_select_partition)
    } else {
        "${stringResource(R.string.install_select_partition)} (${uiState.slotSuffix})"
    }
    LifeListItem(
        title = title,
        value = partitionItems.getOrNull(partitionIndex),
        icon = Icons.Filled.Edit,
        enabled = uiState.canSelectPartition,
        showChevron = false,
        onClick = if (uiState.canSelectPartition) {
            { onSelectPartition((partitionIndex + 1) % partitionItems.size) }
        } else null,
    )
}

@Composable
internal fun LkmSectionLife(uiState: InstallUiState, actions: InstallScreenActions) {
    val selectedName = (uiState.lkmSelection as? LkmSelection.LkmUri)?.uri?.lastPathSegment ?: "(file)"
    LifeListItem(
        title = stringResource(R.string.install_upload_lkm_file),
        subtitle = if (uiState.lkmSelection is LkmSelection.LkmUri) {
            stringResource(R.string.selected_lkm, selectedName)
        } else null,
        icon = Icons.AutoMirrored.Filled.DriveFileMove,
        showChevron = uiState.lkmSelection !is LkmSelection.LkmUri,
        trailing = if (uiState.lkmSelection is LkmSelection.LkmUri) {
            {
                LifeIcon(
                    Icons.Filled.Close,
                    stringResource(android.R.string.cancel),
                    LocalLifePalette.current.textMuted,
                    Modifier.size(LifeSpace.xl),
                )
            }
        } else null,
        onClick = {
            if (uiState.lkmSelection is LkmSelection.LkmUri) actions.onClearLkm() else actions.onUploadLkm()
        },
    )
}

@Composable
internal fun BackupSectionLife(uiState: InstallUiState, onSelectForceBackup: (Boolean) -> Unit) {
    if (!uiState.canForceBackup) return
    LifeListItem(
        title = stringResource(R.string.install_force_backup),
        subtitle = stringResource(R.string.install_force_backup_summary),
        showChevron = false,
        trailing = {
            LifeSwitch(checked = uiState.forceBackup, onCheckedChange = onSelectForceBackup)
        },
    )
}

@Composable
internal fun AdvancedSectionLife(uiState: InstallUiState, actions: InstallScreenActions) {
    val palette = LocalLifePalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = actions.onAdvancedOptionsClicked)
                .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LifeText(
                text = stringResource(R.string.advanced_options),
                color = palette.text,
                fontSize = LifeType.body,
                lineHeight = LifeType.bodyLineHeight,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            LifeIcon(
                Icons.Filled.ExpandMore,
                stringResource(R.string.expand),
                palette.textMuted,
                Modifier
                    .size(LifeSpace.xl)
                    .rotate(if (uiState.advancedOptionsShown) 180f else 0f),
            )
        }
        AnimatedVisibility(
            visible = uiState.advancedOptionsShown,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column {
                SwitchRow(
                    title = stringResource(R.string.allow_shell),
                    subtitle = stringResource(R.string.allow_shell_summary),
                    checked = uiState.allowShell,
                    onCheckedChange = actions.onSelectAllowShell,
                )
                SwitchRow(
                    title = stringResource(R.string.enable_adb),
                    subtitle = stringResource(R.string.enable_adb_summary),
                    checked = uiState.enableAdb,
                    onCheckedChange = actions.onSelectEnableAdb,
                )
            }
        }
    }
}

@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    LifeListItem(
        title = title,
        subtitle = subtitle,
        showChevron = false,
        trailing = { LifeSwitch(checked = checked, onCheckedChange = onCheckedChange) },
    )
}
