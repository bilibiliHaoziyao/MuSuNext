package org.musu.next.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Life Design 唯一 token 定义文件。
 *
 * 全项目**仅此文件**允许出现 `Color(0xFF...)` 字面量（P0 / spec §4.1、§12 K5）。
 * 色值唯一数据源：design-tokens.json（映射官网 website/landing/index.html :root）。
 * 其余 Life 文件只引用 [LifePalette] / [LifeTokens] / 刻度 object，不写裸色。
 */
object LifeTokens {
    // ---- A1 品牌锚点（两套主题共用，深色主色与柔光核心）----
    val BrandAccent: Color = Color(0xFF0D9488)
    val BrandAccentLt: Color = Color(0xFF14B8A6)
    val BrandSky: Color = Color(0xFF38BDF8)

    // ---- AMOLED 纯黑底（E5 / DARK_AMOLED）----
    val AmoledBlack: Color = Color(0xFF000000)

    // ---- 克制发光：仅 AccentLight 低 alpha 单层柔光，无渐变色阶（spec §4.2）----
    const val GlowAlphaMin: Float = 0.08f
    const val GlowAlphaMax: Float = 0.18f

    /** 状态点柔光色：以品牌高亮青绿叠加低 alpha；AMOLED 下调用方须按 [LifePalette.glowEnabled] 关闭。 */
    fun accentGlow(alpha: Float = GlowAlphaMax): Color =
        BrandAccentLt.copy(alpha = alpha.coerceIn(GlowAlphaMin, GlowAlphaMax))

    /** 官网 --mono 的 Compose 映射；数字/关键指标/标签统一使用它。 */
    val MonoFont: FontFamily = FontFamily.Monospace
}

/** Light 语义调色板（design-tokens.json `light` + `light.semanticTint`）。 */
private val LifeLight = LifePalette(
    background = Color(0xFFF6F9FC),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFEEF3F8),
    outline = Color(0xFFE2E8F0),
    primary = Color(0xFF0F766E),
    onPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFF0F766E),
    text = Color(0xFF1E293B),
    textMuted = Color(0xFF5B6B82),
    danger = Color(0xFFB91C1C),
    success = Color(0xFF15803D),
    info = Color(0xFF0369A1),
    warning = Color(0xFFB45309),
    focusRing = Color(0xFF0F766E),
    infoBg = Color(0xFFE7F6FD),
    infoTint = Color(0xFF0EA5E9),
    warningBg = Color(0xFFFEF5E7),
    warningTint = Color(0xFFF59E0B),
    dangerBg = Color(0xFFFCE9E9),
    dangerTint = Color(0xFFDC2626),
    successBg = Color(0xFFE7F8F2),
    successTint = Color(0xFF10B981),
    tintAlpha = 0.10f,
    isDark = false,
    isAmoled = false,
    glowEnabled = true,
)

/** Dark 语义调色板（design-tokens.json `dark` + `dark.semanticTint`）。 */
private val LifeDark = LifePalette(
    background = Color(0xFF0A0F1C),
    surface = Color(0xFF111A2E),
    surfaceAlt = Color(0xFF16223A),
    outline = Color(0xFF233149),
    primary = Color(0xFF14B8A6),
    onPrimary = Color(0xFF04201E),
    accent = Color(0xFF2DD4BF),
    text = Color(0xFFE6EDF7),
    textMuted = Color(0xFF94A7C0),
    danger = Color(0xFFFCA5A5),
    success = Color(0xFF6EE7B7),
    info = Color(0xFF7DD3FC),
    warning = Color(0xFFFCD34D),
    focusRing = Color(0xFF2DD4BF),
    infoBg = Color(0xFF162E46),
    infoTint = Color(0xFF38BDF8),
    warningBg = Color(0xFF2D2E2D),
    warningTint = Color(0xFFFBBF24),
    dangerBg = Color(0xFF2D2436),
    dangerTint = Color(0xFFF87171),
    successBg = Color(0xFF15303B),
    successTint = Color(0xFF34D399),
    tintAlpha = 0.12f,
    isDark = true,
    isAmoled = false,
    glowEnabled = true,
)

