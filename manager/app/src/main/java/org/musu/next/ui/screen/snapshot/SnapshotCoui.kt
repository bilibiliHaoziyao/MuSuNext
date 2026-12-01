package org.musu.next.ui.screen.snapshot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiDialogActions
import org.musu.next.ui.component.coui.CouiDialogFrame
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI variant of [SnapshotScreenLife]. state / actions 逐字一致。 */
@Composable
fun SnapshotScreenCoui(state: SnapshotUiState, actions: SnapshotActions) {
    val palette = LocalCouiPalette.current
    var pendingRestore by remember { mutableStateOf<SnapshotInfo?>(null) }

    if (pendingRestore != null) {
        CouiConfirmDialog(
            title = stringResource(R.string.snapshot_restore_confirm_title),
            text = stringResource(R.string.snapshot_restore_confirm_text),
            confirmText = stringResource(R.string.snapshot_restore_confirm),
            onConfirm = {
                val path = pendingRestore?.path ?: return@CouiConfirmDialog
                pendingRestore = null
                actions.onRestore(path)
            },
            onDismiss = { pendingRestore = null },
        )
    }

    val needReboot = state.restoreNeedReboot
    if (needReboot != null) {
        CouiConfirmDialog(
            title = stringResource(R.string.snapshot_restore_success),
            text = stringResource(if (needReboot) R.string.snapshot_need_reboot else R.string.snapshot_restore_success_detail),
            confirmText = stringResource(android.R.string.ok),
            onConfirm = actions.onDismissRestoreResult,
            onDismiss = actions.onDismissRestoreResult,
        )
    }

    val busyText = when (state.busy) {
        SnapshotBusy.Creating -> stringResource(R.string.snapshot_creating)
        SnapshotBusy.Restoring -> stringResource(R.string.snapshot_restoring)
        SnapshotBusy.Deleting -> stringResource(R.string.snapshot_deleting)
        SnapshotBusy.None -> null
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
            title = stringResource(R.string.snapshot_title),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = CouiSpace.pageGutter, end = CouiSpace.pageGutter, top = CouiSpace.md, bottom = CouiSpace.xl),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            item(key = "intro") {
                CouiCard {
                    CouiText(stringResource(R.string.snapshot_intro), palette.textMuted, CouiType.body, lineHeight = CouiType.bodyLineHeight, maxLines = 8)
                    Spacer(Modifier.height(CouiSpace.lg))
                    CouiButton(
                        text = stringResource(R.string.snapshot_create),
                        onClick = actions.onCreate,
                        enabled = state.busy == SnapshotBusy.None,
                        icon = Icons.Filled.Add,
                    )
                    state.createdPath?.let { path ->
                        Spacer(Modifier.height(CouiSpace.sm))
                        CouiText(stringResource(R.string.snapshot_created_hint, path), palette.accent, CouiType.caption, maxLines = 3)
                    }
                    if (busyText != null) {
                        Spacer(Modifier.height(CouiSpace.sm))
                        CouiText(busyText, palette.textMuted, CouiType.caption)
                    }
                }
            }
            state.errorMessage?.let { message ->
                item(key = "error") {
                    CouiCard {
                        CouiText(stringResource(R.string.snapshot_error, message), palette.errorText, CouiType.body, lineHeight = CouiType.bodyLineHeight, maxLines = 8)
                        Spacer(Modifier.height(CouiSpace.sm))
                        CouiButton(stringResource(R.string.snapshot_retry), actions.onRefresh, style = CouiButtonStyle.Secondary)
                    }
                }
            }
            when {
                state.isLoading && state.snapshots.isEmpty() -> {
                    item(key = "loading") {
                        CouiCard { CouiText(stringResource(R.string.snapshot_loading), palette.textMuted, CouiType.body) }
                    }
                }
                state.snapshots.isEmpty() -> {
                    item(key = "empty") {
                        CouiCard { CouiText(stringResource(R.string.snapshot_list_empty), palette.textMuted, CouiType.body) }
                    }
                }
                else -> {
                    item(key = "list_title") {
                        CouiText(stringResource(R.string.snapshot_list_title), palette.accent, CouiType.body, fontWeight = CouiType.medium)
                    }
                    items(state.snapshots, key = { it.path }) { info ->
                        CouiSnapshotItemCard(info, state.busy, actions) { pendingRestore = it }
                    }
                }
            }
        }
    }
}

@Composable
private fun CouiSnapshotItemCard(
    info: SnapshotInfo,
    busy: SnapshotBusy,
    actions: SnapshotActions,
    onRestoreRequest: (SnapshotInfo) -> Unit,
) {
    val palette = LocalCouiPalette.current
    CouiCard {
        CouiText(info.created ?: stringResource(R.string.snapshot_unknown_time), palette.text, CouiType.title, fontWeight = CouiType.medium, lineHeight = CouiType.titleLineHeight, maxLines = 2)
        Spacer(Modifier.height(CouiSpace.sm))
        CouiText(snapshotCountsText(info), palette.textMuted, CouiType.caption)
        CouiText(stringResource(R.string.snapshot_size, snapshotSizeText(info.size)), palette.textMuted, CouiType.caption)
        Spacer(Modifier.height(CouiSpace.md))
        Row(horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
            CouiButton(
                text = stringResource(R.string.snapshot_restore),
                onClick = { onRestoreRequest(info) },
                enabled = busy == SnapshotBusy.None,
                style = CouiButtonStyle.Secondary,
                icon = Icons.Filled.Restore,
            )
            CouiButton(
                text = stringResource(R.string.snapshot_delete),
                onClick = { actions.onDelete(info.path) },
                enabled = busy == SnapshotBusy.None,
                style = CouiButtonStyle.Destructive,
                icon = Icons.Filled.Delete,
            )
        }
    }
}

@Composable
private fun CouiConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    CouiDialogFrame(visible = true, onDismissRequest = onDismiss, title = title) {
        CouiText(text, LocalCouiPalette.current.textMuted, CouiType.body, lineHeight = CouiType.bodyLineHeight, maxLines = 8)
        CouiDialogActions(confirmText = confirmText, onConfirm = onConfirm, dismissText = stringResource(android.R.string.cancel), onDismiss = onDismiss)
    }
}
