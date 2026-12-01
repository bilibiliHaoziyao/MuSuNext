package org.musu.next.ui.screen.safety

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiTag
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTone
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.viewmodel.SulogUiState

/** COUI variant of [SafetyEntryLife]. */
@Composable
fun SafetyEntryCoui(
    auditStatus: String,
    envStatus: String,
    actions: SafetyEntryActions,
    bottomInnerPadding: Dp,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(title = stringResource(R.string.safety))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.sm),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            item(key = "intro") {
                CouiText(
                    text = stringResource(R.string.safety_entry_desc),
                    color = LocalCouiPalette.current.textMuted,
                    fontSize = CouiType.body,
                    lineHeight = CouiType.bodyLineHeight,
                    maxLines = 5,
                )
            }
            item(key = "audit") {
                CouiSafetyEntryCard(
                    icon = Icons.Rounded.History,
                    title = stringResource(R.string.safety_entry_audit_title),
                    summary = stringResource(R.string.safety_entry_audit_summary),
                    status = auditStatus,
                    onClick = actions.onOpenAudit,
                )
            }
            item(key = "envcheck") {
                CouiSafetyEntryCard(
                    icon = Icons.Rounded.VisibilityOff,
                    title = stringResource(R.string.safety_entry_env_title),
                    summary = stringResource(R.string.safety_entry_env_summary),
                    status = envStatus,
                    onClick = actions.onOpenEnvCheck,
                )
            }
            item(key = "bottom") {
                Spacer(Modifier.height(bottomInnerPadding + CouiSpace.lg))
            }
        }
    }
}

@Composable
private fun CouiSafetyEntryCard(
    icon: ImageVector,
    title: String,
    summary: String,
    status: String,
    onClick: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    CouiCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CouiIcon(icon, null, palette.primary, Modifier.size(28.dp))
            Spacer(Modifier.width(CouiSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                CouiText(title, palette.text, CouiType.title, fontWeight = CouiType.medium, lineHeight = CouiType.titleLineHeight, maxLines = 1)
                CouiText(summary, palette.textMuted, CouiType.caption, lineHeight = CouiType.captionLineHeight, maxLines = 2)
                Spacer(Modifier.height(CouiSpace.sm))
                CouiText(status, palette.accent, CouiType.body, lineHeight = CouiType.bodyLineHeight, maxLines = 2)
            }
            Spacer(Modifier.width(CouiSpace.sm))
            CouiIcon(Icons.AutoMirrored.Rounded.ArrowForward, null, palette.textTertiary, Modifier.size(20.dp))
        }
    }
}

/** COUI variant of [SafetyAuditLife]. */
@Composable
fun SafetyAuditCoui(
    uiState: SulogUiState,
    actions: SafetyActions,
) {
    val listState = rememberLazyListState()
    val stats = remember(uiState.entries) { aggregateAuditStats(uiState.entries) }
    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
            title = stringResource(R.string.safety_audit_title),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                val palette = LocalCouiPalette.current
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier
                        .size(CouiSpace.touchTarget)
                        .couiPressable(true, actions.onRefresh, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r8, showFocusRing = false),
                    contentAlignment = Alignment.Center,
                ) {
                    CouiIcon(Icons.Rounded.Refresh, stringResource(R.string.refresh_refresh), palette.text, Modifier.size(24.dp))
                }
            },
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.sm),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            item(key = "audit_state") { CouiAuditStateCard(uiState = uiState, actions = actions) }
            if (stats.isEmpty()) {
                if (!uiState.isLoading) {
                    item(key = "empty") {
                        CouiCard {
                            CouiText(
                                text = stringResource(R.string.safety_empty),
                                color = LocalCouiPalette.current.textMuted,
                                fontSize = CouiType.body,
                                lineHeight = CouiType.bodyLineHeight,
                                maxLines = 3,
                            )
                        }
                    }
                }
            } else {
                item(key = "by_app_title") {
                    CouiText(
                        text = stringResource(R.string.safety_by_app),
                        color = LocalCouiPalette.current.accent,
                        fontSize = CouiType.body,
                        fontWeight = CouiType.medium,
                        maxLines = 1,
                    )
                }
                items(stats, key = { it.name }) { stat -> CouiAuditAppCard(stat = stat) }
            }
            item(key = "full_log") {
                CouiCard {
                    CouiListItem(
                        title = stringResource(R.string.safety_view_full_log),
                        icon = Icons.Rounded.HealthAndSafety,
                        onClick = actions.onOpenFullLog,
                        showChevron = true,
                        showDivider = false,
                    )
                }
            }
            item(key = "bottom") { Spacer(Modifier.height(CouiSpace.xl)) }
        }
    }
}

@Composable
private fun CouiAuditStateCard(uiState: SulogUiState, actions: SafetyActions) {
    val palette = LocalCouiPalette.current
    val stateLabel = stringResource(if (uiState.isSulogEnabled) R.string.safety_audit_enabled else R.string.safety_audit_disabled)
    CouiCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CouiIcon(Icons.Rounded.HealthAndSafety, null, palette.primary, Modifier.size(28.dp))
            Spacer(Modifier.width(CouiSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                CouiText(stateLabel, palette.text, CouiType.title, fontWeight = CouiType.medium, maxLines = 1)
                CouiText(stringResource(R.string.safety_audit_title), palette.textMuted, CouiType.caption, maxLines = 1)
            }
            CouiTag(
                text = stateLabel,
                tone = if (uiState.isSulogEnabled) CouiTone.Success else CouiTone.Danger,
            )
        }
        Spacer(Modifier.height(CouiSpace.sm))
        CouiText(
            text = stringResource(R.string.safety_audit_summary),
            color = palette.textMuted,
            fontSize = CouiType.caption,
            lineHeight = CouiType.captionLineHeight,
            maxLines = 3,
        )
        if (!uiState.isSulogEnabled) {
            Spacer(Modifier.height(CouiSpace.md))
            CouiButton(
                text = stringResource(R.string.safety_audit_enable),
                onClick = actions.onEnableSulog,
                style = CouiButtonStyle.Secondary,
            )
        }
    }
}

@Composable
private fun CouiAuditAppCard(stat: AuditAppStat) {
    val palette = LocalCouiPalette.current
    CouiCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CouiIcon(Icons.Rounded.History, null, palette.primary, Modifier.size(24.dp))
            Spacer(Modifier.width(CouiSpace.md))
            CouiText(stat.name, palette.text, CouiType.title, fontWeight = CouiType.medium, lineHeight = CouiType.titleLineHeight, modifier = Modifier.weight(1f), maxLines = 1)
            CouiTag(text = "${stat.total}", neutral = true)
        }
        Spacer(Modifier.height(CouiSpace.xs))
        CouiText(auditTypeSummary(stat), palette.textMuted, CouiType.caption, lineHeight = CouiType.captionLineHeight, maxLines = 2)
        val tags = buildList {
            if (stat.rootExecve > 0) add("${stringResource(R.string.sulog_filter_root_execve)} ${stat.rootExecve}" to CouiTone.Info)
            if (stat.sucompat > 0) add("${stringResource(R.string.sulog_filter_sucompat)} ${stat.sucompat}" to CouiTone.Warning)
            if (stat.ioctlGrantRoot > 0) add("${stringResource(R.string.sulog_filter_ioctl_grant_root)} ${stat.ioctlGrantRoot}" to CouiTone.Danger)
        }
        if (tags.isNotEmpty()) {
            Spacer(Modifier.height(CouiSpace.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
                tags.forEach { (label, tone) -> CouiTag(text = label, tone = tone) }
            }
        }
    }
}
