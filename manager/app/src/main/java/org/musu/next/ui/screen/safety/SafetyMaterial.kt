package org.musu.next.ui.screen.safety

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Rule
import androidx.compose.material.icons.filled.Adb
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LayersClear
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.material.ExpressiveScaffold
import org.musu.next.ui.component.material.SegmentedColumn
import org.musu.next.ui.component.material.SegmentedListItem
import org.musu.next.ui.component.material.SegmentedSwitchItem
import org.musu.next.ui.component.material.TonalCard
import org.musu.next.ui.component.material.TopBarBackButton
import org.musu.next.ui.component.material.expressiveTopAppBarColors
import org.musu.next.ui.component.statustag.StatusTag
import org.musu.next.ui.viewmodel.SelinuxMode
import org.musu.next.ui.viewmodel.SulogUiState

@Composable
fun SafetyEntryMaterial(
    auditStatus: String,
    envStatus: String,
    overviewData: SafetyEntryOverviewData,
    actions: SafetyEntryActions,
    bottomInnerPadding: Dp,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.safety)) },
                colors = expressiveTopAppBarColors(),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + bottomInnerPadding + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "intro") {
                Text(
                    text = stringResource(R.string.safety_entry_desc),
                    style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }

            item(key = "overview_summary") {
                SafetyOverviewSummaryCardMaterial(
                    overviewData = overviewData,
                    actions = actions,
                )
            }

            item(key = "quick_switches") {
                Column {
                    SegmentedColumn(
                        title = stringResource(R.string.safety_quick_switches_title),
                        modifier = Modifier.fillMaxWidth(),
                        content = safetySwitchItems(overviewData, actions),
                    )
                    if (overviewData.settings.autoJailbreak) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = colorScheme.errorContainer,
                            contentColor = colorScheme.onErrorContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.safety_auto_jailbreak_active_warning),
                                style = typography.bodySmall,
                                modifier = Modifier.padding(14.dp),
                            )
                        }
                    }
                }
            }

            item(key = "audit") {
                TonalCard(onClick = actions.onOpenAudit) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.History,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.size(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.safety_entry_audit_title),
                                style = typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = stringResource(R.string.safety_entry_audit_summary),
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = auditStatus,
                                style = typography.labelMedium,
                                color = colorScheme.primary,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "envcheck") {
                TonalCard(onClick = actions.onOpenEnvCheck) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VisibilityOff,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.size(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.safety_entry_env_title),
                                style = typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = stringResource(R.string.safety_entry_env_summary),
                                style = typography.bodySmall,
                                color = colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = envStatus,
                                style = typography.labelMedium,
                                color = colorScheme.primary,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyOverviewSummaryCardMaterial(
    overviewData: SafetyEntryOverviewData,
    actions: SafetyEntryActions,
) {
    val hasWarning = isSafetyOverviewWarning(overviewData)
    val selinuxMode = overviewData.overview.selinuxMode
    val selinuxWarn = selinuxMode == SelinuxMode.PERMISSIVE || selinuxMode == SelinuxMode.DISABLED
    val selinuxValue = when (selinuxMode) {
        SelinuxMode.ENFORCING -> stringResource(R.string.selinux_status_enforcing)
        SelinuxMode.PERMISSIVE -> stringResource(R.string.selinux_status_permissive)
        SelinuxMode.DISABLED -> stringResource(R.string.selinux_status_disabled)
        SelinuxMode.UNKNOWN -> stringResource(R.string.selinux_status_unknown)
    }
    val selinuxCaption = when (selinuxMode) {
        SelinuxMode.ENFORCING -> stringResource(R.string.safety_selinux_enforcing_caption)
        SelinuxMode.PERMISSIVE, SelinuxMode.DISABLED -> stringResource(R.string.safety_selinux_permissive_caption)
        SelinuxMode.UNKNOWN -> ""
    }

    TonalCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.HealthAndSafety,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.size(10.dp))
                Text(
                    text = stringResource(R.string.safety_overview_title),
                    style = typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = actions.onRefreshOverview) {
                    Text(text = stringResource(R.string.safety_overview_refresh))
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (hasWarning) colorScheme.errorContainer else colorScheme.secondaryContainer,
                contentColor = if (hasWarning) colorScheme.onErrorContainer else colorScheme.onSecondaryContainer,
            ) {
                Text(
                    text = stringResource(
                        if (hasWarning) R.string.safety_overview_risk_warning else R.string.safety_overview_risk_safe,
                    ),
                    style = typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                )
            }

            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverviewMetricTileMaterial(
                        label = stringResource(R.string.home_selinux_status),
                        value = selinuxValue,
                        caption = selinuxCaption,
                        backgroundColor = if (selinuxWarn) colorScheme.errorContainer else colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    OverviewMetricTileMaterial(
                        label = stringResource(R.string.safety_authorized_apps_title),
                        value = overviewData.overview.superuserCount?.toString() ?: "—",
                        caption = stringResource(R.string.safety_authorized_apps_caption),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverviewMetricTileMaterial(
                        label = stringResource(R.string.safety_audit_title_label),
                        value = stringResource(
                            if (overviewData.isSulogEnabled) R.string.safety_audit_enabled else R.string.safety_audit_disabled,
                        ),
                        caption = stringResource(R.string.safety_audit_dropped_caption, overviewData.droppedCount),
                        backgroundColor = if (overviewData.droppedCount > 0L) colorScheme.errorContainer else colorScheme.surfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    OverviewMetricTileMaterial(
                        label = stringResource(R.string.safety_exposure_tile_title),
                        value = safetyEnvStatusText(overviewData.envState),
                        caption = stringResource(R.string.safety_exposure_tile_caption),
                        modifier = Modifier.weight(1f),
                        onClick = actions.onOpenEnvCheck,
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewMetricTileMaterial(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = colorScheme.surfaceVariant,
    onClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp),
            )
            if (caption.isNotEmpty()) {
                Text(
                    text = caption,
                    style = typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

private fun materialFeatureStatusSummary(status: String, normalSummary: String, unsupported: String, managed: String, forced: String): String = when (status) {
    "unsupported" -> unsupported
    "managed" -> managed
    "forced" -> forced
    else -> normalSummary
}

@Composable
private fun safetySwitchItems(
    overviewData: SafetyEntryOverviewData,
    actions: SafetyEntryActions,
): List<@Composable () -> Unit> {
    val s = overviewData.settings
    val unsupported = stringResource(R.string.feature_status_unsupported_summary)
    val managed = stringResource(R.string.feature_status_managed_summary)
    val forced = stringResource(R.string.feature_status_forced_summary)
    return listOf(
        {
            SegmentedSwitchItem(
                icon = Icons.Filled.LayersClear,
                title = stringResource(R.string.settings_kernel_umount),
                summary = materialFeatureStatusSummary(s.kernelUmountStatus, stringResource(R.string.settings_kernel_umount_summary), unsupported, managed, forced),
                enabled = s.kernelUmountStatus == "supported",
                checked = s.isKernelUmountEnabled,
                onCheckedChange = actions.onSetKernelUmountEnabled,
            )
        },
        {
            SegmentedSwitchItem(
                icon = Icons.Filled.Security,
                title = stringResource(R.string.settings_selinux_hide),
                summary = materialFeatureStatusSummary(s.selinuxHideStatus, stringResource(R.string.settings_selinux_hide_summary), unsupported, managed, forced),
                enabled = s.selinuxHideStatus == "supported",
                checked = s.isSelinuxHideEnabled,
                onCheckedChange = actions.onSetSelinuxHideEnabled,
            )
        },
        {
            SegmentedSwitchItem(
                icon = Icons.AutoMirrored.Filled.Rule,
                title = stringResource(R.string.settings_umount_modules_default),
                summary = stringResource(R.string.settings_umount_modules_default_summary),
                enabled = true,
                checked = s.isDefaultUmountModules,
                onCheckedChange = actions.onSetDefaultUmountModules,
            )
        },
        {
            SegmentedSwitchItem(
                icon = Icons.Filled.Adb,
                title = stringResource(R.string.settings_adb_root),
                summary = materialFeatureStatusSummary(s.adbRootStatus, stringResource(R.string.settings_adb_root_summary), unsupported, managed, forced),
                enabled = s.adbRootStatus == "supported",
                checked = s.isAdbRootEnabled,
                onCheckedChange = actions.onSetAdbRootEnabled,
            )
        },
        {
            SegmentedSwitchItem(
                icon = Icons.Filled.VerifiedUser,
                title = stringResource(R.string.settings_shell_su_adb_only),
                summary = materialFeatureStatusSummary(s.shellSuAdbOnlyStatus, stringResource(R.string.settings_shell_su_adb_only_summary), unsupported, managed, forced),
                enabled = s.shellSuAdbOnlyStatus == "supported",
                checked = s.isShellSuAdbOnlyEnabled,
                onCheckedChange = actions.onSetShellSuAdbOnlyEnabled,
            )
        },
        {
            SegmentedSwitchItem(
                icon = Icons.Filled.FlashOn,
                title = stringResource(R.string.settings_auto_jailbreak),
                summary = if (s.isLateLoadMode) {
                    stringResource(R.string.settings_auto_jailbreak_summary)
                } else {
                    stringResource(R.string.safety_auto_jailbreak_late_load_only)
                },
                enabled = s.isLateLoadMode,
                checked = s.autoJailbreak,
                onCheckedChange = actions.onSetAutoJailbreak,
            )
        },
    )
}

@Composable
fun SafetyAuditMaterial(
    uiState: SulogUiState,
    actions: SafetyActions,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val listState = rememberLazyListState()
    val stats = remember(uiState.entries) { aggregateAuditStats(uiState.entries) }

    ExpressiveScaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.safety_audit_title)) },
                navigationIcon = { TopBarBackButton(onClick = actions.onBack) },
                colors = expressiveTopAppBarColors(),
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = actions.onRefresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    bottom = padding.calculateBottomPadding() + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "audit_state") {
                    AuditStateCardMaterial(uiState, actions)
                }

                if (stats.isEmpty()) {
                    if (!uiState.isLoading) {
                        item(key = "empty") {
                            TonalCard {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = stringResource(R.string.safety_empty),
                                        style = typography.bodyMedium,
                                        color = colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item(key = "by_app_title") {
                        Text(
                            text = stringResource(R.string.safety_by_app),
                            style = typography.titleSmallEmphasized,
                            color = colorScheme.primary,
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                    items(stats, key = { it.name }) { stat ->
                        TonalCard {
                            SegmentedColumn(
                                content = listOf {
                                    SegmentedListItem(
                                        headlineContent = {
                                            Text(
                                                text = stat.name,
                                                style = typography.titleMedium,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        },
                                        supportingContent = {
                                            Column {
                                                Text(
                                                    text = auditTypeSummary(stat),
                                                    style = typography.bodySmall,
                                                    color = colorScheme.onSurfaceVariant,
                                                )
                                                Spacer(Modifier.height(6.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    if (stat.rootExecve > 0) {
                                                        StatusTag(
                                                            label = "${stringResource(R.string.sulog_filter_root_execve)} ${stat.rootExecve}",
                                                            backgroundColor = colorScheme.primaryContainer,
                                                            contentColor = colorScheme.onPrimaryContainer,
                                                        )
                                                    }
                                                    if (stat.sucompat > 0) {
                                                        StatusTag(
                                                            label = "${stringResource(R.string.sulog_filter_sucompat)} ${stat.sucompat}",
                                                            backgroundColor = colorScheme.secondaryContainer,
                                                            contentColor = colorScheme.onSecondaryContainer,
                                                        )
                                                    }
                                                    if (stat.ioctlGrantRoot > 0) {
                                                        StatusTag(
                                                            label = "${stringResource(R.string.sulog_filter_ioctl_grant_root)} ${stat.ioctlGrantRoot}",
                                                            backgroundColor = colorScheme.tertiaryContainer,
                                                            contentColor = colorScheme.onTertiaryContainer,
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        leadingContent = {
                                            Icon(
                                                imageVector = Icons.Filled.History,
                                                contentDescription = null,
                                                tint = colorScheme.primary,
                                            )
                                        },
                                    )
                                }
                            )
                        }
                    }
                }

                item(key = "full_log") {
                    TonalCard(onClick = actions.onOpenFullLog) {
                        SegmentedColumn(
                            content = listOf {
                                SegmentedListItem(
                                    headlineContent = {
                                        Text(stringResource(R.string.safety_view_full_log))
                                    },
                                    leadingContent = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                        )
                                    },
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditStateCardMaterial(
    uiState: SulogUiState,
    actions: SafetyActions,
) {
    TonalCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.HealthAndSafety,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (uiState.isSulogEnabled) R.string.safety_audit_enabled
                            else R.string.safety_audit_disabled
                        ),
                        style = typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(R.string.safety_audit_title),
                        style = typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
                StatusTag(
                    label = stringResource(
                        if (uiState.isSulogEnabled) R.string.safety_audit_enabled
                        else R.string.safety_audit_disabled
                    ),
                    backgroundColor = if (uiState.isSulogEnabled) colorScheme.primaryContainer
                    else colorScheme.errorContainer,
                    contentColor = if (uiState.isSulogEnabled) colorScheme.onPrimaryContainer
                    else colorScheme.onErrorContainer,
                )
            }
            Text(
                text = stringResource(R.string.safety_audit_summary),
                style = typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
            if (!uiState.isSulogEnabled) {
                Spacer(Modifier.height(12.dp))
                Button(onClick = actions.onEnableSulog) {
                    Text(stringResource(R.string.safety_audit_enable))
                }
            }
        }
    }
}
