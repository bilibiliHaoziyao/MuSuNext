package org.musu.next.ui.screen.dynamicmanagers

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.musu.next.data.model.AppInfo
import org.musu.next.ksuApp
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.navigation3.LocalNavigator
import org.musu.next.ui.util.DynamicManagerEntry
import org.musu.next.ui.util.addDynamicManager
import org.musu.next.ui.util.getDynamicManagerSignature
import org.musu.next.ui.util.getDynamicManagers
import org.musu.next.ui.util.removeDynamicManager
import org.musu.next.ui.util.setDynamicManagersEnabled
import org.musu.next.ui.viewmodel.SettingsViewModel

/** Immutable snapshot handed to the per-style renderers. */
internal data class DynamicManagersUiState(
    val enabled: Boolean = false,
    val entries: List<DynamicManagerEntry> = emptyList(),
    val apps: List<AppInfo> = emptyList(),
    val picking: Boolean = false,
    val busy: Boolean = false,
    /** Only true while the enable switch itself is being written back. */
    val toggling: Boolean = false,
    val error: String? = null,
    val loaded: Boolean = false,
)

internal data class DynamicManagersActions(
    val onBack: () -> Unit,
    val onSetEnabled: (Boolean) -> Unit,
    val onStartPicking: () -> Unit,
    val onCancelPicking: () -> Unit,
    val onPick: (AppInfo) -> Unit,
    val onRemove: (String) -> Unit,
    val onRetry: () -> Unit,
)

@Composable
fun DynamicManagersScreen() {
    val navigator = LocalNavigator.current
    val scope = rememberCoroutineScope()
    val settingsViewModel = viewModel<SettingsViewModel>()

    var state by remember { mutableStateOf(DynamicManagersUiState()) }

    suspend fun refresh() {
        state = state.copy(busy = true, error = null)
        try {
            val managers = getDynamicManagers()
            state = state.copy(
                enabled = managers.enabled,
                entries = managers.entries,
                busy = false,
                loaded = true,
                error = null,
            )
        } catch (t: Throwable) {
            state = state.copy(busy = false, loaded = true, error = t.message ?: t.toString())
        }
    }

    /**
     * 应用列表直接用 PackageManager 枚举，不走 libsu 的 RootService。
     * RootService 在部分 ROM（Android 16/17 的后台限制）上会 bind 超时，
     * 而选一个包名本来就不需要 root 权限，没必要把这一步绑在 root 服务上。
     */
    suspend fun loadApps() {
        state = state.copy(busy = true, error = null)
        try {
            val apps = withContext(Dispatchers.IO) {
                val pm = ksuApp.packageManager
                val all = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0L))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getInstalledPackages(0)
                }
                all.asSequence()
                    .mapNotNull { info ->
                        val ai = info.applicationInfo ?: return@mapNotNull null
                        if (info.packageName == ksuApp.packageName) return@mapNotNull null
                        if ((ai.flags and ApplicationInfo.FLAG_SYSTEM) != 0) return@mapNotNull null
                        if ((ai.flags and ApplicationInfo.FLAG_HAS_CODE) == 0) return@mapNotNull null
                        AppInfo(
                            label = ai.loadLabel(pm).toString(),
                            packageInfo = info,
                            profile = null,
                        )
                    }
                    .distinctBy { it.packageName }
                    .sortedBy { it.label.lowercase() }
                    .toList()
            }
            state = state.copy(apps = apps, picking = true, busy = false)
        } catch (t: Throwable) {
            state = state.copy(busy = false, error = t.message ?: t.toString())
        }
    }

    LaunchedEffect(Unit) { refresh() }

    val actions = DynamicManagersActions(
        onBack = { navigator.pop() },
        onSetEnabled = { enabled ->
            scope.launch {
                state = state.copy(toggling = true, error = null, enabled = enabled)
                runCatching { setDynamicManagersEnabled(enabled) }
                    .onSuccess {
                        state = state.copy(toggling = false)
                        refresh()
                    }
                    .onFailure {
                        state = state.copy(
                            toggling = false,
                            busy = false,
                            error = it.message ?: it.toString(),
                            enabled = !enabled,
                        )
                    }
            }
        },
        onStartPicking = { scope.launch { loadApps() } },
        onCancelPicking = { state = state.copy(picking = false, apps = emptyList()) },
        onPick = { app ->
            scope.launch {
                state = state.copy(busy = true, error = null)
                val path = app.packageInfo.applicationInfo?.sourceDir
                if (path == null) {
                    state = state.copy(busy = false, error = "missing apk path")
                    return@launch
                }
                runCatching {
                    val signature = getDynamicManagerSignature(path)
                    addDynamicManager(app.packageName, signature)
                }
                    .onSuccess {
                        state = state.copy(picking = false, apps = emptyList())
                        refresh()
                    }
                    .onFailure {
                        state = state.copy(busy = false, error = it.message ?: it.toString())
                    }
            }
        },
        onRemove = { pkg ->
            scope.launch {
                state = state.copy(busy = true, error = null)
                runCatching { removeDynamicManager(pkg) }
                    .onSuccess { refresh() }
                    .onFailure {
                        state = state.copy(busy = false, error = it.message ?: it.toString())
                    }
            }
        },
        onRetry = { scope.launch { refresh() } },
    )

    when (LocalUiMode.current) {
        UiMode.Life -> DynamicManagersLife(state, actions)
        UiMode.Miuix -> DynamicManagersMiuix(state, actions)
        UiMode.Material, UiMode.Coui -> DynamicManagersMaterial(state, actions)
    }
}
