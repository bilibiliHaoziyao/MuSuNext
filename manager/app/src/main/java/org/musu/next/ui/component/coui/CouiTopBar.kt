package org.musu.next.ui.component.coui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 顶栏（DESIGN.md §6.1）：高度 56dp、背景 surface、无底部描边、圆角 0。
 * 标题 title 20sp/500 左对齐，左沿与内容区 16dp 对齐；无折叠、无大标题动画。
 * 返回/动作图标 24dp，点击盒 48×48dp，色彩 text；无 pill 全圆药丸。
 *
 * 状态栏：背景先铺满（含状态栏区），再用 windowInsetsPadding 下移内容，
 * 保证边缘到边缘模式下标题不压时钟/挖孔。总高 = 状态栏 + 56dp。
 */
@Composable
fun CouiTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = null,
    navigationIconContentDescription: String? = null,
    onNavigationClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val palette = LocalCouiPalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface)
            .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
            .heightIn(min = 56.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CouiSpace.pageGutter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (navigationIcon != null && onNavigationClick != null) {
                Box(
                    modifier = Modifier
                        .size(CouiSpace.touchTarget)
                        .couiPressable(
                            enabled = true,
                            onClick = onNavigationClick,
                            pressedColor = palette.cardPressed,
                            focusColor = palette.focus,
                            hoverColor = palette.hoverOverlay(),
                            shapeRadius = CouiRadius.r8,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    CouiIcon(
                        imageVector = navigationIcon,
                        contentDescription = navigationIconContentDescription,
                        tint = palette.text,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(CouiSpace.sm))
            }
            CouiText(
                text = title,
                color = palette.text,
                fontSize = CouiType.title,
                fontWeight = CouiType.medium,
                lineHeight = CouiType.titleLineHeight,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            actions()
        }
    }
}
