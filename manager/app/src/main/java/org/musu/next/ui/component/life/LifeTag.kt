package org.musu.next.ui.component.life

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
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
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 标签（DESIGN.md §6.7）：R4、高 20dp、水平内距 8dp；
 * 背景 = 语义色 10–12% tint 底、文字 = 语义色深一档 meta 12sp/400；另附语义图标或状态词。
 * 禁全圆药丸、禁 eyebrow 小标签。
 *
 * 等宽场景（版本号/UAPI）用 `mono = true`：surfaceAlt 底 + text 字 + mono 族。
 *
 * @param text 标签文字（状态词，如 LKM / GKI / Enforcing / Safe Mode）。
 * @param tone 语义色调；决定 tint 底与文字色。
 * @param icon 可选语义图标（含图标即满足"不只靠颜色"）。
 * @param mono 是否用等宽族 + 中性底（用于版本号等数值标签）。
 */
@Composable
fun LifeTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: LifeTone = LifeTone.Neutral,
    icon: ImageVector? = null,
    mono: Boolean = false,
) {
    val palette = LocalLifePalette.current
    val (bg, fg) = if (mono) {
        palette.surfaceAlt to palette.text
    } else {
        toneColors(palette, tone)
    }
    val shape = RoundedCornerShape(LifeRadius.r4)
    Row(
        modifier = modifier
            .height(20.dp)
            .background(bg, shape)
            .border(LifeSpace.hairline, palette.outline, shape)
            .padding(horizontal = LifeSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            LifeIcon(icon, null, fg, Modifier.size(14.dp))
            Spacer(Modifier.width(LifeSpace.xs))
        }
        LifeText(
            text = text,
            color = fg,
            fontSize = LifeType.meta,
            fontWeight = LifeType.regular,
            fontFamily = if (mono) LifeType.mono else null,
            maxLines = 1,
        )
    }
}

/** Life 状态标签：语义四件套（info/warning/danger/success）+ 中性，颜色之外带文字标签。 */
@Composable
fun LifeStatusTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: LifeTone = LifeTone.Neutral,
    icon: ImageVector? = null,
) {
    LifeTag(text = text, modifier = modifier, tone = tone, icon = icon, mono = false)
}

/** 语义色调枚举（与 design-tokens.json `semanticTint` 对应）。 */
enum class LifeTone { Info, Warning, Danger, Success, Neutral }

@Composable
private fun toneColors(palette: org.musu.next.ui.theme.LifePalette, tone: LifeTone): Pair<Color, Color> =
    when (tone) {
        LifeTone.Info -> palette.infoBg to palette.info
        LifeTone.Warning -> palette.warningBg to palette.warning
        LifeTone.Danger -> palette.dangerBg to palette.danger
        LifeTone.Success -> palette.successBg to palette.success
        LifeTone.Neutral -> palette.surfaceAlt to palette.textMuted
    }
