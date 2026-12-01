package org.musu.next.ui.component.coui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
 * COUI 列表项（DESIGN.md §6.4）：高度 ≥56dp；左图标 24dp(textMuted)；主文案 content 16/400/text；
 * 尾部值 body 14/textMuted 右对齐；箭头 20dp。垂直内距 12、水平 24（官方"列表特殊内距24"）。
 * Pressed：cardPressed 蒙层；Focus：2dp focus 环 offset 2dp；Hover：primary @6%。
 *
 * 层级靠 90/54/26% 三级灰阶（text / textMuted / textTertiary），不用彩色容器、不等宽数字。
 */
@Composable
fun CouiListItem(
    title: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    subtitle: String? = null,
    icon: ImageVector? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = false,
    showDivider: Boolean = true,
    enabled: Boolean = true,
) {
    val palette = LocalCouiPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .then(
                    if (onClick != null) {
                        Modifier.couiPressable(
                            enabled = enabled,
                            onClick = onClick,
                            pressedColor = palette.cardPressed,
                            focusColor = palette.focus,
                            hoverColor = palette.hoverOverlay(),
                            shapeRadius = CouiRadius.r4,
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = CouiSpace.listItemHorizontal, vertical = CouiSpace.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                CouiIcon(icon, null, palette.textMuted, Modifier.size(24.dp))
                Spacer(Modifier.width(CouiSpace.md))
            }
            Column(modifier = Modifier.weight(1f)) {
                CouiText(
                    text = title,
                    color = if (enabled) palette.text else palette.textTertiary,
                    fontSize = CouiType.content,
                    fontWeight = CouiType.regular,
                    lineHeight = CouiType.contentLineHeight,
                    maxLines = 1,
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(CouiSpace.xs))
                    CouiText(
                        text = subtitle,
                        color = palette.textMuted,
                        fontSize = CouiType.body,
                        lineHeight = CouiType.bodyLineHeight,
                        maxLines = 2,
                    )
                }
            }
            if (value != null) {
                Spacer(Modifier.width(CouiSpace.sm))
                CouiText(
                    text = value,
                    color = palette.textMuted,
                    fontSize = CouiType.body,
                    maxLines = 1,
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(CouiSpace.sm))
                Box { trailing() }
            }
            if (showChevron) {
                Spacer(Modifier.width(CouiSpace.xs))
                CouiIcon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.textTertiary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CouiSpace.listItemHorizontal),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(CouiSpace.hairline)
                        .background(palette.dividerOnSurface),
                )
            }
        }
    }
}
