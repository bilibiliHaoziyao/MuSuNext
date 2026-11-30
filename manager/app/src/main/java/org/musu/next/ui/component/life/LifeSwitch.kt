package org.musu.next.ui.component.life

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import org.musu.next.ui.theme.LifeMotion
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 开关（DESIGN.md §6.4）：轨道 40×22dp R8（功能例外圆端）、thumb 18dp 正圆；
 * 关 = outline、开 = primary、thumb = onPrimary；切换 150ms FastOutSlowIn 只做位移+颜色。
 *
 * 配套状态文字由 [label] 参数显示（开/关），不只靠颜色传达。点击盒 48dp。
 *
 * @param checked 是否开启。
 * @param onCheckedChange 状态变更回调。
 * @param label 可访问名称 / 配套文字标签；为 null 时无文字（调用方需自行提供标签）。
 * @param enabled 是否可操作。
 */
@Composable
fun LifeSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
) {
    val palette = LocalLifePalette.current
    val track by animateColorAsState(
        targetValue = if (checked) palette.primary else palette.outline,
        animationSpec = tween(durationMillis = LifeMotion.ConfirmMs, easing = FastOutSlowInEasing),
        label = "lifeSwitchTrack",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 18.dp else 0.dp,
        animationSpec = tween(durationMillis = LifeMotion.ConfirmMs, easing = FastOutSlowInEasing),
        label = "lifeSwitchThumb",
    )
    val trackShape = RoundedCornerShape(LifeRadius.r8)

    Row(
        modifier = modifier
            .size(width = LifeSpace.touchTarget, height = LifeSpace.touchTarget)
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
                .background(track, trackShape)
                .then(
                    if (!checked) Modifier.border(LifeSpace.hairline, palette.outline, trackShape) else Modifier
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 2.dp)
                    .padding(start = thumbOffset)
                    .size(18.dp)
                    .background(palette.onPrimary, CircleShape),
            )
        }
        if (label != null) {
            Spacer(Modifier.width(LifeSpace.md))
            LifeText(
                text = label,
                color = if (enabled) palette.text else palette.textMuted,
                fontSize = LifeType.body,
                lineHeight = LifeType.bodyLineHeight,
                maxLines = 1,
            )
        }
    }
}
