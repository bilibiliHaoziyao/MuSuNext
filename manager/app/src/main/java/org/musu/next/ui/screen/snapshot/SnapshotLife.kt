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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import org.musu.next.R
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life Design variant of [SnapshotScreenMaterial]; state/actions are copied verbatim, only the
 * visual layer is rebuilt with Life tokens/components. Dialogs are Foundation `Dialog` + Life
 * shapes (no Material3 AlertDialog).
 */
@Composable
fun SnapshotScreenLife(
    state: SnapshotUiState,
    actions: SnapshotActions,
) {
    val palette = LocalLifePalette.current
    var pendingRestore by remember { mutableStateOf<SnapshotInfo?>(null) }

    if (pendingRestore != null) {
        LifeConfirmDialog(
            title = stringResource(R.string.snapshot_restore_confirm_title),
            text = stringResource(R.string.snapshot_restore_confirm_text),
            confirmText = stringResource(R.string.snapshot_restore_confirm),
            onConfirm = {
                val path = pendingRestore?.path ?: return@LifeConfirmDialog
                pendingRestore = null
                actions.onRestore(path)
            },
            onDismiss = { pendingRestore = null },
        )
    }

    val needReboot = state.restoreNeedReboot
    if (needReboot != null) {
        LifeConfirmDialog(
            title = stringResource(R.string.snapshot_restore_success),
            text = stringResource(
                if (needReboot) R.string.snapshot_need_reboot
                else R.string.snapshot_restore_success_detail,
            ),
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
        LifeTopBar(
            title = stringResource(R.string.snapshot_title),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = LifeSpace.gutter,
                end = LifeSpace.gutter,
                top = LifeSpace.md,
                bottom = LifeSpace.xxl,
            ),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        ) {
            item(key = "intro") {
                LifeCard {
                    LifeText(
                        text = stringResource(R.string.snapshot_intro),
                        color = palette.textMuted,
                        fontSize = LifeType.body,
                        lineHeight = LifeType.bodyLineHeight,
                        maxLines = 8,
                    )
                    Spacer(Modifier.height(LifeSpace.lg))
                    LifeButton(
                        text = stringResource(R.string.snapshot_create),
                        onClick = actions.onCreate,
                        enabled = state.busy == SnapshotBusy.None,
                        icon = Icons.Filled.Add,
                    )
                    state.createdPath?.let { path ->
                        Spacer(Modifier.height(LifeSpace.sm))
                        LifeText(
                            text = stringResource(R.string.snapshot_created_hint, path),
                            color = palette.primary,
                            fontSize = LifeType.caption,
                            fontFamily = LifeType.mono,
                            maxLines = 3,
                        )
                    }
                    if (busyText != null) {
                        Spacer(Modifier.height(LifeSpace.sm))
                        LifeText(
                            text = busyText,
                            color = palette.textMuted,
                            fontSize = LifeType.caption,
                        )
                    }
                }
            }

            state.errorMessage?.let { message ->
                item(key = "error") {
                    LifeCard {
                        LifeText(
                            text = stringResource(R.string.snapshot_error, message),
                            color = palette.danger,
                            fontSize = LifeType.body,
                            lineHeight = LifeType.bodyLineHeight,
                            maxLines = 8,
                        )
                        Spacer(Modifier.height(LifeSpace.sm))
                        LifeButton(
                            text = stringResource(R.string.snapshot_retry),
                            onClick = actions.onRefresh,
                            style = LifeButtonStyle.Secondary,
                        )
                    }
                }
            }

            when {
                state.isLoading && state.snapshots.isEmpty() -> {
                    item(key = "loading") {
                        LifeCard {
                            LifeText(
                                text = stringResource(R.string.snapshot_loading),
                                color = palette.textMuted,
                                fontSize = LifeType.body,
                            )
                        }
                    }
                }

                state.snapshots.isEmpty() -> {
                    item(key = "empty") {
                        LifeCard {
                            LifeText(
                                text = stringResource(R.string.snapshot_list_empty),
                                color = palette.textMuted,
                                fontSize = LifeType.body,
                            )
                        }
                    }
                }

                else -> {
                    item(key = "list_title") {
                        LifeText(
                            text = stringResource(R.string.snapshot_list_title),
                            color = palette.primary,
                            fontSize = LifeType.caption,
                            fontWeight = LifeType.semiBold,
                        )
                    }
                    items(state.snapshots, key = { it.path }) { info ->
                        SnapshotItemCardLife(info, state.busy, actions) { pendingRestore = it }
                    }
                }
            }
        }
    }
}

@Composable
private fun SnapshotItemCardLife(
    info: SnapshotInfo,
    busy: SnapshotBusy,
    actions: SnapshotActions,
    onRestoreRequest: (SnapshotInfo) -> Unit,
) {
    val palette = LocalLifePalette.current
    LifeCard {
        LifeText(
            text = info.created ?: stringResource(R.string.snapshot_unknown_time),
            color = palette.text,
            fontSize = LifeType.title,
            fontWeight = LifeType.semiBold,
            lineHeight = LifeType.titleLineHeight,
            maxLines = 2,
        )
        Spacer(Modifier.height(LifeSpace.sm))
        LifeText(
            text = snapshotCountsText(info),
            color = palette.textMuted,
            fontSize = LifeType.caption,
            fontFamily = LifeType.mono,
        )
        LifeText(
            text = stringResource(R.string.snapshot_size, snapshotSizeText(info.size)),
            color = palette.textMuted,
            fontSize = LifeType.caption,
            fontFamily = LifeType.mono,
        )
        Spacer(Modifier.height(LifeSpace.md))
        Row(horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm)) {
            LifeButton(
                text = stringResource(R.string.snapshot_restore),
                onClick = { onRestoreRequest(info) },
                enabled = busy == SnapshotBusy.None,
                style = LifeButtonStyle.Secondary,
                icon = Icons.Filled.Restore,
            )
            LifeButton(
                text = stringResource(R.string.snapshot_delete),
                onClick = { actions.onDelete(info.path) },
                enabled = busy == SnapshotBusy.None,
                style = LifeButtonStyle.Destructive,
                icon = Icons.Filled.Delete,
            )
        }
    }
}

/** Foundation `Dialog` + Life card; mirrors the two Material AlertDialogs on this page. */
