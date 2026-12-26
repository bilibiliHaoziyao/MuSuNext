package org.musu.next.ui.screen.safety

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import org.musu.next.R
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.component.RootRequiredHint
import org.musu.next.ui.component.dialog.rememberConfirmDialog
import org.musu.next.ui.component.isKernelSuAvailable
import org.musu.next.ui.navigation3.LocalNavigator
import org.musu.next.ui.navigation3.Route
import org.musu.next.ui.screen.envcheck.EnvCheckUiState
import org.musu.next.ui.screen.settings.SettingsUiState
import org.musu.next.ui.util.SulogEntry
import org.musu.next.ui.util.SulogEventType
import org.musu.next.ui.viewmodel.EnvCheckViewModel
import org.musu.next.ui.viewmodel.SafetyOverviewState
import org.musu.next.ui.viewmodel.SafetyOverviewViewModel
import org.musu.next.ui.viewmodel.SelinuxMode
import org.musu.next.ui.viewmodel.SettingsViewModel
import org.musu.next.ui.viewmodel.SulogUiState
import org.musu.next.ui.viewmodel.SulogViewModel

/** Aggregated audit statistics for one app (identified by comm / exe name). */
data class AuditAppStat(
    val name: String,
    val total: Int,
    val rootExecve: Int,
    val sucompat: Int,
    val ioctlGrantRoot: Int,
    val lastTimestampText: String?,
)

data class SafetyActions(
    val onBack: () -> Unit,
    val onEnableSulog: () -> Unit,
    val onRefresh: () -> Unit,
    val onOpenFullLog: () -> Unit,
)

@Immutable
data class SafetyEntryOverviewData(
    val settings: SettingsUiState,
    val overview: SafetyOverviewState,
    val isSulogEnabled: Boolean,
    val droppedCount: Long,
    val envState: EnvCheckUiState,
)

data class SafetyEntryActions(
    val onOpenAudit: () -> Unit,
    val onOpenEnvCheck: () -> Unit,
    val onSetKernelUmountEnabled: (Boolean) -> Unit = {},
    val onSetSelinuxHideEnabled: (Boolean) -> Unit = {},
    val onSetDefaultUmountModules: (Boolean) -> Unit = {},
    val onSetAdbRootEnabled: (Boolean) -> Unit = {},
    val onSetShellSuAdbOnlyEnabled: (Boolean) -> Unit = {},
    val onSetAutoJailbreak: (Boolean) -> Unit = {},
    val onRefreshOverview: () -> Unit = {},
)

/** Sum lost sulog records from kernel `dropped` events; a missing count still means at least one. */
fun computeSulogDroppedCount(entries: List<SulogEntry>): Long =
    entries.asSequence()
        .filter { it.eventType == SulogEventType.Dropped }
        .sumOf { entry ->
            (entry.fields["dropped"]?.toLongOrNull() ?: 1L).coerceAtLeast(0L)
        }

fun isSafetyOverviewWarning(overviewData: SafetyEntryOverviewData): Boolean {
    val selinuxWarn = overviewData.overview.selinuxMode == SelinuxMode.PERMISSIVE ||
        overviewData.overview.selinuxMode == SelinuxMode.DISABLED
    val autoJailbreakWarn = overviewData.settings.autoJailbreak
    val exposureWarn = overviewData.envState.result?.let { it.ok && it.effectiveExposedCount > 0 } == true
    return selinuxWarn || autoJailbreakWarn || exposureWarn
}

/**
 * Aggregate sulog entries into per-app audit stats.
 * Daemon events / dropped counters are global entries without an app identity, skip them.
 */
fun aggregateAuditStats(entries: List<SulogEntry>): List<AuditAppStat> {
    val grouped = LinkedHashMap<String, MutableList<SulogEntry>>()
    for (entry in entries) {
        when (entry.eventType) {
            SulogEventType.RootExecve,
            SulogEventType.SuCompat,
            SulogEventType.IoctlGrantRoot -> Unit

            else -> continue
        }
        val name = entry.fields["comm"]
            ?: entry.fields["exe"]?.substringAfterLast('/')
            ?: continue
        grouped.getOrPut(name) { mutableListOf() }.add(entry)
    }
    return grouped.map { (name, list) ->
        AuditAppStat(
            name = name,
            total = list.size,
            rootExecve = list.count { it.eventType == SulogEventType.RootExecve },
            sucompat = list.count { it.eventType == SulogEventType.SuCompat },
            ioctlGrantRoot = list.count { it.eventType == SulogEventType.IoctlGrantRoot },
            lastTimestampText = list.lastOrNull()?.timestampText,
        )
    }.sortedByDescending { it.total }
}

