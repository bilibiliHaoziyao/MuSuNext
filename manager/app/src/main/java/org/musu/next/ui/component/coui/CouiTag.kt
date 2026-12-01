package org.musu.next.ui.component.coui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import org.musu.next.ui.theme.CouiPalette
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI Tag / StatusTag（DESIGN.md §6.8）：R8、高 20dp、水平内距 8dp；背景 = 语义 tint 底（10%）、
 * 文字 = 语义深一档 caption 12sp/400；另附语义图标或状态词。禁全圆药丸、禁 eyebrow 小标签。
 * 状态 = 颜色 + 图标 + 文字三重编码，不只靠颜色。
 */
@Composable
fun CouiTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: CouiTone = CouiTone.Neutral,
    icon: ImageVector? = null,
    neutral: Boolean = false,
) {
    val palette = LocalCouiPalette.current
    val (bg, fg) = if (neutral) {
        palette.bar to palette.text
    } else {
        couiToneColors(palette, tone)
    }
    val shape = RoundedCornerShape(CouiRadius.r8)
    Row(
        modifier = modifier
            .height(20.dp)
            .background(bg, shape)
            .padding(horizontal = CouiSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            CouiIcon(icon, null, fg, Modifier.size(14.dp))
            Spacer(Modifier.width(CouiSpace.xs))
        }
        CouiText(
            text = text,
            color = fg,
            fontSize = CouiType.caption,
            fontWeight = CouiType.regular,
            maxLines = 1,
        )
    }
}

/** 语义色调枚举（与 design-tokens.json `semanticTint` 对应）。 */
enum class CouiTone { Info, Warning, Danger, Success, Neutral }

@Composable
private fun couiToneColors(palette: CouiPalette, tone: CouiTone): Pair<Color, Color> =
    when (tone) {
        CouiTone.Info -> palette.infoBg to palette.infoText
        CouiTone.Warning -> palette.warningBg to palette.warningText
        CouiTone.Danger -> palette.dangerBg to palette.dangerText
        CouiTone.Success -> palette.successBg to palette.successSemanticText
        CouiTone.Neutral -> palette.bar to palette.textMuted
    }
