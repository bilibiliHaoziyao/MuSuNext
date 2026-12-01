package org.musu.next.ui.component.coui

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
import org.musu.next.ui.LocalMainPagerState
import org.musu.next.ui.component.bottombar.BottomBarDestination
import org.musu.next.ui.component.bottombar.NavigationBadgeState
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 侧栏（宽屏 split-pane，对应 MainActivity `useNavigationRail` 分支）：背景 surface、
 * 右侧 1dp divider 发丝线；入口与 [CouiBottomBar] 同源（BottomBarDestination）。
 * 选中项 primary 图标+文字+左侧 2dp primary 指示条，未选中 textMuted；字重 500/400 为第二信号。
 */
@Composable
fun CouiSideRail(
    navigationBadge: NavigationBadgeState,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCouiPalette.current
    val mainState = LocalMainPagerState.current

    Column(
        modifier = modifier
            .width(80.dp)
            .fillMaxHeight()
            .background(palette.surface)
            .drawBehind {
                drawLine(
                    color = palette.divider,
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = CouiSpace.hairline.toPx(),
                )
            }
            .padding(vertical = CouiSpace.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
    ) {
        BottomBarDestination.entries.forEachIndexed { index, destination ->
            val selected = mainState.selectedPage == index
            val tint = if (selected) palette.primary else palette.textMuted
            val weight = if (selected) CouiType.medium else CouiType.regular

            Column(
                modifier = Modifier
                    .width(72.dp)
                    .height(64.dp)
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
                                end = Offset(0f, size.height),
                                strokeWidth = CouiSpace.indicatorHeight.toPx(),
                            )
                        }
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CouiIcon(
                    imageVector = destination.icon,
                    contentDescription = stringResource(destination.label),
                    tint = tint,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.height(CouiSpace.xs))
                CouiText(
                    text = stringResource(destination.label),
                    color = tint,
                    fontSize = CouiType.caption,
                    fontWeight = weight,
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(CouiSpace.sm))
        }
    }
}
