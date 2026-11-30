package org.musu.next.ui.component.life

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.Natives
import org.musu.next.ui.LocalMainPagerState
import org.musu.next.ui.component.bottombar.BottomBarDestination
import org.musu.next.ui.component.bottombar.NavigationBadgeState
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 底部导航（DESIGN.md §6.6）：高 56dp、背景 surface、顶部 1dp outline 发丝线、
 * 3–5 入口。选中项 accent 图标+accent 文字+顶部 2dp accent 指示条（文字字重 600/400 为第二信号）；
 * 未选中 textMuted。每项点击盒 48dp，颜色 150ms 过渡，无图标弹跳。
 *
 * 固定式底栏（不引入 Miuix floating/blur）。系统导航栏 inset 由外层 LifeScaffold 的
 * `navigationBarsPadding` 处理；本组件只画 56dp 主体。
 *
 * @param navigationBadge 角标状态；仅按目的地 ordinal 取对应计数，>0 显示等宽数字。
 */
@Composable
fun LifeBottomBar(
    navigationBadge: NavigationBadgeState,
    modifier: Modifier = Modifier,
) {
    if (!Natives.isFullFeatured()) return
    val palette = LocalLifePalette.current
    val mainState = LocalMainPagerState.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(palette.surface)
            .drawBehind {
                drawLine(
                    color = palette.outline,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1f,
                )
            },
    ) {
        BottomBarDestination.entries.forEachIndexed { index, destination ->
            val selected = mainState.selectedPage == index
            val tint = if (selected) palette.accent else palette.textMuted
            val weight = if (selected) LifeType.semiBold else LifeType.regular
            val badgeCount = badgeCountFor(index, navigationBadge)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
                    .lifePressable(enabled = true, onClick = { mainState.animateToPage(index) }, pressedColor = palette.surfaceAlt)
                    .drawBehind {
                        if (selected) {
                            drawLine(
                                color = palette.accent,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = 2f,
                            )
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            ) {
                Box {
                    LifeIcon(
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
                                .background(palette.primary, androidx.compose.foundation.shape.RoundedCornerShape(LifeRadius.r4)),
                            contentAlignment = Alignment.Center,
                        ) {
                            LifeText(
                                text = badgeCount.toString(),
                                color = palette.onPrimary,
                                fontSize = LifeType.meta,
                                fontFamily = LifeType.mono,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(LifeSpace.xs))
                LifeText(
                    text = stringResource(destination.label),
                    color = tint,
                    fontSize = LifeType.meta,
                    fontWeight = weight,
                    maxLines = 1,
                )
            }
        }
    }
}

private fun badgeCountFor(index: Int, state: NavigationBadgeState): Int = when (index) {
    BottomBarDestination.SuperUser.ordinal -> state.superuserCount
    BottomBarDestination.Module.ordinal -> state.moduleUpdatableCount.coerceAtLeast(state.moduleEnabledCount)
    else -> 0
}
