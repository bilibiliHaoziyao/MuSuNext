package org.musu.next.ui.component.coui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import io.github.suqi8.coui.kmp.basic.BasicComponentColors
import io.github.suqi8.coui.kmp.basic.BasicComponentDefaults
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayInputDialog
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import org.musu.next.R

@Composable
fun SuperEditArrow(
    modifier: Modifier = Modifier,
    title: String,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    defaultValue: Int = -1,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    enabled: Boolean = true,
    onValueChange: ((Int) -> Unit)? = null
) {
    val showDialog = remember { mutableStateOf(false) }

    ArrowPreference(
        title = title,
        titleColor = titleColor,
        summary = defaultValue.toString(),
        summaryColor = summaryColor,
        startAction = startAction,
        modifier = modifier,
        insideMargin = insideMargin,
        onClick = {
            showDialog.value = true
        },
        holdDownState = showDialog.value,
        enabled = enabled
    )

    if (showDialog.value) {
        EditDialog(
            title = title,
            show = true,
            onDismissRequest = { showDialog.value = false },
            dialogTextFieldValue = defaultValue,
            onValueChange = { onValueChange?.invoke(it) }
        )
    }
}

@Composable
private fun EditDialog(
    title: String,
    show: Boolean,
    onDismissRequest: () -> Unit,
    dialogTextFieldValue: Int,
    onValueChange: (Int) -> Unit,
) {
    var text by remember(show, dialogTextFieldValue) { mutableStateOf(dialogTextFieldValue.toString()) }

    OverlayInputDialog(
        show = show,
        value = text,
        onValueChange = { input ->
            val cleaned = buildString {
                if (input.startsWith('-')) append('-')
                for (c in input.drop(if (input.startsWith('-')) 1 else 0)) {
                    if (c.isDigit()) append(c)
                }
            }
            val longVal = cleaned.toLongOrNull()
            if (cleaned.isEmpty() || cleaned == "-" || (longVal != null && longVal in Int.MIN_VALUE..Int.MAX_VALUE)) {
                text = cleaned
            }
        },
        title = title,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        negative = DialogButtonBarAction(
            text = stringResource(android.R.string.cancel),
            onClick = onDismissRequest,
        ),
        positive = DialogButtonBarAction(
            text = stringResource(R.string.confirm),
            onClick = {
                onValueChange(text.toIntOrNull() ?: 0)
                onDismissRequest()
            },
        ),
        onDismissRequest = onDismissRequest,
    )
}
