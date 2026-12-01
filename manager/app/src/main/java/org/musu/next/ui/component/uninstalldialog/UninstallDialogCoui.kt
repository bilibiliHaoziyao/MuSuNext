package org.musu.next.ui.component.uninstalldialog

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiDialogActions
import org.musu.next.ui.component.coui.CouiDialogFrame
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.dialog.rememberConfirmDialog
import org.musu.next.ui.navigation3.LocalNavigator
import org.musu.next.ui.navigation3.Route
import org.musu.next.ui.screen.flash.FlashIt
import org.musu.next.ui.screen.flash.UninstallType
import org.musu.next.ui.screen.flash.UninstallType.PERMANENT
import org.musu.next.ui.screen.flash.UninstallType.RESTORE_STOCK_IMAGE

/**
 * COUI 版卸载对话框（对应 UninstallDialogLife / Material / Miuix）。
 * 选项、路由跳转、二次确认流程与另三套完全一致，只换 COUI 视觉层。
 */
@Composable
fun UninstallDialogCoui(
    show: Boolean,
    onDismissRequest: () -> Unit,
) {
    val navigator = LocalNavigator.current
    val options = listOf(PERMANENT, RESTORE_STOCK_IMAGE)
    val showConfirmDialog = remember { mutableStateOf(false) }
    val runType = remember { mutableStateOf<UninstallType?>(null) }

    val run = { type: UninstallType ->
        when (type) {
            PERMANENT -> navigator.push(Route.Flash(FlashIt.FlashUninstall))
            RESTORE_STOCK_IMAGE -> navigator.push(Route.Flash(FlashIt.FlashRestore))
            else -> Unit
        }
    }

    CouiDialogFrame(
        visible = show,
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.settings_uninstall),
    ) {
        Column {
            options.forEach { type ->
                CouiListItem(
                    title = stringResource(type.title),
                    subtitle = stringResource(type.message),
                    icon = type.icon,
                    showChevron = true,
                    onClick = {
                        showConfirmDialog.value = true
                        runType.value = type
                    },
                )
            }
        }
        CouiDialogActions(
            confirmText = stringResource(android.R.string.cancel),
            onConfirm = onDismissRequest,
        )
    }

    val confirmDialog = rememberConfirmDialog(
        onConfirm = {
            showConfirmDialog.value = false
            onDismissRequest()
            runType.value?.let { type -> run(type) }
        },
        onDismiss = { showConfirmDialog.value = false },
    )

    val dialogTitle = runType.value?.let { type ->
        options.find { it == type }?.let { stringResource(it.title) }
    } ?: ""
    val dialogContent = runType.value?.let { type ->
        options.find { it == type }?.let { stringResource(it.message) }
    }

    if (showConfirmDialog.value) {
        confirmDialog.showConfirm(title = dialogTitle, content = dialogContent)
    }
}
