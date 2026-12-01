package org.musu.next.ui.screen.builtin

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import org.musu.next.R
import org.musu.next.data.model.BuiltinComponent
import org.musu.next.data.model.BuiltinComponentId
import org.musu.next.data.model.BuiltinPendingReboot
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.component.RootRequiredHint
import org.musu.next.ui.component.bottombar.BottomBarDestination
import org.musu.next.ui.component.isKernelSuAvailable
import org.musu.next.ui.component.rebootlistpopup.rememberRebootAction
import org.musu.next.ui.navigation3.LocalNavigator
import org.musu.next.ui.navigation3.Route
import org.musu.next.ui.viewmodel.BuiltinViewModel
import org.musu.next.ui.viewmodel.MainActivityViewModel

/**
 * One page per component; [componentId] is a [BuiltinComponentId.wireId] carried by [Route.Builtin].
 */
@Composable
fun BuiltinScreen(componentId: String) {
    val id = BuiltinComponentId.fromWire(componentId) ?: return
    val uiMode = LocalUiMode.current
    val navigator = LocalNavigator.current
    // 未安装态：内建组件（MuZygisk / MuMount）是内核侧能力，没有内核时整页只给说明 + 安装入口。
    if (!isKernelSuAvailable()) {
        RootRequiredHint(
            title = builtinTitleText(id),
            onInstallClick = { navigator.push(Route.Install) },
            onBack = dropUnlessResumed { navigator.pop() },
        )
        return
    }
    val mainViewModel = viewModel<MainActivityViewModel>()
    val viewModel = viewModel<BuiltinViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val reboot = rememberRebootAction()
    var showForceDialog by remember { mutableStateOf(false) }

    val component = uiState.component(id)

    // Re-read on every resume: coming back from the module list must not show a stale "blocked".
    LifecycleResumeEffect(Unit) {
        viewModel.refresh()
        onPauseOrDispose { }
    }

    val actions = BuiltinActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onSetEnabled = { viewModel.setEnabled(id, it) },
        onForceEnable = { showForceDialog = true },
        onRetry = viewModel::refresh,
        onReboot = {
            // "待重启" is not the same on both pages (§9.4): the metamodule mounts during boot only,
            // so it always asks for a full reboot and ignores the soft-reboot preference.
            val soft = id == BuiltinComponentId.Zygisk &&
                component.pendingReboot == BuiltinPendingReboot.Soft
            reboot(if (soft) "soft_reboot" else "")
        },
        onOpenModuleList = {
            // The module list is a tab of the main pager; pushing its route opens it on that tab.
            mainViewModel.setSelectedMainPage(BottomBarDestination.Module.ordinal)
            navigator.push(Route.Module)
        },
        onViewLog = { navigator.push(Route.Sulog) },
        onOpenLink = uriHandler::openUri,
    )

    when (uiMode) {
        UiMode.Life -> BuiltinScreenLife(component, actions)
        UiMode.Miuix -> BuiltinScreenMiuix(component, actions)
        UiMode.Material -> BuiltinScreenMaterial(component, actions)
        UiMode.Coui -> BuiltinScreenCoui(component, actions)
    }

    if (showForceDialog) {
        val onConfirm = {
            showForceDialog = false
            viewModel.setEnabled(id, true, force = true)
        }
        val onDismiss = { showForceDialog = false }
        if (uiMode == UiMode.Coui) {
            BuiltinForceDialogCoui(
                component = component,
                onConfirm = onConfirm,
                onDismiss = onDismiss,
            )
        } else {
            BuiltinForceDialog(
                component = component,
                onConfirm = onConfirm,
                onDismiss = onDismiss,
            )
        }
    }
}

/** One shared warning dialog for both themes: forcing is the only risky action on this page. */
@Composable
private fun BuiltinForceDialog(
    component: BuiltinComponent,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val owner = listOfNotNull(
        component.conflictName?.takeIf { it.isNotBlank() },
        component.conflictVersion?.takeIf { it.isNotBlank() },
    ).joinToString(" ").ifBlank { stringResource(R.string.builtin_value_missing) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.builtin_force_dialog_title)) },
        text = { Text(stringResource(R.string.builtin_force_dialog_message, owner)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.builtin_force_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.builtin_force_dialog_cancel))
            }
        },
    )
}
