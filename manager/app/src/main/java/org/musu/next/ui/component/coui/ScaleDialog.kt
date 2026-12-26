package org.musu.next.ui.component.coui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import io.github.suqi8.coui.kmp.layout.DialogButtonBarAction
import io.github.suqi8.coui.kmp.overlay.OverlayInputDialog
import org.musu.next.R

@Composable
fun ScaleDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    volumeState: () -> Float,
    onVolumeChange: (Float) -> Unit,
) {
    var text by remember(show) {
        mutableStateOf((volumeState() * 100).toInt().toString())
    }
    OverlayInputDialog(
        show = show,
        value = text,
        onValueChange = { newValue ->
            if (newValue.all { it.isDigit() } && newValue.length <= 4) {
                text = newValue
            }
        },
        title = stringResource(R.string.settings_page_scale),
        summary = "80% - 110%",
        label = "%",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        negative = DialogButtonBarAction(
            text = stringResource(android.R.string.cancel),
            onClick = onDismissRequest,
        ),
        positive = DialogButtonBarAction(
            text = stringResource(android.R.string.ok),
            onClick = {
                val parsed = text.toIntOrNull()
                val clamped = parsed?.coerceIn(80, 110) ?: (volumeState() * 100).toInt()
                onVolumeChange(clamped / 100f)
                onDismissRequest()
            },
        ),
        onDismissRequest = onDismissRequest,
    )
}
