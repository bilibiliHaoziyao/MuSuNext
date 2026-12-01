package org.musu.next.ui.component.coui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.ui.LocalMainPagerState
import org.musu.next.ui.component.bottombar.BottomBarDestination
import org.musu.next.ui.component.bottombar.NavigationBadgeState
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 底部导航（DESIGN.md §6.7）：高 56dp、背景 bar、顶部 1dp divider 发丝线、3–5 入口。
 * 选中项：primary 图标 + 主色文字 + 顶部 2dp primary 指示条；字重 500/400 为第二信号（不只靠颜色）。
 * 未选中：textMuted。每项点击盒 48dp，颜色 150ms 过渡，无图标弹跳。
 *
 * @param navigationBadge 角标状态；仅按目的地 ordinal 取对应计数，>0 显示蓝底角标。
 */
@Composable
fun CouiBottomBar(
    navigationBadge: NavigationBadgeState,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCouiPalette.current
    val mainState = LocalMainPagerState.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(palette.bar)
            .drawBehind {
                drawLine(
                    color = palette.divider,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = CouiSpace.hairline.toPx(),
                )
            },
    ) {
        BottomBarDestination.entries.forEachIndexed { index, destination ->
            val selected = mainState.selectedPage == index
            val tint = if (selected) palette.primary else palette.textMuted
            val weight = if (selected) CouiType.medium else CouiType.regular
            val badgeCount = couiBadgeCountFor(index, navigationBadge)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .couiPressable(
                        enabled = true,
                        onClick = { mainState.animateToPage(index) },
                        pressedColor = palette.cardPressed,
                        focusColor = palette.focus,
                        hoverColor = palette.hoverOverlay(),
                        shapeRadius = CouiRadius.r4,
                        showFocusRing = false,
                    )
                    .drawBehind {
                        if (selected) {
                            drawLine(
                                color = palette.primary,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = CouiSpace.indicatorHeight.toPx(),
                            )
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box {
                    CouiIcon(
                        imageVector = destination.icon,
                        contentDescription = stringResource(destination.label),
                        tint = tint,
                        modifier = Modifier.size(24.dp),
                    )
                    if (badgeCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(width = 18.dp, height = 16.dp)
                                .background(
                                    palette.primary,
                                    androidx.compose.foundation.shape.RoundedCornerShape(CouiRadius.r4),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            CouiText(
                                text = badgeCount.toString(),
                                color = palette.onPrimary,
                                fontSize = CouiType.caption,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(CouiSpace.xs))
                CouiText(
                    text = stringResource(destination.label),
                    color = tint,
                    fontSize = CouiType.caption,
                    fontWeight = weight,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun couiBadgeCountFor(index: Int, state: NavigationBadgeState): Int = when (index) {
    BottomBarDestination.SuperUser.ordinal -> state.superuserCount
    BottomBarDestination.Module.ordinal -> state.moduleUpdatableCount.coerceAtLeast(state.moduleEnabledCount)
    else -> 0
}
