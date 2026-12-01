package org.musu.next.ui.component.coui

import androidx.compose.foundation.background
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
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI 轻量弹出菜单容器：surface + R12（小面板档），focusable 以便点击外部关闭。 */
@Composable
fun CouiMenuPopup(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!expanded) return
    val palette = LocalCouiPalette.current
    val shape = RoundedCornerShape(CouiRadius.r12)
    Popup(
        onDismissRequest = onDismissRequest,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier = Modifier
                .widthIn(min = 180.dp, max = 300.dp)
                .background(palette.surface, shape)
                .padding(vertical = CouiSpace.xs),
            content = content,
        )
    }
}

/** COUI 弹出菜单项：高 ≥48dp、水平 16 / 垂直 12 内距、按压 cardPressed 蒙层。 */
@Composable
fun CouiMenuItem(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCouiPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CouiSpace.touchTarget)
            .couiPressable(
                enabled = true,
                onClick = onClick,
                pressedColor = palette.cardPressed,
                focusColor = palette.focus,
                hoverColor = palette.hoverOverlay(),
                shapeRadius = CouiRadius.r4,
            )
            .padding(horizontal = CouiSpace.lg, vertical = CouiSpace.md),
        contentAlignment = Alignment.CenterStart,
    ) {
        CouiText(
            text = text,
            color = palette.text,
            fontSize = CouiType.content,
            maxLines = 1,
        )
    }
}
