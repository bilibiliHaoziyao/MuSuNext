package org.musu.next.ui.viewmodel

import android.system.OsConstants
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.musu.next.Natives
import org.musu.next.R
import org.musu.next.data.repository.BuiltinRepository
import org.musu.next.data.repository.BuiltinRepositoryImpl
import org.musu.next.data.repository.SettingsRepository
import org.musu.next.data.repository.SettingsRepositoryImpl
import org.musu.next.ksuApp
import org.musu.next.ui.UiMode
import org.musu.next.ui.screen.builtin.BuiltinUiState
import org.musu.next.ui.screen.settings.SettingsUiState
import org.musu.next.ui.theme.ColorMode

class SettingsViewModel(
    private val repo: SettingsRepository = SettingsRepositoryImpl(),
    private val builtinRepo: BuiltinRepository = BuiltinRepositoryImpl(),
) : ViewModel() {

    private companion object {
        const val TAG = "SettingsViewModel"
    }

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        // The body below reads 20+ settings, most of which cross the root shell, and used to run
        // on the main thread with no error handling at all: one throw blanked the settings page
        // (or crashed it). Keep the defaults on failure and tell the user; a dedicated error field
        // is tracked separately.
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = runCatching {
                val checkUpdate = repo.checkUpdate
                val customManagerTitle = repo.customManagerTitle
                val checkModuleUpdate = repo.checkModuleUpdate
                val themeMode = repo.themeMode
                val miuixMonet = repo.miuixMonet
                val keyColor = repo.keyColor
                val enablePredictiveBack = repo.enablePredictiveBack
                val enableSwipeDismiss = repo.enableSwipeDismiss
                val pagerInterceptionMode = repo.pagerInterceptionMode
                val enableBlur = repo.enableBlur
                val enableFloatingBottomBar = repo.enableFloatingBottomBar
                val enableFloatingBottomBarBlur = repo.enableFloatingBottomBarBlur
                val enableNavigationBadge = repo.enableNavigationBadge
                val pageScale = repo.pageScale
                val moduleDescriptionMaxLines = repo.moduleDescriptionMaxLines
                val enableWebDebugging = repo.enableWebDebugging
                val colorStyle = repo.colorStyle
                val colorSpec = repo.colorSpec
                val isLkmMode = repo.isLkmMode()

                // Async loading for natives/features
                val suCompatStatus = repo.getSuCompatStatus()
                val suCompatPersistValue = repo.getSuCompatPersistValue()
                val isSuEnabled = repo.isSuEnabled()

                // Forced features show the value in effect, the persisted one is ignored
                val suCompatMode = when {
                    suCompatStatus == "forced" -> if (isSuEnabled) 0 else 2
                    suCompatPersistValue == 0L -> 2
                    !isSuEnabled -> 1
                    else -> 0
                }

                val kernelUmountStatus = repo.getKernelUmountStatus()
                val isKernelUmountEnabled = repo.isKernelUmountEnabled()
                val selinuxHideStatus = repo.getSelinuxHideStatus()
                val isSelinuxHideEnabled = repo.isSelinuxHideEnabled()
                val sulogStatus = repo.getSulogStatus()
                val isSulogEnabled = if (sulogStatus == "forced") {
                    repo.getSulogValue() == 1L
                } else {
                    repo.getSulogPersistValue() == 1L
                }
                val adbRootStatus = repo.getAdbRootStatus()
                val isAdbRootEnabled = if (adbRootStatus == "forced") {
                    repo.getAdbRootValue() == 1L
                } else {
                    repo.getAdbRootPersistValue() == 1L
                }
                val shellSuAdbOnlyStatus = repo.getShellSuAdbOnlyStatus()
                val isShellSuAdbOnlyEnabled = if (shellSuAdbOnlyStatus == "forced") {
                    repo.getShellSuAdbOnlyValue() == 1L
                } else {
                    repo.getShellSuAdbOnlyPersistValue() == 1L
                }
                val isDefaultUmountModules = repo.isDefaultUmountModules()
                val uiMode = repo.uiMode
                val autoJailbreak = repo.autoJailbreak
                val useSoftReboot = repo.useSoftReboot
                val isLateLoadMode = Natives.isLateLoadMode

                // Two arrow entries: they only carry a state prefix, the switches live on their own pages.
                val builtin = builtinRepo.list().fold(
                    onSuccess = { BuiltinUiState(snapshot = it) },
                    onFailure = { BuiltinUiState(loadFailed = true) },
                )

                _uiState.update {
                    it.copy(
                        uiMode = uiMode,
                        checkUpdate = checkUpdate,
                        customManagerTitle = customManagerTitle,
                        checkModuleUpdate = checkModuleUpdate,
                        themeMode = themeMode,
                        miuixMonet = miuixMonet,
                        keyColor = keyColor,
                        enablePredictiveBack = enablePredictiveBack,
                        enableSwipeDismiss = enableSwipeDismiss,
                        pagerInterceptionMode = pagerInterceptionMode,
                        enableBlur = enableBlur,
                        enableFloatingBottomBar = enableFloatingBottomBar,
                        enableFloatingBottomBarBlur = enableFloatingBottomBarBlur,
                        enableNavigationBadge = enableNavigationBadge,
                        pageScale = pageScale,
                        moduleDescriptionMaxLines = moduleDescriptionMaxLines,
                        enableWebDebugging = enableWebDebugging,
                        colorStyle = colorStyle,
                        colorSpec = colorSpec,
                        suCompatStatus = suCompatStatus,
                        suCompatMode = suCompatMode,
                        isSuEnabled = isSuEnabled,
                        adbRootStatus = adbRootStatus,
                        isAdbRootEnabled = isAdbRootEnabled,
                        shellSuAdbOnlyStatus = shellSuAdbOnlyStatus,
                        isShellSuAdbOnlyEnabled = isShellSuAdbOnlyEnabled,
                        kernelUmountStatus = kernelUmountStatus,
                        isKernelUmountEnabled = isKernelUmountEnabled,
                        selinuxHideStatus = selinuxHideStatus,
                        isSelinuxHideEnabled = isSelinuxHideEnabled,
                        sulogStatus = sulogStatus,
                        isSulogEnabled = isSulogEnabled,
                        isDefaultUmountModules = isDefaultUmountModules,
                        isLkmMode = isLkmMode,
                        autoJailbreak = autoJailbreak,
                        useSoftReboot = useSoftReboot,
                        isLateLoadMode = isLateLoadMode,
                        builtin = builtin,
                    )
                }
            }
            loaded.onFailure { e ->
                if (e is CancellationException) throw e
                Log.e(TAG, "failed to load settings", e)
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        ksuApp,
                        ksuApp.getString(R.string.settings_load_failed, e.message ?: e.javaClass.simpleName),
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    fun setCheckUpdate(enabled: Boolean) {
        repo.checkUpdate = enabled
        _uiState.update { it.copy(checkUpdate = enabled) }
    }

    fun setCustomManagerTitle(title: String) {
        val normalized = title.trim()
        repo.customManagerTitle = normalized
        _uiState.update { it.copy(customManagerTitle = normalized) }
    }

    fun setUiMode(mode: String) {
        val oldMode = repo.uiMode
        val currentThemeMode = repo.themeMode

        val newThemeMode = when {
            // 目标 Life（I1）：原样透传，不在渲染层之外改写 themeMode。
            mode == UiMode.Life.value -> currentThemeMode

            // 以下两条为现有行为，逐字保留（I2：M↔Ma 现有迁移不变）。
            oldMode == UiMode.Material.value && mode == UiMode.Miuix.value -> {
                val colorMode = ColorMode.fromValue(currentThemeMode)
                val baseMode = if (colorMode == ColorMode.DARK_AMOLED) 2 else currentThemeMode
                if (repo.miuixMonet && !colorMode.isMonet) {
                    ColorMode.fromValue(baseMode).toMonetMode()
                } else if (!repo.miuixMonet && colorMode.isMonet) {
                    ColorMode.fromValue(baseMode).toNonMonetMode()
                } else baseMode
            }

            oldMode == UiMode.Miuix.value && mode == UiMode.Material.value -> {
                val colorMode = ColorMode.fromValue(currentThemeMode)
                if (colorMode.isMonet) {
                    colorMode.toNonMonetMode()
                } else currentThemeMode
            }

            // 含 Life→Miuix / Life→Material（I1）及同风格不变：均不改写。
            else -> currentThemeMode
        }

        repo.uiMode = mode
        repo.themeMode = newThemeMode
        _uiState.update { it.copy(uiMode = mode, themeMode = newThemeMode) }
    }

    fun setCheckModuleUpdate(enabled: Boolean) {
        repo.checkModuleUpdate = enabled
        _uiState.update { it.copy(checkModuleUpdate = enabled) }
    }

    fun setThemeMode(mode: Int) {
        val currentUiMode = repo.uiMode
        val effectiveMode = if (currentUiMode == "miuix" && _uiState.value.miuixMonet) {
            mode + 3
        } else {
            mode
        }
        repo.themeMode = effectiveMode
        _uiState.update { it.copy(themeMode = effectiveMode) }
    }

    fun setColorMode(mode: ColorMode) {
        repo.themeMode = mode.value
        _uiState.update { it.copy(themeMode = mode.value) }
    }

    fun setMiuixMonet(enabled: Boolean) {
        val currentThemeMode = repo.themeMode
        val colorMode = ColorMode.fromValue(currentThemeMode)
        val newThemeMode = if (enabled) {
            if (!colorMode.isMonet) colorMode.toMonetMode() else currentThemeMode
        } else {
            if (colorMode.isMonet) colorMode.toNonMonetMode() else currentThemeMode
        }
        repo.miuixMonet = enabled
        repo.themeMode = newThemeMode
        _uiState.update { it.copy(miuixMonet = enabled, themeMode = newThemeMode) }
    }

    fun setKeyColor(color: Int) {
        repo.keyColor = color
        _uiState.update { it.copy(keyColor = color) }
    }

    fun setColorStyle(style: String) {
        repo.colorStyle = style
        _uiState.update { it.copy(colorStyle = style) }
    }

    fun setColorSpec(spec: String) {
        repo.colorSpec = spec
        _uiState.update { it.copy(colorSpec = spec) }
    }

    fun setEnablePredictiveBack(enabled: Boolean) {
        repo.enablePredictiveBack = enabled
        _uiState.update { it.copy(enablePredictiveBack = enabled) }
    }

    fun setEnableSwipeDismiss(enabled: Boolean) {
        repo.enableSwipeDismiss = enabled
        _uiState.update { it.copy(enableSwipeDismiss = enabled) }
    }

    fun setPagerInterceptionMode(mode: Int) {
        repo.pagerInterceptionMode = mode
        _uiState.update { it.copy(pagerInterceptionMode = mode.coerceIn(0, 2)) }
    }

    fun setEnableBlur(enabled: Boolean) {
        repo.enableBlur = enabled
        _uiState.update { it.copy(enableBlur = enabled) }
    }

    fun setEnableFloatingBottomBar(enabled: Boolean) {
        repo.enableFloatingBottomBar = enabled
        _uiState.update { it.copy(enableFloatingBottomBar = enabled) }
    }

    fun setEnableFloatingBottomBarBlur(enabled: Boolean) {
        repo.enableFloatingBottomBarBlur = enabled
        _uiState.update { it.copy(enableFloatingBottomBarBlur = enabled) }
    }

    fun setEnableNavigationBadge(enabled: Boolean) {
        repo.enableNavigationBadge = enabled
        _uiState.update { it.copy(enableNavigationBadge = enabled) }
    }

    fun setPageScale(scale: Float) {
        repo.pageScale = scale
        _uiState.update { it.copy(pageScale = scale) }
    }

    fun setModuleDescriptionMaxLines(lines: Int) {
        repo.moduleDescriptionMaxLines = lines
        _uiState.update { it.copy(moduleDescriptionMaxLines = lines) }
    }

    fun setEnableWebDebugging(enabled: Boolean) {
        repo.enableWebDebugging = enabled
        _uiState.update { it.copy(enableWebDebugging = enabled) }
    }

    fun setSuCompatMode(mode: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            when (mode) {
                0 -> if (repo.setSuEnabled(true)) {
                    repo.execKsudFeatureSave()
                    repo.setSuCompatModePref(0)
                    _uiState.update { it.copy(suCompatMode = 0, isSuEnabled = true) }
                }

                1 -> if (repo.setSuEnabled(true)) {
                    repo.execKsudFeatureSave()
                    if (repo.setSuEnabled(false)) {
                        // "Disable until reboot" implies it should be enabled on next boot.
                        // We set the preference to 0 (Enabled) to match the persistent state.
                        repo.setSuCompatModePref(0)
                        _uiState.update { it.copy(suCompatMode = 1, isSuEnabled = false) }
                    }
                }

                2 -> if (repo.setSuEnabled(false)) {
                    repo.execKsudFeatureSave()
                    repo.setSuCompatModePref(2)
                    _uiState.update { it.copy(suCompatMode = 2, isSuEnabled = false) }
                }
            }
        }
    }

    fun setKernelUmountEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (repo.setKernelUmountEnabled(enabled)) {
                repo.execKsudFeatureSave()
                _uiState.update { it.copy(isKernelUmountEnabled = enabled) }
            }
        }
    }

    fun setSelinuxHideEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            // Natives.kt 的契约：返回值 >= 0 为成功，负值为 errno（见 setSelinuxHideEnabled 的 KDoc）。
            // 与旁边 6 个开关（setSuEnabled / setKernelUmountEnabled / setSulogEnabled …）一致：
            // 只有内核真的接受了新值，才落盘并回显开关状态。
            val status = repo.setSelinuxHideEnabled(enabled)
            when {
                status >= 0 -> {
                    repo.execKsudFeatureSave()
                    _uiState.update { it.copy(isSelinuxHideEnabled = enabled) }
                }

                // -EAGAIN：内核还没拿到 sepolicy 备份，本次启用不可能立刻成功，但配置本身是有效的，
                // 保存后下次开机由 ksu_feature_apply_forced() 重试（kernel/feature/selinux_hide.c:522）。
                // 因此这里落盘 + 回显，并明确告知需要重启，不给“已生效”的错觉。
                status == -OsConstants.EAGAIN -> {
                    repo.execKsudFeatureSave()
                    _uiState.update { it.copy(isSelinuxHideEnabled = enabled) }
                    withContext(Dispatchers.Main) {
                        Toast.makeText(ksuApp, R.string.settings_selinux_hide_reboot_required,
                            Toast.LENGTH_LONG).show()
                    }
                }

                // 真失败：不落盘（否则把没生效的配置持久化）、不动 state（开关留在原值，不回显假状态）。
                else -> {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(ksuApp, ksuApp.getString(R.string.settings_selinux_hide_failed, status),
                            Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    fun setAutoJailbreak(enabled: Boolean) {
        repo.autoJailbreak = enabled
        _uiState.update { it.copy(autoJailbreak = enabled) }
    }

    fun setUseSoftReboot(enabled: Boolean) {
        repo.useSoftReboot = enabled
        _uiState.update { it.copy(useSoftReboot = enabled) }
    }

    fun setSulogEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (repo.setSulogEnabled(enabled)) {
                repo.execKsudFeatureSave()
                _uiState.update { it.copy(isSulogEnabled = enabled) }
            }
        }
    }

    fun setShellSuAdbOnlyEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (repo.setShellSuAdbOnlyEnabled(enabled)) {
                repo.execKsudFeatureSave()
                _uiState.update { it.copy(isShellSuAdbOnlyEnabled = enabled) }
            }
        }
    }

    fun setAdbRootEnabled(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (repo.setAdbRootEnabled(enabled)) {
                repo.execKsudFeatureSave()
                _uiState.update { it.copy(isAdbRootEnabled = enabled) }
            }
        }
    }

    fun setDefaultUmountModules(enabled: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            if (repo.setDefaultUmountModules(enabled)) {
                _uiState.update { it.copy(isDefaultUmountModules = enabled) }
            }
        }
    }
}
