package org.musu.next.ui.webui

import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.life.LifeDialogActions
import org.musu.next.ui.component.life.LifeDialogFrame
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTextField
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 版 WebUI 事件处理（对应 [HandleWebUIEventMaterial] / [HandleWebUIEventMiuix]）。
 *
 * 事件分支（Alert / Confirm / Prompt / FileChooser）与结果回调语义逐字一致，
 * 弹窗换成 Foundation 自绘的 Life 对话框，避免 WebUI 页面在 Life 风格下弹出 Material3 外观。
 */
@Composable
fun HandleWebUIEventLife(
    webUIState: WebUIState,
    fileLauncher: ActivityResultLauncher<Intent>
) {
    val palette = LocalLifePalette.current

    when (val event = webUIState.uiEvent) {
        is WebUIEvent.ShowAlert -> {
            val showDialog = remember(event) { mutableStateOf(true) }
            LifeDialogFrame(
                visible = showDialog.value,
                onDismissRequest = {
                    webUIState.onAlertResult()
                    showDialog.value = false
                },
            ) {
                LifeText(
                    text = event.message,
                    color = palette.text,
                    fontSize = LifeType.caption,
                    lineHeight = LifeType.captionLineHeight,
                    maxLines = Int.MAX_VALUE,
                )
                LifeDialogActions(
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
            LifeDialogFrame(
                visible = showDialog.value,
                onDismissRequest = {
                    webUIState.onConfirmResult(false)
                    showDialog.value = false
                },
            ) {
                LifeText(
                    text = event.message,
                    color = palette.text,
                    fontSize = LifeType.caption,
                    lineHeight = LifeType.captionLineHeight,
                    maxLines = Int.MAX_VALUE,
                )
                LifeDialogActions(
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
            LifeDialogFrame(
                visible = showDialog.value,
                onDismissRequest = {
                    webUIState.onPromptResult(null)
                    showDialog.value = false
                },
            ) {
                LifeTextField(
                    value = state.value,
                    onValueChange = { state.value = it },
                    label = event.message,
                    singleLine = true,
                )
                LifeDialogActions(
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
