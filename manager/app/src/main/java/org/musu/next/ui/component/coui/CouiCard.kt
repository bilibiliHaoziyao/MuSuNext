package org.musu.next.ui.component.coui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 卡片（COUI 身份组件，DESIGN.md §6.2）：R24、surface 底、**无描边、无阴影**
 * （靠与 bg 的明度差浮起）；内距 16dp；卡片间 12dp。卡片内不套卡片。
 *
 * 主角卡（首页状态卡）用 `highlighted = true` 仅把状态点交给内容表达，卡片本身不变色，
 * 保持"平表面不叠加发丝线与阴影"。
 *
 * @param onClick 点击回调；为 null 时卡片不可点、不显示按压态。
 */
@Composable
fun CouiCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalCouiPalette.current
    val shape = RoundedCornerShape(CouiRadius.r24)
    val pressable = if (onClick != null) {
        Modifier.couiPressable(
            enabled = true,
            onClick = onClick,
            pressedColor = palette.cardPressed,
            focusColor = palette.focusOnSurface,
            hoverColor = palette.hoverOverlay(),
            shapeRadius = CouiRadius.r24,
        )
    } else {
        Modifier
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface, shape)
            .then(pressable)
            .padding(CouiSpace.cardPadding),
        content = content,
    )
}

/**
 * 分组卡（DESIGN.md §6.3）：组底 = bg（R24），组内 ListItem 之间由调用方用 divider 发丝线分隔；
 * 不用彩色容器。组标题用 body 14sp / textMuted，位于组上方。
 */
@Composable
fun CouiCardListGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalCouiPalette.current
    val shape = RoundedCornerShape(CouiRadius.r24)
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.background, shape)
                .padding(vertical = CouiSpace.xs),
            content = content,
        )
    }
}
