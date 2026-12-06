package org.musu.next.ui.screen.home

import androidx.compose.runtime.Immutable
import org.musu.next.KernelVersion
import org.musu.next.ui.util.module.LatestVersionInfo

/**
 * Defaults describe the "nothing probed yet" state that is shown for the first frames. They are
 * not an error path: [org.musu.next.ui.viewmodel.HomeViewModel.buildState] always fills every
 * field, and a failure there is logged and surfaced as an explicit error card ([probeError])
 * instead of being rendered as a real value.
 *
 * @param isProbed `false` = 尚未探测，UI 必须渲染加载态而非任何结论。默认值里的
 *   [KernelVersion] 是 `(-1, -1, -1)`，`isGKI()` 为 false，所以任何「按字段推断状态」的判断
 *   在首帧都会落到「不受支持」这一分支上——那是一个假结论。状态卡必须先看这个标志。
 * @param probeError 探测失败的原因（仅用于 UI 区分「读不到」和「不支持」）；探测成功时为 null。
 */
@Immutable
data class HomeUiState(
    val isProbed: Boolean = false,
    val kernelVersion: KernelVersion = KernelVersion(-1, -1, -1),
    val ksuVersion: Int? = null,
    val managerUAPIVersion: Int = 0,
    val kernelUAPIVersion: Int? = null,
    val lkmMode: Boolean? = null,
    val isLkmBundled: Boolean = false,
    val isManager: Boolean = false,
    val isManagerPrBuild: Boolean = false,
    val isKernelPrBuild: Boolean = false,
    val requiresNewKernel: Boolean = false,
    val requiresNewManager: Boolean = false,
    val isRootAvailable: Boolean = false,
    val isSafeMode: Boolean = false,
    val isLateLoadMode: Boolean = false,
    val checkUpdateEnabled: Boolean = true,
    /** Empty means "use R.string.app_name". */
    val managerTitle: String = "",
    val latestVersionInfo: LatestVersionInfo = LatestVersionInfo(),
    val currentManagerVersionCode: Long = 0L,
    val systemInfo: SystemInfo = SystemInfo(),
    val probeError: String? = null,
) {
    val isSELinuxPermissive: Boolean
        get() = systemInfo.selinuxStatus == "Permissive"

    val showGkiWarning: Boolean
        get() = ksuVersion != null && lkmMode == false

    // Jailbreak mode runs on locked bootloaders, so flashing a boot image would brick the device.
    val canInstallKernelUpdate: Boolean
        get() = lkmMode == true && !isLateLoadMode

    val showCustomLkmBadge: Boolean
        get() = lkmMode == true && !isLkmBundled

    val showRootWarning: Boolean
        get() = ksuVersion != null && !isRootAvailable

    val showManagerPrBuildWarning: Boolean
        get() = isManager && isManagerPrBuild

    val showKernelPrBuildWarning: Boolean
        get() = isManager && !isManagerPrBuild && isKernelPrBuild

    val hasUpdate: Boolean
        get() = latestVersionInfo.versionCode > currentManagerVersionCode
}

@Immutable
data class HomeActions(
    val onInstallClick: () -> Unit,
    val onOpenUrl: (String) -> Unit,
    val onUpdateClick: () -> Unit = {},
)
