package org.musu.next.ui.component.life

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life 轻量弹出菜单容器：surface + R12 + 1dp outline，focusable 以便点击外部关闭。 */
@Composable
fun LifeMenuPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r12)
    Popup(
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 180.dp, max = 300.dp)
                .background(palette.surface, shape)
                .border(LifeSpace.hairline, palette.outline, shape)
                .padding(vertical = LifeSpace.xs),
            content = content,
        )
    }
}

/** Life 弹出菜单项：高 ≥44dp、水平 16 / 垂直 12 内距、按压 surfaceAlt。 */
@Composable
fun LifeMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLifePalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .lifePressable(enabled = true, onClick = onClick, pressedColor = palette.surfaceAlt)
            .padding(horizontal = LifeSpace.lg, vertical = LifeSpace.md),
        contentAlignment = Alignment.CenterStart,
    ) {
        LifeText(
            text = text,
            color = palette.text,
            fontSize = LifeType.body,
            maxLines = 1,
        )
    }
}
