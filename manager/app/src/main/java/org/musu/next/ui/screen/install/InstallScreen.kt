package org.musu.next.ui.screen.install

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.musu.next.R
import org.musu.next.getKernelVersion
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.component.choosekmidialog.ChooseKmiDialog
import org.musu.next.ui.component.dialog.DownloadDialog
import org.musu.next.ui.component.dialog.rememberLoadingDialog
import org.musu.next.ui.navigation3.LocalNavigator
import org.musu.next.ui.navigation3.Route
import org.musu.next.ui.screen.flash.FlashIt
import org.musu.next.ui.util.LkmSelection
import org.musu.next.ui.util.getAvailablePartitions
import org.musu.next.ui.util.getCurrentKmi
import org.musu.next.ui.util.getDefaultPartition
import org.musu.next.ui.util.getSlotSuffix
import org.musu.next.ui.util.isAbDevice
import org.musu.next.ui.util.probeRemoteBootPartitions
import org.musu.next.ui.util.queryRootAvailable
import top.yukonga.miuix.kmp.basic.SnackbarHostState as MiuixSnackbarHostState

/** A/B partition scheme as reported by ksud. [Unknown] means the answer could not be read. */
private enum class PartitionScheme { Loading, Ab, NonAb, Unknown }

@Composable
fun InstallScreen() {
    val navigator = LocalNavigator.current
    val context = LocalContext.current
    val snackbarHost = remember { SnackbarHostState() }
    val miuixSnackbarHost = remember { MiuixSnackbarHostState() }
    val uiMode = LocalUiMode.current
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    var probeJob by remember { mutableStateOf<Job?>(null) }
    val loadingDialog = rememberLoadingDialog()

    var installMethod by rememberSaveable { mutableStateOf<InstallMethod?>(null) }
    var downloadDialogShown by rememberSaveable { mutableStateOf(false) }
    var remotePartitions by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var remotePartitionSelectionIndex by rememberSaveable { mutableIntStateOf(0) }
    var lkmSelection by rememberSaveable { mutableStateOf<LkmSelection>(LkmSelection.KmiNone) }
    var partitionSelectionIndex by rememberSaveable { mutableIntStateOf(0) }
    var hasCustomSelected by rememberSaveable { mutableStateOf(false) }
    val showChooseKmiDialog = rememberSaveable { mutableStateOf(false) }
    var advancedOptionsShown by rememberSaveable { mutableStateOf(false) }
    var allowShell by rememberSaveable { mutableStateOf(false) }
    var enableAdb by rememberSaveable { mutableStateOf(false) }
    var forceBackup by rememberSaveable { mutableStateOf(false) }

    val currentKmi by produceState(initialValue = "") { value = getCurrentKmi() }
    val partitions by produceState(initialValue = emptyList()) { value = getAvailablePartitions() }
    // null = ksud could not answer. Callers must not treat "empty string" as a valid value.
    val defaultPartition by produceState<String?>(initialValue = null) { value = getDefaultPartition() }
    // rootAvailable() reads a cache only; the probe spawns `su` and must stay off the main thread.
    val rootAvailable by produceState(initialValue = false) {
        value = withContext(Dispatchers.IO) { queryRootAvailable() }
    }
    val partitionScheme by produceState(initialValue = PartitionScheme.Loading) {
        value = when (isAbDevice()) {
            true -> PartitionScheme.Ab
            false -> PartitionScheme.NonAb
            null -> PartitionScheme.Unknown
        }
    }
    val isGkiDevice by produceState(initialValue = false) { value = getKernelVersion().isGKI() }
    // A non-root device legitimately has no answer from ksud, and that must not block the
    // file-based install path (it never did). Only a device that *does* have root, but where
    // ksud still could not name the scheme, is unsafe to flash on.
    val partitionSchemeUnknown = rootAvailable && partitionScheme == PartitionScheme.Unknown

    val selectFileTip = stringResource(id = R.string.select_file_tip, defaultPartition.orEmpty())
    val selectFileTipNoGki = stringResource(id = R.string.select_file_tip_nogki)
    val downloadFileMsg = stringResource(id = R.string.download_dialog_msg)
    val partitionUnknownMsg = stringResource(id = R.string.install_partition_unknown)
    val installMethodOptions = remember(rootAvailable, partitionScheme, isGkiDevice, selectFileTip, selectFileTipNoGki, downloadFileMsg) {
        buildList {
            add(InstallMethod.SelectFile(summary = if (isGkiDevice) selectFileTip else selectFileTipNoGki))
            add(InstallMethod.DownloadFile(summary = downloadFileMsg))
            if (rootAvailable && isGkiDevice) {
                add(InstallMethod.DirectInstall)
                // Flashing the inactive slot only makes sense on an A/B device, and only when
                // ksud actually confirmed the scheme.
                if (partitionScheme == PartitionScheme.Ab) {
                    add(InstallMethod.DirectInstallToInactiveSlot)
                }
            }
        }
    }

    val isOta = installMethod is InstallMethod.DirectInstallToInactiveSlot
    // null = ksud answered nothing; it must never be displayed or used as a real slot suffix.
    val slotSuffix by produceState<String?>(initialValue = null, isOta) { value = getSlotSuffix(isOta) }
    val defaultIndex = remember(partitions, defaultPartition) {
        defaultPartition?.let { partitions.indexOf(it) }?.coerceAtLeast(0) ?: 0
    }

    LaunchedEffect(partitions, defaultIndex, hasCustomSelected) {
        if (partitions.isEmpty()) return@LaunchedEffect
        if (!hasCustomSelected) {
            partitionSelectionIndex = defaultIndex.coerceIn(0, partitions.lastIndex)
        } else if (partitionSelectionIndex > partitions.lastIndex) {
            partitionSelectionIndex = partitions.lastIndex
        }
    }

    val displayPartitions = remember(partitions, defaultPartition) {
        partitions.map { name -> if (defaultPartition == name) "$name (default)" else name }
    }
    val remoteDisplayPartitions = remember(remotePartitions, defaultPartition) {
        remotePartitions.map { name -> if (defaultPartition == name) "$name (default)" else name }
    }

    fun showMessage(message: String) {
        scope.launch {
            // Miuix 变体在自己的 Scaffold 里渲染 miuixSnackbarHost；
            // Material 变体与 Life/COUI 共用下面那层风格无关的 SnackbarHost。
            if (uiMode == UiMode.Miuix) {
                miuixSnackbarHost.showSnackbar(message)
            } else {
                snackbarHost.showSnackbar(message)
            }
        }
    }

    val onInstall = install@{
        if (partitionSchemeUnknown) {
            // Last line of defence: every install entry point funnels through here.
            showMessage(partitionUnknownMsg)
            return@install
        }
        installMethod?.let { method ->
            navigator.push(
                Route.Flash(
                    when (method) {
                        is InstallMethod.DownloadFile -> FlashIt.DownloadBoot(
                            url = method.url ?: return@let,
                            partition = method.partition ?: return@let,
                            lkm = lkmSelection,
                            allowShell = allowShell,
                            enableAdb = enableAdb,
                            backup = forceBackup
                        )
                        else -> FlashIt.FlashBoot(
                            boot = if (method is InstallMethod.SelectFile) method.uri else null,
                            lkm = lkmSelection,
                            ota = method is InstallMethod.DirectInstallToInactiveSlot,
                            partition = partitions.getOrNull(partitionSelectionIndex),
                            allowShell = allowShell,
                            enableAdb = enableAdb,
                            backup = method is InstallMethod.SelectFile && forceBackup
                        )
                    }
                )
            )
        }
    }

    ChooseKmiDialog(
        show = showChooseKmiDialog.value,
        onDismissRequest = { showChooseKmiDialog.value = false },
        onSelected = { kmi ->
            kmi?.let {
                lkmSelection = LkmSelection.KmiString(it)
                onInstall()
            }
        }
    )

    DownloadDialog(
        show = downloadDialogShown,
        onConfirm = { url ->
            downloadDialogShown = false
            probeJob?.cancel()
            probeJob = scope.launch {
                try {
                    loadingDialog.showLoading()
                    val result = probeRemoteBootPartitions(url)
                    if (result.partitions.isEmpty()) {
                        showMessage(resources.getString(R.string.download_no_boot_partition))
                    } else {
                        val defaultIdx = defaultPartition
                            ?.let { result.partitions.indexOf(it) }
                            ?.coerceAtLeast(0) ?: 0
                        remotePartitions = result.partitions
                        remotePartitionSelectionIndex = defaultIdx
                        installMethod = InstallMethod.DownloadFile(
                            url = url,
                            partition = result.partitions[defaultIdx],
                            summary = downloadFileMsg,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    showMessage(
                        resources.getString(R.string.download_probe_failed, e.message ?: "")
                    )
                } finally {
                    loadingDialog.hide()
                }
            }
        },
        onDismiss = { downloadDialogShown = false }
    )

    val selectLkmLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == Activity.RESULT_OK) {
            it.data?.data?.let { uri ->
                if (isKoFile(context, uri)) {
                    lkmSelection = LkmSelection.LkmUri(uri)
                } else {
                    lkmSelection = LkmSelection.KmiNone
                    showMessage(resources.getString(R.string.install_only_support_ko_file))
                }
            }
        }
    }
    val selectImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (it.resultCode == Activity.RESULT_OK) {
            it.data?.data?.let { uri ->
                installMethod = InstallMethod.SelectFile(uri, summary = if (isGkiDevice) selectFileTip else selectFileTipNoGki)
            }
        }
    }

    val state = InstallUiState(
        installMethod = installMethod,
        lkmSelection = lkmSelection,
        partitionSelectionIndex = partitionSelectionIndex,
        displayPartitions = displayPartitions,
        remoteDisplayPartitions = remoteDisplayPartitions,
        remotePartitionSelectionIndex = remotePartitionSelectionIndex,
        currentKmi = currentKmi,
        slotSuffix = slotSuffix.orEmpty(),
        installMethodOptions = installMethodOptions,
        canSelectPartition = installMethod is InstallMethod.DirectInstall ||
            installMethod is InstallMethod.DirectInstallToInactiveSlot ||
            installMethod is InstallMethod.DownloadFile,
        advancedOptionsShown = advancedOptionsShown,
        allowShell = allowShell,
        enableAdb = enableAdb,
        forceBackup = forceBackup,
        canForceBackup = installMethod is InstallMethod.SelectFile,
    )
    val actions = InstallScreenActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onSelectMethod = { method ->
            if (partitionSchemeUnknown) {
                // No scheme means we cannot know which partition/slot is safe to write.
                showMessage(partitionUnknownMsg)
            } else {
                installMethod = method
            }
        },
        onDownloadFile = {
            if (partitionSchemeUnknown) {
                showMessage(partitionUnknownMsg)
            } else {
                downloadDialogShown = true
            }
        },
        onSelectBootImage = {
            selectImageLauncher.launch(Intent(Intent.ACTION_GET_CONTENT).apply { type = "application/octet-stream" })
        },
        onUploadLkm = {
            selectLkmLauncher.launch(Intent(Intent.ACTION_GET_CONTENT).apply { type = "application/octet-stream" })
        },
        onClearLkm = { lkmSelection = LkmSelection.KmiNone },
        onSelectPartition = { index ->
            hasCustomSelected = true
            val method = installMethod
            if (method is InstallMethod.DownloadFile) {
                remotePartitionSelectionIndex = index
                installMethod = method.copy(partition = remotePartitions.getOrNull(index))
            } else {
                partitionSelectionIndex = index
            }
        },
        onNext = {
            when {
                // Unknown scheme, or an OTA flash whose slot suffix ksud never reported: both
                // would write a partition we cannot name, so refuse to start.
                partitionSchemeUnknown -> showMessage(partitionUnknownMsg)
                isOta && slotSuffix == null -> showMessage(partitionUnknownMsg)
                else -> {
                    val isLkmSelected = lkmSelection != LkmSelection.KmiNone
                    val isKmiUnknown = currentKmi.isBlank()
                    val isKmiUnresolved = when (installMethod) {
                        // The download flow extracts the KMI itself; no manual
                        // selection needed.
                        is InstallMethod.DownloadFile -> false
                        is InstallMethod.SelectFile -> true
                        else -> isKmiUnknown
                    }
                    if (!isLkmSelected && isKmiUnresolved) {
                        showChooseKmiDialog.value = true
                    } else {
                        onInstall()
                    }
                }
            }
        },
        onAdvancedOptionsClicked = {
            advancedOptionsShown = !advancedOptionsShown
        },
        onSelectAllowShell = {
            allowShell = it
        },
        onSelectEnableAdb = {
            enableAdb = it
        },
        onSelectForceBackup = {
            forceBackup = it
        }
    )

    Box(modifier = Modifier.fillMaxSize()) {
        when (LocalUiMode.current) {
            UiMode.Life -> InstallScreenLife(state, actions, snackbarHost)
            UiMode.Miuix -> InstallScreenMiuix(state, actions, miuixSnackbarHost)
            UiMode.Material -> InstallScreenMaterial(state, actions, snackbarHost)
            UiMode.Coui -> InstallScreenCoui(state, actions, snackbarHost)
        }

        // Life / COUI 变体只收 snackbarHost 参数、函数体内不渲染宿主（SnackbarHost( 命中 0），
        // 于是安装失败 / 保存日志在这两套风格下完全静默。这里在分发外层统一挂一个风格无关的宿主。
        // Material 变体已在自己的 Scaffold 内渲染同一个 state，故这里不重复渲染（否则同一条提示会显示两次）。
        if (uiMode == UiMode.Life || uiMode == UiMode.Coui) {
            SnackbarHost(
                hostState = snackbarHost,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
            )
        }
    }
}
