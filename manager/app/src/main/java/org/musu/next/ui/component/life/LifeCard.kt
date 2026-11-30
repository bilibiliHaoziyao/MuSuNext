package org.musu.next.ui.component.life

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 卡片（DESIGN.md §6.2）：R12、surface 底、1dp outline 描边、内距 16dp。
 *
 * 主角卡用 `highlighted = true` 仅把描边换成 accent，**不用彩色容器填充**；
 * 状态用文字标签表达，卡片内不套卡片（无阴影、无发光）。
 *
 * @param highlighted 是否为主角卡（accent 描边）。
 * @param onClick 点击回调；为 null 时卡片不可点、不显示按压态。
 * @param content 卡片内容。
 */
@Composable
fun LifeCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r12)
    val borderColor = if (highlighted) palette.accent else palette.outline
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface, shape)
            .border(LifeSpace.hairline, borderColor, shape)
            .then(
                if (onClick != null) {
                    Modifier.lifePressable(enabled = true, onClick = onClick, pressedColor = palette.surfaceAlt)
                } else {
                    Modifier
                }
            )
            .padding(LifeSpace.cardPadding),
        content = content,
    )
}

/**
 * 分组卡（DESIGN.md §6.2）：surfaceAlt 底 + 1dp outline，用于把一组相关项框在一起。
 * 与 [LifeCard] 二选一使用，避免卡片内套卡片。
 */
@Composable
fun LifeGroupCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r12)
    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surfaceAlt, shape)
                .border(LifeSpace.hairline, palette.outline, shape)
                .padding(LifeSpace.cardPadding),
            content = content,
        )
    }
}