/**
 * Life 渲染层唯一消费的色集。
 *
 * @param glowEnabled 发光开关：DARK_AMOLED 为 false（E5：纯黑底并关发光）。
 */
data class LifePalette(
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val outline: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val text: Color,
    val textMuted: Color,
    val danger: Color,
    val success: Color,
    val info: Color,
    val warning: Color,
    val focusRing: Color,
    val infoBg: Color,
    val infoTint: Color,
    val warningBg: Color,
    val warningTint: Color,
    val dangerBg: Color,
    val dangerTint: Color,
    val successBg: Color,
    val successTint: Color,
    val tintAlpha: Float,
    val isDark: Boolean,
    val isAmoled: Boolean,
    val glowEnabled: Boolean,
)

/** 由明暗 + AMOLED 解析出最终 palette，集中实现 DARK_AMOLED 纯黑关发光。 */
internal fun lifePalette(isDark: Boolean, isAmoled: Boolean): LifePalette = when {
    isAmoled -> LifeDark.copy(
        background = LifeTokens.AmoledBlack,
        surface = LifeTokens.AmoledBlack,
        surfaceAlt = LifeTokens.AmoledBlack,
        glowEnabled = false,
        isAmoled = true,
    )

    isDark -> LifeDark
    else -> LifeLight
}

/** 供 [LifeMuSuNextTheme] 下发；默认 Light，主题包裹后必被 resolve 覆盖。 */
val LocalLifePalette = staticCompositionLocalOf { lifePalette(isDark = false, isAmoled = false) }

/** 间距刻度 dp（design-tokens.json `spacing.scale` + 命名槽位）。 */
object LifeSpace {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
    val xxxl: Dp = 48.dp
    val xxxxl: Dp = 64.dp

    val gutter: Dp = 16.dp
    val cardPadding: Dp = 16.dp
    val listItemGap: Dp = 12.dp
    val sectionGap: Dp = 24.dp
    val groupGap: Dp = 32.dp
    val touchTarget: Dp = 48.dp
    val hairline: Dp = 1.dp
    val focusRingWidth: Dp = 2.dp
    val focusRingOffset: Dp = 2.dp
}

/** 圆角刻度 dp（design-tokens.json `radius.scale`；禁全圆胶囊）。 */
object LifeRadius {
    val r4: Dp = 4.dp
    val r8: Dp = 8.dp
    val r12: Dp = 12.dp
    val r16: Dp = 16.dp
}

/** 字号 5 档 + 字重仅 2 档（design-tokens.json `fontSize` / `fontWeight`；禁 500/700）。 */
object LifeType {
    val meta: TextUnit = 12.sp
    val caption: TextUnit = 14.sp
    val body: TextUnit = 16.sp
    val title: TextUnit = 20.sp
    val display: TextUnit = 28.sp

    val regular: FontWeight = FontWeight.W400
    val semiBold: FontWeight = FontWeight.W600
    val mono: FontFamily = LifeTokens.MonoFont

    // 行高（design-tokens.json `typography.lineHeight`：meta 1.4 / caption 1.5 / body 1.6 / title·display 1.3）
    val metaLineHeight: TextUnit = 17.sp
    val captionLineHeight: TextUnit = 21.sp
    val bodyLineHeight: TextUnit = 26.sp
    val titleLineHeight: TextUnit = 26.sp
    val displayLineHeight: TextUnit = 36.sp
}

/** 动效三档时长 ms（design-tokens.json `motion.durationMs`；禁回弹/旋转/弹跳）。 */
object LifeMotion {
    const val InstantMs: Int = 80
    const val ConfirmMs: Int = 150
    const val EnterMs: Int = 200
}
