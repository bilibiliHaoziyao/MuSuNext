package org.musu.next.ui.screen.sulog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.SulogEntry

@Composable
internal fun SulogDetailDialogLife(
    entry: SulogEntry,
    onDismiss: () -> Unit,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r16)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.surface, shape)
            .border(LifeSpace.hairline, palette.outline, shape)
            .padding(LifeSpace.cardPadding),
    ) {
        LifeText(
            text = sulogEntryTitle(entry),
            color = palette.text,
            fontSize = LifeType.title,
            fontWeight = LifeType.semiBold,
            lineHeight = LifeType.titleLineHeight,
        )
        Spacer(Modifier.height(LifeSpace.md))
        SelectionContainer {
            BasicText(
                text = sulogEntryDetailText(entry),
                style = TextStyle(color = palette.text, fontSize = LifeType.caption, fontFamily = LifeType.mono),
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
            )
        }
        Spacer(Modifier.height(LifeSpace.md))
        LifeButton(
            text = stringResource(android.R.string.ok),
            onClick = onDismiss,
            modifier = Modifier.fillMaxWidth(),
            style = LifeButtonStyle.Secondary,
        )
    }
}

@Composable
internal fun LifeMenuPanelLife(
    rows: List<LifeMenuRowLife>,
    onDismiss: () -> Unit,
) {
    val palette = LocalLifePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.xs)
            .background(palette.surfaceAlt, RoundedCornerShape(LifeRadius.r12))
            .padding(LifeSpace.xs),
    ) {
        rows.forEach { row ->
            LifeMenuOptionLife(row.label, row.selected) {
                row.onClick()
                onDismiss()
            }
        }
    }
}

internal data class LifeMenuRowLife(
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@Composable
internal fun LifeMenuOptionLife(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalLifePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = LifeSpace.touchTarget)
            .clickable(onClick = onClick)
            .padding(horizontal = LifeSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LifeText(
            text = label,
            color = palette.text,
            fontSize = LifeType.caption,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            LifeIcon(Icons.Rounded.Check, null, palette.primary, Modifier.size(LifeSpace.xl))
        }
    }
}

@Composable
internal fun LifeIconAction(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = LocalLifePalette.current
    Box(
        modifier = Modifier
            .size(LifeSpace.touchTarget)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LifeIcon(icon, description, palette.text, Modifier.size(LifeSpace.xl))
    }
}
