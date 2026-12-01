package org.musu.next.ui.component.coui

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI 按钮语义变体（DESIGN.md §6.6）。 */
enum class CouiButtonStyle { Primary, Secondary, Destructive, Ghost }

/**
 * COUI 按钮：高 44dp、R20（官方 XL20；紧凑档 R16）、水平内距 16dp、文字 body 14sp/500。
 *
 * - Primary：填充 accent（派生动作蓝 token，白字 5:1+）+ onAccent 文字。官方 primary 不用于按钮小字。
 * - Secondary：透明 + 1dp dividerOnSurface + text。
 * - Destructive：填充 error + onPrimary 反色文字。
 * - Ghost：透明 + accent 文字。
 *
 * 五态：Default / Pressed(cardPressed 叠加) / Focus(2dp focus) / Disabled(textTertiary) /
 * Loading(进度点替换文字，宽度保持)。
 */
@Composable
fun CouiButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: CouiButtonStyle = CouiButtonStyle.Primary,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
) {
    val palette = LocalCouiPalette.current
    val shape = RoundedCornerShape(CouiRadius.r20)
    val clickable = enabled && !loading

    val (container, content, outline) = when (style) {
        CouiButtonStyle.Primary -> Triple(palette.accent, palette.onAccent, null)
        CouiButtonStyle.Secondary -> Triple(Color.Transparent, palette.text, palette.dividerOnSurface)
        CouiButtonStyle.Destructive -> Triple(palette.error, palette.onPrimary, null)
        CouiButtonStyle.Ghost -> Triple(Color.Transparent, palette.accent, null)
    }
    val effContent = if (clickable) content else palette.textTertiary
    val effContainer = if (clickable) container else palette.bar

    Box(
        modifier = modifier
            .height(44.dp)
            .defaultMinSize(minWidth = CouiSpace.touchTarget)
            .background(effContainer, shape)
            .then(if (outline != null) Modifier.border(CouiSpace.hairline, outline, shape) else Modifier)
            .then(
                if (clickable) {
                    Modifier.couiPressable(
                        enabled = true,
                        onClick = onClick,
                        pressedColor = palette.cardPressed,
                        focusColor = palette.focus,
                        hoverColor = palette.hoverOverlay(),
                        shapeRadius = CouiRadius.r20,
                        showFocusRing = false,
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = CouiSpace.lg),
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
                    CouiIcon(icon, null, effContent, Modifier.size(20.dp))
                    Spacer(Modifier.width(CouiSpace.sm))
                }
                CouiText(
                    text = text,
                    color = effContent,
                    fontSize = CouiType.body,
                    fontWeight = CouiType.medium,
                    maxLines = 1,
                )
            }
        }
    }
}
