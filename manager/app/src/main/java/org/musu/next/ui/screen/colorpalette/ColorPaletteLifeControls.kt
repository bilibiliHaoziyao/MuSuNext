package org.musu.next.ui.screen.colorpalette

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** One selectable option row used by the inline choice lists. */
@Composable
internal fun LifeOptionRow(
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
            color = if (selected) palette.primary else palette.text,
            fontSize = LifeType.caption,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        if (selected) {
            LifeIcon(Icons.Rounded.Check, null, palette.primary, Modifier.size(LifeSpace.xl))
        }
    }
}
