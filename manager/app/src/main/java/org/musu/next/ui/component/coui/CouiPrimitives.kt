package org.musu.next.ui.component.coui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import org.musu.next.ui.theme.CouiPalette
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 组件内部绘制原语（internal，不对外暴露）。
 *
 * 用 Foundation `BasicText` / `Image` 自绘，不引入 Material3 / Miuix 外观组件（方案乙）。
 * 所有颜色由调用方从 [LocalCouiPalette] token 传入，本文件零裸色。
 */
@Composable
internal fun CouiText(
    text: String,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight = FontWeight.W400,
    lineHeight: TextUnit = TextUnit.Unspecified,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = 1,
    overflow: TextOverflow = TextOverflow.Ellipsis,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            lineHeight = lineHeight,
            fontFamily = fontFamily,
            letterSpacing = letterSpacing,
            textAlign = textAlign,
        ),
        maxLines = maxLines,
        overflow = overflow,
    )
}

@Composable
internal fun CouiIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        colorFilter = ColorFilter.tint(tint),
    )
}

/**
 * COUI 三层蒙层（DESIGN.md §7.1）：Press 用 `cardPressed` 覆盖、Focus 用 2dp `focus` 环（offset 2dp）、
 * Hover 用 `primary` @6% 叠面（派生，仅指针）。三层同时命中优先级 Press > Focus > Hover，只显示一层。
 *
 * 只做透明度/颜色，不做缩放位移；ColorOS 曲线由 Foundation 交互源提供即时反馈。
 * [pressedColor] / [focusColor] / [hoverColor] 必须由调用方从 [LocalCouiPalette] token 取，零裸色。
 */
@Composable
internal fun Modifier.couiPressable(
    enabled: Boolean,
    onClick: (() -> Unit)?,
    pressedColor: Color,
    focusColor: Color,
    hoverColor: Color,
    shapeRadius: Dp = CouiRadius.r12,
    showFocusRing: Boolean = true,
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val hovered by source.collectIsHoveredAsState()
    val clickable = if (enabled && onClick != null) {
        Modifier.clickable(
            interactionSource = source,
            indication = null,
            onClick = onClick,
        )
    } else {
        Modifier
    }
    return this
        .drawBehind {
            val corner = CornerRadius(shapeRadius.toPx())
            val active = enabled && onClick != null
            // Press > Focus > Hover：只显示一层，不叠加。
            if (active && pressed) {
                drawRoundRect(color = pressedColor, cornerRadius = corner)
            } else if (active && showFocusRing && focused) {
                val offsetPx = CouiSpace.focusRingOffset.toPx()
                drawRoundRect(
                    color = focusColor,
                    topLeft = Offset(-offsetPx, -offsetPx),
                    size = Size(size.width + offsetPx * 2, size.height + offsetPx * 2),
                    cornerRadius = CornerRadius(corner.x + offsetPx),
                    style = Stroke(width = CouiSpace.focusRingWidth.toPx()),
                )
            } else if (active && hovered) {
                drawRoundRect(color = hoverColor, cornerRadius = corner)
            }
        }
        .then(clickable)
}

/** 从 palette 派生 hover 蒙层色（primary @6%），调用方无需写裸色或透明度常量。 */
internal fun CouiPalette.hoverOverlay(): Color = primary.copy(alpha = 0.06f)