/** Security tab: an entry page with two destinations, not the audit list itself. */
@Composable
fun SafetyPager(
    bottomInnerPadding: Dp,
    isCurrentPage: Boolean = true,
) {
    val navigator = LocalNavigator.current
    // 未安装态：审计与 EnvCheck 都需要内核，整页只给「为什么空」+ 安装入口。
    // 不跑 sulog/env 读取 —— 否则会渲染出「审计未开启」「暂无审计记录」，暗示审计真的跑过。
    if (!isKernelSuAvailable()) {
        RootRequiredHint(
            title = stringResource(R.string.safety),
            onInstallClick = { navigator.push(Route.Install) },
        )
        return
    }

    val sulogViewModel = viewModel<SulogViewModel>()
    val sulogState by sulogViewModel.uiState.collectAsStateWithLifecycle()
    val envViewModel = viewModel<EnvCheckViewModel>()
    val envState by envViewModel.uiState.collectAsStateWithLifecycle()
    val settingsViewModel = viewModel<SettingsViewModel>()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val overviewViewModel = viewModel<SafetyOverviewViewModel>()
    val overviewState by overviewViewModel.uiState.collectAsStateWithLifecycle()
    val uiMode = LocalUiMode.current
    val latestIsCurrentPage by rememberUpdatedState(isCurrentPage)

    LaunchedEffect(isCurrentPage) {
        if (latestIsCurrentPage) {
            sulogViewModel.refreshLatest()
            envViewModel.requestPreview()
            settingsViewModel.refresh()
            overviewViewModel.refresh()
        }
    }

    val droppedCount = remember(sulogState.entries) { computeSulogDroppedCount(sulogState.entries) }
    val overviewData = remember(settingsState, overviewState, sulogState.isSulogEnabled, droppedCount, envState) {
        SafetyEntryOverviewData(
            settings = settingsState,
            overview = overviewState,
            isSulogEnabled = sulogState.isSulogEnabled,
            droppedCount = droppedCount,
            envState = envState,
        )
    }

    val confirmAutoJailbreak = rememberConfirmDialog(
        onConfirm = { settingsViewModel.setAutoJailbreak(true) },
    )
    val autoJailbreakTitle = stringResource(R.string.safety_auto_jailbreak_confirm_title)
    val autoJailbreakContent = stringResource(R.string.safety_auto_jailbreak_confirm_content)
    val confirmText = stringResource(R.string.confirm)
    val cancelText = stringResource(android.R.string.cancel)

    val auditCalls = remember(sulogState.entries) {
        aggregateAuditStats(sulogState.entries).sumOf { it.total }
    }
    val auditStatus = safetyAuditStatusText(sulogState.isSulogEnabled, auditCalls)
    val envStatus = safetyEnvStatusText(envState)

    val actions = SafetyEntryActions(
        onOpenAudit = { navigator.push(Route.SafetyAudit) },
        onOpenEnvCheck = { navigator.push(Route.EnvCheck) },
        onSetKernelUmountEnabled = settingsViewModel::setKernelUmountEnabled,
        onSetSelinuxHideEnabled = settingsViewModel::setSelinuxHideEnabled,
        onSetDefaultUmountModules = settingsViewModel::setDefaultUmountModules,
        onSetAdbRootEnabled = settingsViewModel::setAdbRootEnabled,
        onSetShellSuAdbOnlyEnabled = settingsViewModel::setShellSuAdbOnlyEnabled,
        onSetAutoJailbreak = { enabled ->
            if (!enabled) {
                settingsViewModel.setAutoJailbreak(false)
            } else {
                confirmAutoJailbreak.showConfirm(
                    title = autoJailbreakTitle,
                    content = autoJailbreakContent,
                    confirm = confirmText,
                    dismiss = cancelText,
                )
            }
        },
        onRefreshOverview = {
            overviewViewModel.refresh()
            settingsViewModel.refresh()
            envViewModel.check()
        },
    )

    when (uiMode) {
        UiMode.Material -> SafetyEntryMaterial(
            auditStatus = auditStatus,
            envStatus = envStatus,
            overviewData = overviewData,
            actions = actions,
            bottomInnerPadding = bottomInnerPadding,
        )

        UiMode.Coui -> SafetyEntryCoui(
            auditStatus = auditStatus,
            envStatus = envStatus,
            overviewData = overviewData,
            actions = actions,
            bottomInnerPadding = bottomInnerPadding,
        )
    }
}

/** Audit sub-page, reached through [Route.SafetyAudit]. */
@Composable
fun SafetyAuditScreen() {
    val viewModel = viewModel<SulogViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navigator = LocalNavigator.current

    LaunchedEffect(Unit) {
        viewModel.refreshLatest()
    }

    val actions = SafetyActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onEnableSulog = viewModel::enableSulog,
        onRefresh = viewModel::refreshLatest,
        onOpenFullLog = { navigator.push(Route.Sulog) },
    )

    when (LocalUiMode.current) {
        UiMode.Material -> SafetyAuditMaterial(uiState, actions)
        UiMode.Coui -> SafetyAuditCoui(uiState, actions)
    }
}

@Composable
fun safetyAuditStatusText(isSulogEnabled: Boolean, calls: Int): String {
    return when {
        !isSulogEnabled -> stringResource(R.string.safety_audit_disabled)
        calls > 0 -> stringResource(R.string.safety_entry_audit_status, calls)
        else -> stringResource(R.string.safety_entry_audit_status_empty)
    }
}

@Composable
fun safetyEnvStatusText(state: EnvCheckUiState): String {
    val result = state.result
    return when {
        state.isChecking -> stringResource(R.string.envcheck_checking)
        result?.ok == true -> {
            val count = result.effectiveExposedCount
            if (count > 0) {
                stringResource(R.string.safety_entry_env_status_exposed, count)
            } else {
                stringResource(R.string.safety_entry_env_status_safe)
            }
        }

        result != null && !result.ok -> {
            stringResource(
                R.string.safety_entry_env_status_error,
                result.error ?: stringResource(R.string.envcheck_error_unknown),
            )
        }

        state.errorMessage != null -> {
            stringResource(R.string.safety_entry_env_status_error, state.errorMessage.orEmpty())
        }

        else -> stringResource(R.string.safety_entry_env_status_pending)
    }
}

@Composable
fun auditTypeSummary(stat: AuditAppStat): String {
    return stringResource(
        if (stat.lastTimestampText != null) {
            R.string.safety_audit_app_calls
        } else {
            R.string.safety_audit_no_time
        },
        stat.total,
        stat.lastTimestampText ?: "",
    )
}
