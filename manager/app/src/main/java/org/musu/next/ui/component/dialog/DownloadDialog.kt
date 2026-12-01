package org.musu.next.ui.component.dialog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import org.musu.next.R
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.component.coui.CouiDialogActions
import org.musu.next.ui.component.coui.CouiDialogFrame
import org.musu.next.ui.component.coui.CouiTextField
import org.musu.next.ui.component.life.LifeDialogActions
import org.musu.next.ui.component.life.LifeDialogFrame
import org.musu.next.ui.component.life.LifeTextField
import org.musu.next.ui.component.material.ExpressiveDialog
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.window.WindowDialog

@Composable
fun DownloadDialog(
    show: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Life -> DownloadDialogLife(show, onConfirm, onDismiss)
        UiMode.Coui -> DownloadDialogCoui(show, onConfirm, onDismiss)
        UiMode.Miuix -> DownloadDialogMiuix(show, onConfirm, onDismiss)
        UiMode.Material -> DownloadDialogMaterial(show, onConfirm, onDismiss)
    }
}

/**
 * COUI 版下载对话框：与另三套同一套校验（[isValidUrl]）与回调语义，输入框为自绘 [CouiTextField]。
 */
@Composable
private fun DownloadDialogCoui(
    show: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!show) return

    var url by remember { mutableStateOf("") }
    CouiDialogFrame(
        visible = show,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.download_dialog_title),
    ) {
        CouiTextField(
            value = url,
            onValueChange = { url = it },
            placeholder = stringResource(R.string.download_dialog_msg),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        )
        CouiDialogActions(
            confirmText = stringResource(android.R.string.ok),
            onConfirm = { onConfirm(url.trim()) },
            confirmEnabled = isValidUrl(url.trim()),
            dismissText = stringResource(android.R.string.cancel),
            onDismiss = onDismiss,
        )
    }
}

/**
 * Life 版下载对话框：与另两套同一套校验（[isValidUrl]）与回调语义，只换视觉层。
 * 输入框为自绘 [LifeTextField]，URL 键盘类型保持一致。
 */
@Composable
private fun DownloadDialogLife(
    show: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!show) return

    var url by remember { mutableStateOf("") }
    LifeDialogFrame(
        visible = show,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.download_dialog_title),
    ) {
        LifeTextField(
            value = url,
            onValueChange = { url = it },
            placeholder = stringResource(R.string.download_dialog_msg),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
        )
        LifeDialogActions(
            confirmText = stringResource(android.R.string.ok),
            onConfirm = { onConfirm(url.trim()) },
            confirmEnabled = isValidUrl(url.trim()),
            dismissText = stringResource(android.R.string.cancel),
            onDismiss = onDismiss,
        )
    }
}

@Composable
private fun DownloadDialogMaterial(
    show: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!show) return

    var url by remember { mutableStateOf("") }
    ExpressiveDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.download_dialog_title)) },
        text = {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                placeholder = { Text(stringResource(R.string.download_dialog_msg)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                enabled = isValidUrl(url.trim()),
                onClick = { onConfirm(url.trim()) }
            ) {
                Text(stringResource(android.R.string.ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        }
    )
}

@Composable
private fun DownloadDialogMiuix(
    show: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var url by remember { mutableStateOf("") }
    WindowDialog(
        show = show,
        title = stringResource(R.string.download_dialog_title),
        onDismissRequest = onDismiss,
        content = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = url,
                    onValueChange = { url = it },
                    label = stringResource(R.string.download_dialog_msg),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.padding(top = 12.dp)
                ) {
                    TextButton(
                        text = stringResource(android.R.string.cancel),
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(20.dp))
                    TextButton(
                        text = stringResource(android.R.string.ok),
                        enabled = isValidUrl(url.trim()),
                        onClick = { onConfirm(url.trim()) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColorsPrimary()
                    )
                }
            }
        }
    )
}

private fun isValidUrl(url: String): Boolean {
    if (url.isEmpty()) return false
    val uri = url.toUri()
    return uri.scheme.equals("https", ignoreCase = true) &&
        !uri.host.isNullOrEmpty() &&
        !uri.path.isNullOrEmpty()
}
