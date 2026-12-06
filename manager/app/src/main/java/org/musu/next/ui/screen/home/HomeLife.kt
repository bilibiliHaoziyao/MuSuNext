package org.musu.next.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.musu.next.Natives
import org.musu.next.R
import org.musu.next.ui.component.WarningLevel
import org.musu.next.ui.component.dialog.rememberConfirmDialog
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeTag
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.component.rebootlistpopup.RebootListPopup
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life Design variant of [HomePagerMaterial]. State reads, conditions and actions are identical. */
@Composable
fun HomePagerLife(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        LifeTopBar(
            title = state.managerTitle.ifBlank { stringResource(R.string.app_name) },
            actions = { RebootListPopup() },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LifeSpace.gutter),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        ) {
            if (state.checkUpdateEnabled) {
                UpdateCard(state = state, actions = actions)
            }
            if (state.showManagerPrBuildWarning) {
                WarningCardLife(stringResource(R.string.home_pr_build_warning), WarningLevel.Notice)
            } else if (state.showKernelPrBuildWarning) {
                WarningCardLife(stringResource(R.string.home_pr_kernel_warning), WarningLevel.Notice)
            }
            if (state.showGkiWarning) {
                WarningCardLife(stringResource(R.string.home_gki_warning), WarningLevel.Notice)
            }
            if (state.requiresNewKernel) {
                WarningCardLife(
                    stringResource(
                        if (state.canInstallKernelUpdate) R.string.require_kernel_version
                        else R.string.require_kernel_version_gki,
                    ),
                    onClick = if (state.canInstallKernelUpdate) actions.onInstallClick else null,
                )
            }
            if (state.requiresNewManager) {
                WarningCardLife(stringResource(R.string.require_manager_version))
            }
            if (state.showRootWarning) {
                WarningCardLife(stringResource(R.string.grant_root_failed))
            }
            StatusCard(state = state, actions = actions)
            LifeInfoCard(systemInfo = state.systemInfo)
            LifeSupportLinks(onOpenUrl = actions.onOpenUrl)
            Spacer(
                Modifier.height(
                    bottomInnerPadding + if (!Natives.isFullFeatured()) {
                        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    } else {
                        0.dp
                    },
                ),
            )
        }
    }
}

@Composable
private fun UpdateCard(state: HomeUiState, actions: HomeActions) {
    val newVersion = state.latestVersionInfo
    val title = stringResource(id = R.string.module_changelog)
    val updateText = stringResource(id = R.string.module_update)

    AnimatedVisibility(
        visible = state.hasUpdate,
        enter = fadeIn() + expandVertically(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        val updateDialog = rememberConfirmDialog(onConfirm = { actions.onUpdateClick() })
        WarningCardLife(
            message = stringResource(id = R.string.new_version_available, newVersion.versionCode),
            level = WarningLevel.Notice,
            onClick = {
                if (newVersion.changelog.isEmpty()) {
                    actions.onUpdateClick()
                } else {
                    updateDialog.showConfirm(
                        title = title,
                        content = newVersion.changelog,
                        markdown = true,
                        confirm = updateText,
                    )
                }
            },
        )
    }
}

@Composable
private fun StatusCard(state: HomeUiState, actions: HomeActions) {
    val palette = LocalLifePalette.current
    val ksuActive = state.ksuVersion != null
    val notInstalled = !ksuActive && state.kernelVersion.isGKI()
    // First frames: nothing probed yet, so no verdict may be rendered. Same for a probe that
    // threw — "couldn't read" is not "unsupported". Neither card is clickable.
    val probing = !state.isProbed
    val probeFailed = !probing && state.probeError != null
    val actionable = !probing && !probeFailed

    val statusIcon = when {
        probing -> Icons.Outlined.HourglassEmpty
        probeFailed -> Icons.Outlined.ErrorOutline
        ksuActive -> Icons.Rounded.CheckCircle
        notInstalled -> Icons.Rounded.Warning
        else -> Icons.Rounded.Block
    }
    val statusTitle = when {
        probing -> stringResource(R.string.home_probing)
        probeFailed -> stringResource(R.string.home_probe_failed)
        ksuActive -> stringResource(R.string.home_working)
        notInstalled -> stringResource(R.string.home_not_installed)
        else -> stringResource(R.string.home_unsupported)
    }
    val statusSummary = when {
        probing -> stringResource(R.string.home_probing_summary)
        probeFailed -> stringResource(R.string.home_probe_failed_summary)
        ksuActive -> stringResource(R.string.home_working_version, "${state.ksuVersion}-${state.kernelUAPIVersion}")
        notInstalled -> stringResource(R.string.home_click_to_install)
        else -> stringResource(R.string.home_unsupported_reason)
    }
    val workingMode = if (ksuActive) {
        when (state.lkmMode) {
            null -> ""
            true -> "LKM"
            else -> "GKI"
        }
    } else {
        ""
    }
    val statusTone = when {
        probing -> palette.textMuted
        probeFailed -> palette.danger
        ksuActive -> palette.success
        else -> palette.danger
    }

    LifeCard(
        onClick = if (actionable && !state.isLateLoadMode) actions.onInstallClick else null,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeIcon(statusIcon, statusTitle, statusTone, Modifier.size(24.dp))
            Spacer(Modifier.width(LifeSpace.md))
            LifeText(
                text = statusTitle,
                color = palette.text,
                fontSize = LifeType.title,
                fontWeight = LifeType.semiBold,
                lineHeight = LifeType.titleLineHeight,
                modifier = Modifier.weight(1f),
            )
            if (ksuActive && workingMode.isNotEmpty()) {
                LifeTag(text = workingMode, mono = true)
            }
        }
        Spacer(Modifier.height(LifeSpace.sm))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeText(
                text = statusSummary,
                color = palette.textMuted,
                fontSize = LifeType.body,
                lineHeight = LifeType.bodyLineHeight,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (state.showCustomLkmBadge) {
                Spacer(Modifier.width(LifeSpace.sm))
                LifeTag(text = stringResource(R.string.home_lkm_custom))
            }
        }
        if (ksuActive && state.isSafeMode) {
            LifeTag(text = stringResource(R.string.safe_mode))
        }
        if (ksuActive && state.isLateLoadMode) {
            LifeTag(text = stringResource(R.string.jailbreak_mode))
        }
    }
}
