package org.musu.next.ui.component.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayInputDialog
import org.musu.next.R
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode

private const val MAX_LEN = 32

/**
 * Sets the manager name shown on the home hero title.
 * Empty input restores the default product name.
 */
@Composable
fun ManagerTitleDialog(
    initialTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    when (LocalUiMode.current) {
        UiMode.Coui -> ManagerTitleDialogCoui(initialTitle, onDismiss, onConfirm)
        UiMode.Material -> ManagerTitleDialogMaterial(initialTitle, onDismiss, onConfirm)
    }
}

@Composable
private fun ManagerTitleDialogCoui(
    initialTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var value by remember { mutableStateOf(initialTitle) }
    OverlayInputDialog(
        show = true,
        value = value,
        onValueChange = { if (it.length <= MAX_LEN) value = it },
        title = stringResource(R.string.settings_manager_title),
        summary = stringResource(R.string.settings_manager_title_summary),
        label = stringResource(R.string.settings_manager_title_hint),
        maxCount = MAX_LEN,
        negative = DialogButtonBarAction(
            text = stringResource(R.string.settings_manager_title_cancel),
            onClick = onDismiss,
        ),
        positive = DialogButtonBarAction(
            text = stringResource(R.string.settings_manager_title_save),
            onClick = { onConfirm(value.trim()) },
        ),
        onDismissRequest = onDismiss,
    )
}

@Composable
private fun ManagerTitleDialogMaterial(
    initialTitle: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var value by remember { mutableStateOf(initialTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_manager_title)) },
        text = {
            Column {
                OutlinedTextField(
                    value = value,
                    onValueChange = {
                        if (it.length <= MAX_LEN) value = it
                    },
                    singleLine = true,
                    label = { Text(stringResource(R.string.settings_manager_title_hint)) },
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.settings_manager_title_summary),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(value.trim()) }) {
                Text(stringResource(R.string.settings_manager_title_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.settings_manager_title_cancel))
            }
        },
    )
}
