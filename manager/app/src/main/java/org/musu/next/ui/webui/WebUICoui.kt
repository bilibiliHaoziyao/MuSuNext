package org.musu.next.ui.webui

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiDialogActions
import org.musu.next.ui.component.coui.CouiDialogFrame
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTextField
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 版 WebUI 事件处理（对应 HandleWebUIEventLife / Material / Miuix）。
 * 事件分支（Alert / Confirm / Prompt / FileChooser）与结果回调语义逐字一致，
 * 弹窗换成 Foundation 自绘的 COUI 对话框，避免 WebUI 在 COUI 风格下弹 M3/Miuix 外观或空白。
 */
@Composable
fun HandleWebUIEventCoui(
    webUIState: WebUIState,
    fileLauncher: ActivityResultLauncher<Intent>,
) {
    val palette = LocalCouiPalette.current

    when (val event = webUIState.uiEvent) {
        is WebUIEvent.ShowAlert -> {
            val showDialog = remember(event) { mutableStateOf(true) }
            CouiDialogFrame(
                visible = showDialog.value,
                onDismissRequest = {
                    webUIState.onAlertResult()
                    showDialog.value = false
                },
            ) {
                CouiText(
                    text = event.message,
                    color = palette.text,
                    fontSize = CouiType.body,
                    lineHeight = CouiType.bodyLineHeight,
                    maxLines = Int.MAX_VALUE,
                )
                CouiDialogActions(
                    confirmText = stringResource(R.string.confirm),
                    onConfirm = {
                        webUIState.onAlertResult()
                        showDialog.value = false
                    },
                )
            }
        }

        is WebUIEvent.ShowConfirm -> {
            val showDialog = remember(event) { mutableStateOf(true) }
            CouiDialogFrame(
                visible = showDialog.value,
                onDismissRequest = {
                    webUIState.onConfirmResult(false)
                    showDialog.value = false
                },
            ) {
                CouiText(
                    text = event.message,
                    color = palette.text,
                    fontSize = CouiType.body,
                    lineHeight = CouiType.bodyLineHeight,
                    maxLines = Int.MAX_VALUE,
                )
                CouiDialogActions(
                    confirmText = stringResource(R.string.confirm),
                    onConfirm = {
                        webUIState.onConfirmResult(true)
                        showDialog.value = false
                    },
                    dismissText = stringResource(android.R.string.cancel),
                    onDismiss = {
                        webUIState.onConfirmResult(false)
                        showDialog.value = false
                    },
                )
            }
        }

        is WebUIEvent.ShowPrompt -> {
            val showDialog = remember(event) { mutableStateOf(true) }
            val state = remember(event) { mutableStateOf(event.defaultValue) }
            CouiDialogFrame(
                visible = showDialog.value,
                onDismissRequest = {
                    webUIState.onPromptResult(null)
                    showDialog.value = false
                },
            ) {
                CouiTextField(
                    value = state.value,
                    onValueChange = { state.value = it },
                    label = event.message,
                    singleLine = true,
                )
                CouiDialogActions(
                    confirmText = stringResource(R.string.confirm),
                    onConfirm = {
                        webUIState.onPromptResult(state.value)
                        showDialog.value = false
                    },
                    dismissText = stringResource(android.R.string.cancel),
                    onDismiss = {
                        webUIState.onPromptResult(null)
                        showDialog.value = false
                    },
                )
            }
        }

        is WebUIEvent.ShowFileChooser -> {
            LaunchedEffect(event) {
                try {
                    fileLauncher.launch(event.intent)
                } catch (_: Exception) {
                    webUIState.onFileChooserResult(null)
                }
            }
        }

        else -> {}
    }
}
