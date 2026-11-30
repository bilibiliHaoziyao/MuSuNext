package org.musu.next.ui.component.life

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 侧栏（宽屏 split-pane，对应 MainActivity `useNavigationRail` 分支）：
 * 背景 surface、右侧 1dp outline 发丝线；入口与 [LifeBottomBar] 同源（BottomBarDestination）。
 * 选中项 accent 图标+文字+左侧 2dp accent 指示条，未选中 textMuted；字重 600/400 为第二信号。
 *
 * @param navigationBadge 角标状态（reserved：宽屏侧栏当前不显示数字角标，保留参数以稳定 API）。
 */
@Composable
fun LifeSideRail(
    navigationBadge: NavigationBadgeState,
    modifier: Modifier = Modifier,
) {
    if (!Natives.isFullFeatured()) return
    val palette = LocalLifePalette.current
    val mainState = LocalMainPagerState.current

    Column(
        modifier = modifier
            .width(80.dp)
            .fillMaxHeight()
            .background(palette.surface)
            .drawBehind {
                drawLine(
                    color = palette.outline,
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1f,
                )
            }
            .padding(vertical = LifeSpace.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        BottomBarDestination.entries.forEachIndexed { index, destination ->
            val selected = mainState.selectedPage == index
            val tint = if (selected) palette.accent else palette.textMuted
            val weight = if (selected) LifeType.semiBold else LifeType.regular

            Column(
                modifier = Modifier
                    .width(72.dp)
                    .height(64.dp)
                    .lifePressable(true, { mainState.animateToPage(index) }, palette.surfaceAlt)
                    .drawBehind {
                        if (selected) {
                            drawLine(
                                color = palette.accent,
                                start = Offset(0f, 0f),
                                end = Offset(0f, size.height),
                                strokeWidth = 2f,
                            )
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                LifeIcon(
                    imageVector = destination.icon,
                    contentDescription = stringResource(destination.label),
                    tint = tint,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.height(LifeSpace.xs))
                LifeText(
                    text = stringResource(destination.label),
                    color = tint,
                    fontSize = LifeType.meta,
                    fontWeight = weight,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(LifeSpace.sm))
        }
    }
}
