package org.musu.next.ui.component.coui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.musu.next.ui.theme.CouiMotion
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiTokens
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 开关（DESIGN.md §6.5）：轨道 40×22dp R8（功能例外圆端）、thumb 18dp 正圆；
 * 关 = outline(dividerOnSurface)、开 = primary（官方蓝，非文字 UI 件 3:1 达标）、thumb = surface。
 * 切换 150ms ColorOS Ease 只做位移+颜色。配套状态文字由 [label] 显示，不只靠颜色。
 */
@Composable
fun CouiSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
) {
    val palette = LocalCouiPalette.current
    val track by animateColorAsState(
        targetValue = if (checked) palette.primary else palette.dividerOnSurface,
        animationSpec = tween(durationMillis = CouiMotion.ConfirmMs, easing = CouiTokens.ColorOSEase),
        label = "couiSwitchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 0.dp,
        animationSpec = tween(durationMillis = CouiMotion.ConfirmMs, easing = CouiTokens.ColorOSEase),
        label = "couiSwitchThumb",
    )
    val trackShape = RoundedCornerShape(CouiRadius.r8)

    Row(
        modifier = modifier
            .size(width = CouiSpace.touchTarget, height = CouiSpace.touchTarget)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 22.dp)
                .background(track, trackShape),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 2.dp)
                    .padding(start = thumbOffset)
                    .size(18.dp)
                    .background(palette.surface, CircleShape),
            )
        }
        if (label != null) {
            Spacer(Modifier.width(CouiSpace.md))
            CouiText(
                text = label,
                color = if (enabled) palette.text else palette.textTertiary,
                fontSize = CouiType.content,
                lineHeight = CouiType.contentLineHeight,
                maxLines = 1,
            )
        }
    }
}
