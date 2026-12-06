package org.musu.next.ui.viewmodel

import android.os.Build
import android.util.Log
import android.system.Os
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
import org.musu.next.BuildConfig
import org.musu.next.Natives
import org.musu.next.data.repository.SettingsRepository
import org.musu.next.data.repository.SettingsRepositoryImpl
import org.musu.next.getKernelVersion
import org.musu.next.ksuApp
import org.musu.next.ui.screen.home.HomeUiState
import org.musu.next.ui.screen.home.SystemInfo
import org.musu.next.ui.screen.home.getManagerVersion
import org.musu.next.data.registry.ExpectedFile
import org.musu.next.ui.util.DownloadCompletionAction
import org.musu.next.ui.util.checkNewVersion
import org.musu.next.ui.util.download
import org.musu.next.ui.util.getSELinuxStatusRaw
import org.musu.next.ui.util.module.LatestVersionInfo
import org.musu.next.ui.util.resolveDeviceName
import org.musu.next.ui.util.queryRootAvailable

class HomeViewModel(
    private val settingsRepo: SettingsRepository = SettingsRepositoryImpl()
) : ViewModel() {

    private companion object {
        const val TAG = "HomeViewModel"
    }

    // The initial value used to be `buildState()` straight in the constructor, which ran SELinux
    // probes, `getprop` and the root shell on the main thread before the first frame. Start from a
    // neutral state instead; [refresh] fills it in from an IO thread and the UI triggers it on the
    // first composition.
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun refresh() {
        viewModelScope.launch {
            val baseState = runCatching { withContext(Dispatchers.IO) { buildState() } }
                .onFailure {
                    if (it is CancellationException) throw it
                    Log.e(TAG, "failed to build home state", it)
                    // Never leave the UI in "not probed" forever: the loading state would spin
                    // indefinitely on a device where the probe always throws. Mark as probed and
                    // hand the failure reason to the UI, which renders an explicit error card
                    // instead of the (wrong) "unsupported" conclusion.
                    _uiState.update { current ->
                        if (current.isProbed) {
                            current
                        } else {
                            current.copy(
                                isProbed = true,
                                probeError = it.message?.takeIf(String::isNotBlank)
                                    ?: it.javaClass.simpleName,
                            )
                        }
                    }
                }
                .getOrNull() ?: return@launch
            _uiState.update { baseState }
            if (baseState.checkUpdateEnabled) {
                val latestVersionInfo = runCatching { withContext(Dispatchers.IO) { checkNewVersion() } }
                    .onFailure {
                        if (it is CancellationException) throw it
                        Log.w(TAG, "update check failed", it)
                    }
                    .getOrNull() ?: return@launch
                _uiState.update { it.copy(latestVersionInfo = latestVersionInfo) }
            }
        }
    }

    /**
     * Downloads the latest manager APK in-app and hands it to the system installer. Downloads
     * through the verified path (URL allowlist + SHA-256 from the GitHub release digest) whenever
     * the release provides size/hash; otherwise falls back to a plain download. Falls back to
     * opening the URL in a browser if the download cannot be started.
     */
    fun updateManager(info: LatestVersionInfo, openFallback: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!info.isVerifiable) {
                withContext(Dispatchers.Main) { openFallback(info.downloadUrl) }
                return@launch
            }
            val fileName = info.downloadUrl.substringAfterLast('/')
                .ifEmpty { "MuSu_Next_${info.versionName}_${info.versionCode}-release.apk" }
            download(
                url = info.downloadUrl,
                fileName = fileName,
                expected = ExpectedFile(size = info.size, sha256 = info.sha256),
                completionAction = DownloadCompletionAction.INSTALL_APK,
                onFailed = {
                    // download() invokes onFailed on the main thread already.
                    // Verification/network failure: let the user download manually.
                    openFallback(info.downloadUrl)
                },
            )
        }
    }

    /** Must only be called from a background thread: it probes the root state and the shell. */
    private fun buildState(): HomeUiState {
        val kernelVersion = getKernelVersion()
        val isManager = Natives.isManager
        val ksuVersion = if (isManager) Natives.version else null
        val kernelUAPIVersion = if (isManager) Natives.kernelUAPIVersion else null
        val managerUAPIVersion = Natives.managerUAPIVersion
        val lkmMode = ksuVersion?.let { if (kernelVersion.isGKI()) Natives.isLkmMode else null }
        val isRootAvailable = queryRootAvailable()
        val managerVersion = getManagerVersion(ksuApp)

        return HomeUiState(
            isProbed = true,
            kernelVersion = kernelVersion,
            ksuVersion = ksuVersion,
            lkmMode = lkmMode,
            isLkmBundled = lkmMode == true && Natives.isLkmBundled,
            isManager = isManager,
            isManagerPrBuild = BuildConfig.IS_PR_BUILD,
            isKernelPrBuild = Natives.isPrBuild,
            requiresNewKernel = isManager && Natives.managerUAPIVersion > Natives.kernelUAPIVersion,
            requiresNewManager = isManager && Natives.managerUAPIVersion < Natives.kernelUAPIVersion,
            kernelUAPIVersion = kernelUAPIVersion,
            managerUAPIVersion = managerUAPIVersion,
            isRootAvailable = isRootAvailable,
            isSafeMode = Natives.isSafeMode,
            isLateLoadMode = Natives.isLateLoadMode,
            checkUpdateEnabled = settingsRepo.checkUpdate,
            managerTitle = settingsRepo.customManagerTitle,
            latestVersionInfo = LatestVersionInfo(),
            currentManagerVersionCode = managerVersion.versionCode,
            systemInfo = SystemInfo(
                kernelVersion = Os.uname().release,
                managerVersion = "${managerVersion.versionName} (${managerVersion.versionCode}-${managerUAPIVersion})",
                deviceModel = resolveDeviceName(),
                fingerprint = Build.FINGERPRINT,
                selinuxStatus = getSELinuxStatusRaw(),
                seccompStatus = runCatching {
                    Os.prctl(21 /* PR_GET_SECCOMP */, 0, 0, 0, 0)
                }.getOrDefault(-1),
            ),
        )
    }
}
