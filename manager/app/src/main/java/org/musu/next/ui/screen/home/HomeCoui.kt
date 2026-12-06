package org.musu.next.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.musu.next.Natives
import org.musu.next.R
import org.musu.next.ui.component.WarningLevel
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiTag
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTone
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.dialog.rememberConfirmDialog
import org.musu.next.ui.component.rebootlistpopup.RebootListPopup
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI variant of [HomePagerLife]. 状态读取 / 条件 / actions 与 Life 版逐字一致，仅换 COUI 视觉
 * （R24 大圆角卡片 + 三级标签灰阶 + 亮蓝主色，Spec §4 / DESIGN.md §6）。
 */
@Composable
fun HomeCoui(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        CouiTopBar(
            title = state.managerTitle.ifBlank { stringResource(R.string.app_name) },
            actions = { RebootListPopup() },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.md),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            if (state.checkUpdateEnabled) {
                CouiUpdateCard(state = state, actions = actions)
            }
            if (state.showManagerPrBuildWarning) {
                CouiWarningCard(stringResource(R.string.home_pr_build_warning), WarningLevel.Notice)
            } else if (state.showKernelPrBuildWarning) {
                CouiWarningCard(stringResource(R.string.home_pr_kernel_warning), WarningLevel.Notice)
            }
            if (state.showGkiWarning) {
                CouiWarningCard(stringResource(R.string.home_gki_warning), WarningLevel.Notice)
            }
            if (state.requiresNewKernel) {
                CouiWarningCard(
                    stringResource(
                        if (state.canInstallKernelUpdate) R.string.require_kernel_version
                        else R.string.require_kernel_version_gki,
                    ),
                    onClick = if (state.canInstallKernelUpdate) actions.onInstallClick else null,
                )
            }
            if (state.requiresNewManager) {
                CouiWarningCard(stringResource(R.string.require_manager_version))
            }
            if (state.showRootWarning) {
                CouiWarningCard(stringResource(R.string.grant_root_failed))
            }
            CouiStatusCard(state = state, actions = actions)
            CouiInfoCard(systemInfo = state.systemInfo)
            CouiSupportLinks(onOpenUrl = actions.onOpenUrl)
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
private fun CouiUpdateCard(state: HomeUiState, actions: HomeActions) {
    val newVersion = state.latestVersionInfo
    val title = stringResource(id = R.string.module_changelog)
    val updateText = stringResource(id = R.string.module_update)
    AnimatedVisibility(
        visible = state.hasUpdate,
        enter = fadeIn() + expandVertically(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        val updateDialog = rememberConfirmDialog(onConfirm = { actions.onUpdateClick() })
        CouiWarningCard(
            message = stringResource(id = R.string.new_version_available, newVersion.versionCode),
            level = WarningLevel.Notice,
            onClick = {
                if (newVersion.changelog.isEmpty()) {
                    actions.onUpdateClick()
                } else {
                    updateDialog.showConfirm(title = title, content = newVersion.changelog, markdown = true, confirm = updateText)
                }
            },
        )
    }
}

/** 语义提示卡：R24 surface 卡 + 语义色文字（颜色 + 文字双信号），点击行为与 Life 一致。 */
@Composable
private fun CouiWarningCard(
    message: String,
    level: WarningLevel = WarningLevel.Error,
    onClick: (() -> Unit)? = null,
) {
    val palette = LocalCouiPalette.current
    val contentColor = when (level) {
        WarningLevel.Error -> palette.errorText
        WarningLevel.Notice -> palette.infoText
    }
    CouiCard(onClick = onClick) {
        CouiText(
            text = message,
            color = contentColor,
            fontSize = CouiType.body,
            lineHeight = CouiType.bodyLineHeight,
            maxLines = 6,
        )
    }
}

/** 首页主角状态卡：状态点 + 主标题 + 灰阶摘要 + LKM/GKI 等标签，点击进安装流程。 */
@Composable
private fun CouiStatusCard(state: HomeUiState, actions: HomeActions) {
    val palette = LocalCouiPalette.current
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
    val statusColor = when {
        probing -> palette.textMuted
        probeFailed -> palette.error
        ksuActive -> palette.success
        else -> palette.error
    }

    CouiCard(onClick = if (actionable && !state.isLateLoadMode) actions.onInstallClick else null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CouiIcon(
                imageVector = statusIcon,
                contentDescription = statusTitle,
                tint = statusColor,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(CouiSpace.md))
            CouiText(
                text = statusTitle,
                color = palette.text,
                fontSize = CouiType.title,
                fontWeight = CouiType.medium,
                lineHeight = CouiType.titleLineHeight,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            if (ksuActive && workingMode.isNotEmpty()) {
                CouiTag(text = workingMode, tone = CouiTone.Info)
            }
        }
        Spacer(Modifier.height(CouiSpace.sm))
        CouiText(
            text = statusSummary,
            color = palette.textMuted,
            fontSize = CouiType.body,
            lineHeight = CouiType.bodyLineHeight,
            maxLines = 4,
        )
        val badges = buildList {
            if (state.showCustomLkmBadge) add(stringResource(R.string.home_lkm_custom))
            if (ksuActive && state.isSafeMode) add(stringResource(R.string.safe_mode))
            if (ksuActive && state.isLateLoadMode) add(stringResource(R.string.jailbreak_mode))
        }
        if (badges.isNotEmpty()) {
            Spacer(Modifier.height(CouiSpace.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
                badges.forEach { CouiTag(text = it, tone = CouiTone.Neutral) }
            }
        }
    }
}

@Composable
private fun CouiSupportLinks(onOpenUrl: (String) -> Unit) {
    val learnMoreUrl = stringResource(R.string.home_learn_kernelsu_url)
    CouiCard {
        CouiListItem(
            title = stringResource(R.string.home_learn_kernelsu),
            subtitle = stringResource(R.string.home_click_to_learn_kernelsu),
            icon = Icons.AutoMirrored.Filled.MenuBook,
            onClick = { onOpenUrl(learnMoreUrl) },
            showChevron = true,
            showDivider = false,
        )
    }
}

@Composable
private fun CouiInfoCard(systemInfo: SystemInfo) {
    val selinuxDisplay = when (systemInfo.selinuxStatus) {
        "Enforcing" -> stringResource(R.string.selinux_status_enforcing)
        "Permissive" -> stringResource(R.string.selinux_status_permissive)
        "Disabled" -> stringResource(R.string.selinux_status_disabled)
        else -> stringResource(R.string.selinux_status_unknown)
    }
    val seccompDisplay = when (systemInfo.seccompStatus) {
        -1 -> stringResource(R.string.seccomp_status_not_supported)
        0 -> stringResource(R.string.seccomp_status_disabled)
        1 -> stringResource(R.string.seccomp_status_strict)
        2 -> stringResource(R.string.seccomp_status_filter)
        else -> stringResource(R.string.seccomp_status_unknown)
    }
    Column(verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap)) {
        CouiCard {
            CouiInfoRow(Icons.Filled.Tag, stringResource(R.string.home_manager_version), systemInfo.managerVersion, true)
            CouiInfoRow(Icons.Filled.DeveloperBoard, stringResource(R.string.home_kernel), systemInfo.kernelVersion, true)
            CouiInfoRow(Icons.Filled.Smartphone, stringResource(R.string.home_device_model), systemInfo.deviceModel, true)
            CouiInfoRow(Icons.Filled.Fingerprint, stringResource(R.string.home_fingerprint), systemInfo.fingerprint, false)
        }
        CouiCard {
            CouiInfoRow(Icons.Filled.Security, stringResource(R.string.home_selinux_status), selinuxDisplay, true)
            CouiInfoRow(Icons.Filled.FilterList, stringResource(R.string.home_seccomp_status), seccompDisplay, false)
        }
    }
}

@Composable
private fun CouiInfoRow(icon: ImageVector, label: String, content: String, showDivider: Boolean) {
    CouiListItem(
        title = label,
        subtitle = content,
        icon = icon,
        showDivider = showDivider,
    )
}
