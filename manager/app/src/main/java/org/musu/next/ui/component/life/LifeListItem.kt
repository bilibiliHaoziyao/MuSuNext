package org.musu.next.ui.component.life

import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 列表项（DESIGN.md §6.3）：高度 ≥56dp、左图标 24dp(textMuted)、主文案 body 16/400、
 * 尾部值 caption 14 mono 右对齐、箭头 20(textMuted)。垂直内距 12、水平 16；按压态 surfaceAlt。
 *
 * @param title 主文案。
 * @param value 尾部等宽右对齐值（版本号/SELinux 状态等），为 null 不显示。
 * @param subtitle 次要说明，为 null 不显示。
 * @param icon 前置矢量图标，为 null 不显示。
 * @param onClick 点击回调；为 null 时不可点。
 * @param trailing 尾部自定义槽位（开关/标签等）；与 value 互斥显示时由调用方择一。
 * @param showChevron 是否显示右箭头。
 * @param showDivider 是否在底部画 1dp outline 发丝线（全 App 需一致）。
 */
@Composable
fun LifeListItem(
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
    val palette = LocalLifePalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .then(
                    if (onClick != null) {
                        Modifier.lifePressable(enabled, onClick, palette.surfaceAlt)
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                LifeIcon(icon, null, palette.textMuted, Modifier.size(24.dp))
                Spacer(Modifier.width(LifeSpace.md))
            }
            Column(modifier = Modifier.weight(1f)) {
                LifeText(
                    text = title,
                    color = if (enabled) palette.text else palette.textMuted,
                    fontSize = LifeType.body,
                    fontWeight = LifeType.regular,
                    lineHeight = LifeType.bodyLineHeight,
                    maxLines = 1,
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(LifeSpace.xs))
                    LifeText(
                        text = subtitle,
                        color = palette.textMuted,
                        fontSize = LifeType.caption,
                        lineHeight = LifeType.captionLineHeight,
                        maxLines = 2,
                    )
                }
            }
            if (value != null) {
                Spacer(Modifier.width(LifeSpace.sm))
                LifeText(
                    text = value,
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    fontFamily = LifeType.mono,
                    maxLines = 1,
                )
            }
            if (trailing != null) {
                Spacer(Modifier.width(LifeSpace.sm))
                Box { trailing() }
            }
            if (showChevron) {
                Spacer(Modifier.width(LifeSpace.xs))
                LifeIcon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = palette.textMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LifeSpace.gutter),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(LifeSpace.hairline)
                        .background(palette.outline),
                )
            }
        }
    }
}
