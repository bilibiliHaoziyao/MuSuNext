package org.musu.next.ui.screen.snapshot
import androidx.compose.runtime.Composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

@Composable
internal fun LifeConfirmDialog(
    title: String,
    text: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissText: String? = null,
) {
    val palette = LocalLifePalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(LifeSpace.xxxl),
            contentAlignment = Alignment.Center,
        ) {
            LifeCard {
                LifeText(
                    text = title,
                    color = palette.text,
                    fontSize = LifeType.title,
                    fontWeight = LifeType.semiBold,
                    lineHeight = LifeType.titleLineHeight,
                    maxLines = 3,
                )
                Spacer(Modifier.height(LifeSpace.md))
                LifeText(
                    text = text,
                    color = palette.textMuted,
                    fontSize = LifeType.body,
                    lineHeight = LifeType.bodyLineHeight,
                    maxLines = 12,
                )
                Spacer(Modifier.height(LifeSpace.lg))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (dismissText != null) {
                        LifeButton(
                            text = dismissText,
                            onClick = onDismiss,
                            style = LifeButtonStyle.Secondary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    LifeButton(
                        text = confirmText,
                        onClick = onConfirm,
                        style = LifeButtonStyle.Primary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
