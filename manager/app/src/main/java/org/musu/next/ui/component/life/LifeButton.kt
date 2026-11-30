package org.musu.next.ui.component.life

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life 按钮语义变体（DESIGN.md §6.5）。 */
enum class LifeButtonStyle { Primary, Secondary, Destructive, Ghost }

/**
 * Life 按钮：高 44dp、R8、水平内距 16dp、文字 caption 14sp/600。
 *
 * - Primary：primary 填充 + onPrimary 文字。
 * - Secondary：透明 + 1dp outline + text 文字。
 * - Destructive：danger 填充 + 反色文字。
 * - Ghost：透明 + accent 文字。
 *
 * 五态：Default / Pressed(surfaceAlt 叠加) / Disabled(不可点，textMuted) / Loading(进度指示替换文字，宽度保持)。
 *
 * @param loading 为 true 时显示圆形进度点替代文字，按钮宽度保持不跳动。
 */
@Composable
fun LifeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: LifeButtonStyle = LifeButtonStyle.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r8)
    val clickable = enabled && !loading

    val (container, content, outline) = when (style) {
        LifeButtonStyle.Primary -> Triple(palette.primary, palette.onPrimary, null)
        LifeButtonStyle.Secondary -> Triple(
            androidx.compose.ui.graphics.Color.Transparent,
            palette.text,
            palette.outline,
        )

        LifeButtonStyle.Destructive -> Triple(palette.danger, palette.onPrimary, null)
        LifeButtonStyle.Ghost -> Triple(
            androidx.compose.ui.graphics.Color.Transparent,
            palette.accent,
            null,
        )
    }
    val effContent = if (clickable) content else palette.textMuted
    val effContainer = if (clickable) container else palette.surfaceAlt

    Box(
        modifier = modifier
            .height(44.dp)
            .defaultMinSize(minWidth = LifeSpace.touchTarget)
            .background(effContainer, shape)
            .then(if (outline != null) Modifier.border(LifeSpace.hairline, outline, shape) else Modifier)
            .then(
                if (clickable) {
                    Modifier.lifePressable(enabled = true, onClick = onClick, pressedColor = palette.surfaceAlt)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = LifeSpace.lg),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .border(2.dp, effContent, CircleShape),
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    LifeIcon(icon, null, effContent, Modifier.size(20.dp))
                    Spacer(Modifier.width(LifeSpace.sm))
                }
                LifeText(
                    text = text,
                    color = effContent,
                    fontSize = LifeType.caption,
                    fontWeight = LifeType.semiBold,
                    maxLines = 1,
                )
            }
        }
    }
}
