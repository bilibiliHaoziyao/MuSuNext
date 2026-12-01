package org.musu.next.ui.component.choosekmidialog

import androidx.compose.runtime.Composable
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode

@Composable
fun ChooseKmiDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onSelected: (String?) -> Unit
) {
    when (LocalUiMode.current) {
        UiMode.Life -> ChooseKmiDialogLife(show, onDismissRequest, onSelected)
        UiMode.Coui -> ChooseKmiDialogCoui(show, onDismissRequest, onSelected)
        UiMode.Miuix -> ChooseKmiDialogMiuix(show, onDismissRequest, onSelected)
        UiMode.Material -> ChooseKmiDialogMaterial(show, onDismissRequest, onSelected)
    }
}
