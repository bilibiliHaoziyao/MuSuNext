package org.musu.next.ui.screen.safety

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Rule
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.rounded.Adb
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.musu.next.R
import org.musu.next.ui.component.WarningLevel
import org.musu.next.ui.component.coui.WarningCard
import org.musu.next.ui.component.statustag.StatusTag
import org.musu.next.ui.theme.LocalEnableBlur
import org.musu.next.ui.util.BlurredBar
import org.musu.next.ui.util.rememberBlurBackdrop
import org.musu.next.ui.viewmodel.SafetyOverviewState
import org.musu.next.ui.viewmodel.SelinuxMode
import org.musu.next.ui.viewmodel.SulogUiState
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme

@Composable
fun SafetyEntryCoui(
    auditStatus: String,
    envStatus: String,
    overviewData: SafetyEntryOverviewData,
    actions: SafetyEntryActions,
    bottomInnerPadding: Dp,
) {
    val enableBlur = LocalEnableBlur.current
    val scrollBehavior = COUIScrollBehavior()
    val dynamicTopPadding by remember {
        derivedStateOf { 12.dp * (1f - scrollBehavior.state.collapsedFraction) }
    }
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else colorScheme.backgroundWithCard
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        topBar = {
            BlurredBar(backdrop) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.safety),
                    scrollBehavior = scrollBehavior,
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = padding.calculateStartPadding(layoutDirection) + 12.dp,
                end = padding.calculateEndPadding(layoutDirection) + 12.dp,
                top = padding.calculateTopPadding() + dynamicTopPadding + 8.dp,
                bottom = padding.calculateBottomPadding() + bottomInnerPadding + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "intro") {
                Text(
                    text = stringResource(R.string.safety_entry_desc),
                    color = colorScheme.labelSecondaryVariant,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }

            item(key = "overview_summary") {
                SafetyOverviewSummaryCardCoui(
                    overviewData = overviewData,
                    actions = actions,
                )
            }

            item(key = "quick_switches") {
                Column {
                    SmallTitle(
                        text = stringResource(R.string.safety_quick_switches_title),
                        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
                    )
                    SafetyOverviewSwitchesCardCoui(
                        overviewData = overviewData,
                        actions = actions,
                    )
                    if (overviewData.settings.autoJailbreak) {
                        WarningCard(
                            message = stringResource(R.string.safety_auto_jailbreak_active_warning),
                            level = WarningLevel.Notice,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }

            item(key = "audit") {
                Card(onClick = actions.onOpenAudit) {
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
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.labelPrimary,
                            )
                            Text(
                                text = stringResource(R.string.safety_entry_audit_summary),
                                fontSize = 13.sp,
                                color = colorScheme.labelSecondaryVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = auditStatus,
                                fontSize = 13.sp,
                                color = colorScheme.primary,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = colorScheme.labelSecondaryVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            item(key = "envcheck") {
                Card(onClick = actions.onOpenEnvCheck) {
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
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.labelPrimary,
                            )
                            Text(
                                text = stringResource(R.string.safety_entry_env_summary),
                                fontSize = 13.sp,
                                color = colorScheme.labelSecondaryVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = envStatus,
                                fontSize = 13.sp,
                                color = colorScheme.primary,
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = colorScheme.labelSecondaryVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyOverviewSummaryCardCoui(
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

    Card {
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
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = colorScheme.labelPrimary,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colorScheme.secondaryButton)
                        .clickable(onClick = actions.onRefreshOverview),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.safety_overview_refresh),
                        tint = colorScheme.labelPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (hasWarning) colorScheme.containerOrange else colorScheme.containerGreen)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = stringResource(
                        if (hasWarning) R.string.safety_overview_risk_warning else R.string.safety_overview_risk_safe,
                    ),
                    color = colorScheme.labelPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Column(
                modifier = Modifier.padding(top = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverviewMetricTileCoui(
                        label = stringResource(R.string.home_selinux_status),
                        value = selinuxValue,
                        caption = selinuxCaption,
                        backgroundColor = if (selinuxWarn) colorScheme.containerOrange else colorScheme.secondaryButton,
                        modifier = Modifier.weight(1f),
                    )
                    OverviewMetricTileCoui(
                        label = stringResource(R.string.safety_authorized_apps_title),
                        value = overviewData.overview.superuserCount?.toString() ?: "—",
                        caption = stringResource(R.string.safety_authorized_apps_caption),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OverviewMetricTileCoui(
                        label = stringResource(R.string.safety_audit_title_label),
                        value = stringResource(
                            if (overviewData.isSulogEnabled) R.string.safety_audit_enabled else R.string.safety_audit_disabled,
                        ),
                        caption = stringResource(R.string.safety_audit_dropped_caption, overviewData.droppedCount),
                        backgroundColor = if (overviewData.droppedCount > 0L) colorScheme.containerOrange else colorScheme.secondaryButton,
                        modifier = Modifier.weight(1f),
                    )
                    OverviewMetricTileCoui(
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
private fun OverviewMetricTileCoui(
    label: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = colorScheme.secondaryButton,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(backgroundColor)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(12.dp),
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = colorScheme.labelSecondaryVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.labelPrimary,
            modifier = Modifier.padding(top = 4.dp),
        )
        if (caption.isNotEmpty()) {
            Text(
                text = caption,
                fontSize = 11.sp,
                color = colorScheme.labelSecondaryVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
    }
}

@Composable
private fun SafetyOverviewSwitchesCardCoui(
    overviewData: SafetyEntryOverviewData,
    actions: SafetyEntryActions,
) {
    val s = overviewData.settings
    Card {
        SwitchPreference(
            title = stringResource(R.string.settings_kernel_umount),
            summary = couiFeatureStatusSummary(s.kernelUmountStatus, stringResource(R.string.settings_kernel_umount_summary)),
            startAction = { CouiSafetySwitchIcon(Icons.Rounded.LayersClear, s.kernelUmountStatus == "supported", stringResource(R.string.settings_kernel_umount)) },
            enabled = s.kernelUmountStatus == "supported",
            checked = s.isKernelUmountEnabled,
            onCheckedChange = actions.onSetKernelUmountEnabled,
        )
        SwitchPreference(
            title = stringResource(R.string.settings_selinux_hide),
            summary = couiFeatureStatusSummary(s.selinuxHideStatus, stringResource(R.string.settings_selinux_hide_summary)),
            startAction = { CouiSafetySwitchIcon(Icons.Rounded.Security, s.selinuxHideStatus == "supported", stringResource(R.string.settings_selinux_hide)) },
            enabled = s.selinuxHideStatus == "supported",
            checked = s.isSelinuxHideEnabled,
            onCheckedChange = actions.onSetSelinuxHideEnabled,
        )
        SwitchPreference(
            title = stringResource(R.string.settings_umount_modules_default),
            summary = stringResource(R.string.settings_umount_modules_default_summary),
            startAction = { CouiSafetySwitchIcon(Icons.AutoMirrored.Rounded.Rule, true, stringResource(R.string.settings_umount_modules_default)) },
            enabled = true,
            checked = s.isDefaultUmountModules,
            onCheckedChange = actions.onSetDefaultUmountModules,
        )
        SwitchPreference(
            title = stringResource(R.string.settings_adb_root),
            summary = couiFeatureStatusSummary(s.adbRootStatus, stringResource(R.string.settings_adb_root_summary)),
            startAction = { CouiSafetySwitchIcon(Icons.Rounded.Adb, s.adbRootStatus == "supported", stringResource(R.string.settings_adb_root)) },
            enabled = s.adbRootStatus == "supported",
            checked = s.isAdbRootEnabled,
            onCheckedChange = actions.onSetAdbRootEnabled,
        )
        SwitchPreference(
            title = stringResource(R.string.settings_shell_su_adb_only),
            summary = couiFeatureStatusSummary(s.shellSuAdbOnlyStatus, stringResource(R.string.settings_shell_su_adb_only_summary)),
            startAction = { CouiSafetySwitchIcon(Icons.Rounded.VerifiedUser, s.shellSuAdbOnlyStatus == "supported", stringResource(R.string.settings_shell_su_adb_only)) },
            enabled = s.shellSuAdbOnlyStatus == "supported",
            checked = s.isShellSuAdbOnlyEnabled,
            onCheckedChange = actions.onSetShellSuAdbOnlyEnabled,
        )
        SwitchPreference(
            title = stringResource(R.string.settings_auto_jailbreak),
            summary = if (s.isLateLoadMode) {
                stringResource(R.string.settings_auto_jailbreak_summary)
            } else {
                stringResource(R.string.safety_auto_jailbreak_late_load_only)
            },
            startAction = { CouiSafetySwitchIcon(Icons.Rounded.FlashOn, s.isLateLoadMode, stringResource(R.string.settings_auto_jailbreak)) },
            enabled = s.isLateLoadMode,
            checked = s.autoJailbreak,
            onCheckedChange = actions.onSetAutoJailbreak,
        )
    }
}

@Composable
private fun CouiSafetySwitchIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, enabled: Boolean, label: String) {
    Icon(
        imageVector = icon,
        modifier = Modifier.padding(end = 6.dp),
        contentDescription = label,
        tint = if (enabled) colorScheme.labelPrimary else colorScheme.disabledNeutral,
    )
}

@Composable
private fun couiFeatureStatusSummary(status: String, normalSummary: String): String = when (status) {
    "unsupported" -> stringResource(R.string.feature_status_unsupported_summary)
    "managed" -> stringResource(R.string.feature_status_managed_summary)
    "forced" -> stringResource(R.string.feature_status_forced_summary)
    else -> normalSummary
}

@Composable
fun SafetyAuditCoui(
    uiState: SulogUiState,
    actions: SafetyActions,
) {
    val enableBlur = LocalEnableBlur.current
    val scrollBehavior = COUIScrollBehavior()
    val dynamicTopPadding by remember {
        derivedStateOf { 12.dp * (1f - scrollBehavior.state.collapsedFraction) }
    }
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive) Color.Transparent else colorScheme.backgroundWithCard
    val stats = remember(uiState.entries) { aggregateAuditStats(uiState.entries) }
    val layoutDirection = LocalLayoutDirection.current

    Scaffold(
        topBar = {
            BlurredBar(backdrop) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.safety_audit_title),
                    navigationIcon = {
                        IconButton(onClick = actions.onBack) {
                            val direction = LocalLayoutDirection.current
                            Icon(
                                modifier = Modifier.graphicsLayer {
                                    if (direction == LayoutDirection.Rtl) scaleX = -1f
                                },
                                imageVector = COUIIcons.Back,
                                contentDescription = null,
                                tint = colorScheme.labelPrimary,
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = padding.calculateStartPadding(layoutDirection) + 12.dp,
                end = padding.calculateEndPadding(layoutDirection) + 12.dp,
                top = padding.calculateTopPadding() + dynamicTopPadding + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "audit_state") {
                AuditStateCardCoui(uiState, actions)
            }

            if (stats.isEmpty()) {
                if (!uiState.isLoading) {
                    item(key = "empty") {
                        Card {
                            Text(
                                text = stringResource(R.string.safety_empty),
                                color = colorScheme.labelSecondaryVariant,
                                modifier = Modifier.padding(24.dp),
                            )
                        }
                    }
                }
            } else {
                item(key = "by_app_title") {
                    Text(
                        text = stringResource(R.string.safety_by_app),
                        color = colorScheme.primary,
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
                items(stats, key = { it.name }) { stat ->
                    AuditAppCardCoui(stat)
                }
            }

            item(key = "full_log") {
                Card(onClick = actions.onOpenFullLog) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.size(12.dp))
                        Text(
                            text = stringResource(R.string.safety_view_full_log),
                            color = colorScheme.labelPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuditStateCardCoui(
    uiState: SulogUiState,
    actions: SafetyActions,
) {
    Card {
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
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colorScheme.labelPrimary,
                    )
                    Text(
                        text = stringResource(R.string.safety_audit_title),
                        style = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                        color = colorScheme.labelSecondaryVariant,
                    )
                }
                StatusTag(
                    label = stringResource(
                        if (uiState.isSulogEnabled) R.string.safety_audit_enabled
                        else R.string.safety_audit_disabled
                    ),
                    backgroundColor = if (uiState.isSulogEnabled) colorScheme.containerTheme
                    else colorScheme.containerTheme,
                    contentColor = if (uiState.isSulogEnabled) colorScheme.labelOnColor
                    else colorScheme.labelOnColor,
                )
            }
            Text(
                text = stringResource(R.string.safety_audit_summary),
                style = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                color = colorScheme.labelSecondaryVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
            if (!uiState.isSulogEnabled) {
                Spacer(Modifier.height(12.dp))
                TextButton(
                    text = stringResource(R.string.safety_audit_enable),
                    onClick = actions.onEnableSulog,
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        }
    }
}

@Composable
private fun AuditAppCardCoui(stat: AuditAppStat) {
    Card {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stat.name,
                        style = androidx.compose.ui.text.TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = colorScheme.labelPrimary,
                    )
                    Text(
                        text = auditTypeSummary(stat),
                        style = androidx.compose.ui.text.TextStyle(fontSize = 13.sp),
                        color = colorScheme.labelSecondaryVariant,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (stat.rootExecve > 0) {
                    StatusTag(
                        label = "${stringResource(R.string.sulog_filter_root_execve)} ${stat.rootExecve}",
                        backgroundColor = colorScheme.containerTheme,
                        contentColor = colorScheme.labelOnColor,
                    )
                }
                if (stat.sucompat > 0) {
                    StatusTag(
                        label = "${stringResource(R.string.sulog_filter_sucompat)} ${stat.sucompat}",
                        backgroundColor = colorScheme.secondaryButton,
                        contentColor = colorScheme.labelSecondary,
                    )
                }
                if (stat.ioctlGrantRoot > 0) {
                    StatusTag(
                        label = "${stringResource(R.string.sulog_filter_ioctl_grant_root)} ${stat.ioctlGrantRoot}",
                        backgroundColor = colorScheme.secondary,
                        contentColor = colorScheme.primaryText,
                    )
                }
            }
        }
    }
}
