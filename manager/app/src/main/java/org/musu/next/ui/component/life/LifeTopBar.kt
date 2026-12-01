package org.musu.next.ui.component.life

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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 顶栏（DESIGN.md §6.1）：高度 56dp、背景 surface、底部 1dp outline 发丝线、
 * 标题 title 20sp/600 左对齐、点击盒 48dp。无折叠、无大标题动画。
 *
 * 状态栏：内容经 windowInsetsPadding 下移，发丝线仍画在内容区底边，
 * 保证边缘到边缘模式下标题不压时钟/挖孔。总高 = 状态栏 + 56dp。
 *
 * @param title 标题文案。
 * @param navigationIcon 返回/导航矢量图标（Icons.*），为 null 时不显示。
 * @param onNavigationClick 导航点击；为 null 时图标不可点。
 * @param actions 右侧动作区（放 24dp 图标按钮）。
 */
@Composable
fun LifeTopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: ImageVector? = null,
    navigationIconContentDescription: String? = null,
    onNavigationClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val palette = LocalLifePalette.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
            .heightIn(min = 56.dp)
            .drawBehind {
                drawLine(
                    color = palette.outline,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1f,
                )
            },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LifeSpace.gutter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (navigationIcon != null && onNavigationClick != null) {
                Box(
                    modifier = Modifier
                        .size(LifeSpace.touchTarget)
                        .lifePressable(true, onNavigationClick, palette.surfaceAlt),
                    contentAlignment = Alignment.Center,
                ) {
                    LifeIcon(
                        imageVector = navigationIcon,
                        contentDescription = navigationIconContentDescription,
                        tint = palette.text,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(LifeSpace.sm))
            }
            LifeText(
                text = title,
                color = palette.text,
                fontSize = LifeType.title,
                fontWeight = LifeType.semiBold,
                lineHeight = LifeType.titleLineHeight,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            actions()
        }
    }
}
