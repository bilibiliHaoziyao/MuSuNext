package org.musu.next.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * COUI 唯一 token 定义文件（docs/specs/coui-design.md §3 / .design/coui/design-tokens.json）。
 *
 * 全项目**仅此文件**允许出现 `Color(0xFF...)` / `Color(0xAA...)` 字面量（P0）。
 * 色值唯一数据源：design-tokens.json —— 官方 13 token 逐字采信 `official.light` / `official.dark`；
 * 可达性生效值取 `light` / `dark`；语义 tint 取 `semanticTint`；AMOLED 纯黑为 DARK 态派生。
 * 其余 COUI 文件只引用 [CouiPalette] / [CouiOfficialTokens] / 刻度 object，不写裸色。
 */
object CouiTokens {
    // ---- AMOLED 纯黑底（DARK_AMOLED 派生：官方 dark pageBg 已是纯黑，surface 再降为纯黑）----
    val AmoledBlack: Color = Color(0xFF000000)

    // ---- ColorOS Ease（design-tokens.json motion.curve，设计侧选择，非官方数值声明）----
    val ColorOSEase = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}

/**
 * 官方 13 token 原值（design-tokens.json `official`，逐字采信勿改）。
 * 组件一般不直接用它，而用可达性生效的 [CouiPalette]；此处保留以证明来源可追溯。
 */
object CouiOfficialTokens {
    object Light {
        val primary = Color(0xFF0080FF)
        val onPrimary = Color(0xFFFFFFFF)
        val pageBg = Color(0xFFF0F1F2)
        val surface = Color(0xFFFFFFFF)
        val bar = Color(0xFFFAFAFA)
        val labelPrimary = Color(0xE6000000)
        val labelSecondary = Color(0x8A000000)
        val labelTertiary = Color(0x42000000)
        val success = Color(0xFF00BD13)
        val error = Color(0xFFDB382C)
        val divider = Color(0x1F000000)
        val cardPressed = Color(0xFFE6E6E6)
        val focus = Color(0x1F0080FF)
    }

    object Dark {
        val primary = Color(0xFF1A8CFF)
        val onPrimary = Color(0xFFFFFFFF)
        val pageBg = Color(0xFF000000)
        val surface = Color(0xFF1E1E1E)
        val bar = Color(0xFF1E1E1E)
        val labelPrimary = Color(0xE6FFFFFF)
        val labelSecondary = Color(0x8AFFFFFF)
        val labelTertiary = Color(0x4DFFFFFF)
        val success = Color(0xFF24B232)
        val error = Color(0xFFFF6C61)
        val divider = Color(0x33FFFFFF)
        val cardPressed = Color(0x33FFFFFF)
        val focus = Color(0x331A8CFF)
    }
}

/** Light 可达性生效调色板（design-tokens.json `light` + `semanticTint.light`）。 */
private val CouiLight = CouiPalette(
    background = Color(0xFFF0F1F2),
    surface = Color(0xFFFFFFFF),
    bar = Color(0xFFFAFAFA),
    divider = Color(0xFFD3D4D5),
    dividerOnSurface = Color(0xFFE0E0E0),
    text = Color(0xFF181818),
    textOnSurface = Color(0xFF191919),
    textMuted = Color(0xFF6E6F6F),
    textMutedOnSurface = Color(0xFF757575),
    textTertiary = Color(0xFFB2B3B3),
    primary = Color(0xFF0080FF),
    onPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFF0066CC),
    onAccent = Color(0xFFFFFFFF),
    success = Color(0xFF00BD13),
    successText = Color(0xFF007F0D),
    error = Color(0xFFDB382C),
    errorText = Color(0xFFC22E24),
    info = Color(0xFF0066CC),
    warning = Color(0xFF8A5300),
    cardPressed = Color(0xFFE6E6E6),
    focus = Color(0xFFD3E3F4),
    focusOnSurface = Color(0xFFE0F0FF),
    infoBg = Color(0xFFE6F2FF),
    infoText = Color(0xFF0066CC),
    infoTint = Color(0xFF0080FF),
    warningBg = Color(0xFFFEF6E9),
    warningText = Color(0xFF8A5300),
    warningTint = Color(0xFFF5A623),
    dangerBg = Color(0xFFFBEBEA),
    dangerText = Color(0xFFB42A20),
    dangerTint = Color(0xFFDB382C),
    successBg = Color(0xFFE6F8E7),
    successSemanticText = Color(0xFF007F0D),
    successTint = Color(0xFF00BD13),
    tintAlpha = 0.10f,
    isDark = false,
    isAmoled = false,
)

/** Dark 可达性生效调色板（design-tokens.json `dark` + `semanticTint.dark`）。 */
private val CouiDark = CouiPalette(
    background = Color(0xFF000000),
    surface = Color(0xFF1E1E1E),
    bar = Color(0xFF1E1E1E),
    divider = Color(0xFF333333),
    dividerOnSurface = Color(0xFF4B4B4B),
    text = Color(0xFFE6E6E6),
    textOnSurface = Color(0xFFE9E9E9),
    textMuted = Color(0xFF8A8A8A),
    textMutedOnSurface = Color(0xFF989898),
    textTertiary = Color(0xFF4D4D4D),
    primary = Color(0xFF1A8CFF),
    onPrimary = Color(0xFFFFFFFF),
    accent = Color(0xFF1A8CFF),
    onAccent = Color(0xFF0A0A0A),
    success = Color(0xFF24B232),
    successText = Color(0xFF24B232),
    error = Color(0xFFFF6C61),
    errorText = Color(0xFFFF6C61),
    info = Color(0xFF1A8CFF),
    warning = Color(0xFFFFD08A),
    cardPressed = Color(0xFF333333),
    focus = Color(0xFF051C33),
    focusOnSurface = Color(0xFF1D344B),
    infoBg = Color(0xFF1E2B39),
    infoText = Color(0xFF7CC0FF),
    infoTint = Color(0xFF1A8CFF),
    warningBg = Color(0xFF39301E),
    warningText = Color(0xFFFFD08A),
    warningTint = Color(0xFFFFB020),
    dangerBg = Color(0xFF392726),
    dangerText = Color(0xFFFF9A92),
    dangerTint = Color(0xFFFF6C61),
    successBg = Color(0xFF1F3020),
    successSemanticText = Color(0xFF6FD879),
    successTint = Color(0xFF24B232),
    tintAlpha = 0.12f,
    isDark = true,
    isAmoled = false,
)

/**
 * COUI 渲染层唯一消费的色集。
 *
 * - `background` = pageBg；`surface` = 卡片/对话框；`bar` = 顶/底栏（= surfaceAlt）。
 * - `text*` 三档为标签灰阶（90/54/26–30%）；层级靠灰阶，不用彩色容器。
 * - `primary` = 官方蓝（填充/指示/状态点）；`accent` = 派生动作蓝（按钮小字白字 5.57:1）。
 * - `success`/`error` 为官方填充色，小字用 `successText`/`errorText` 派生可达层。
 */
data class CouiPalette(
    val background: Color,
    val surface: Color,
    val bar: Color,
    val divider: Color,
    val dividerOnSurface: Color,
    val text: Color,
    val textOnSurface: Color,
    val textMuted: Color,
    val textMutedOnSurface: Color,
    val textTertiary: Color,
    val primary: Color,
    val onPrimary: Color,
    val accent: Color,
    val onAccent: Color,
    val success: Color,
    val successText: Color,
    val error: Color,
    val errorText: Color,
    val info: Color,
    val warning: Color,
    val cardPressed: Color,
    val focus: Color,
    val focusOnSurface: Color,
    val infoBg: Color,
    val infoText: Color,
    val infoTint: Color,
    val warningBg: Color,
    val warningText: Color,
    val warningTint: Color,
    val dangerBg: Color,
    val dangerText: Color,
    val dangerTint: Color,
    val successBg: Color,
    val successSemanticText: Color,
    val successTint: Color,
    val tintAlpha: Float,
    val isDark: Boolean,
    val isAmoled: Boolean,
)

/** 由明暗 + AMOLED 解析出最终 palette，集中实现 DARK_AMOLED 纯黑派生。 */
internal fun couiPalette(isDark: Boolean, isAmoled: Boolean): CouiPalette = when {
    isAmoled -> CouiDark.copy(
        background = CouiTokens.AmoledBlack,
        surface = CouiTokens.AmoledBlack,
        bar = CouiTokens.AmoledBlack,
        dividerOnSurface = CouiDark.divider,
        isAmoled = true,
    )

    isDark -> CouiDark
    else -> CouiLight
}

/** 供 [CouiMuSuNextTheme] 下发；默认 Light，主题包裹后必被 resolve 覆盖。 */
val LocalCouiPalette = staticCompositionLocalOf { couiPalette(isDark = false, isAmoled = false) }

/** 间距刻度 dp（design-tokens.json `spacing`：4/8/12/16/24 + 48 触控）。 */
object CouiSpace {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp

    val cardPadding: Dp = 16.dp
    val listItemHorizontal: Dp = 24.dp

    /**
     * 页面左右留白。契约原值为 24dp，0.0.14 发版前统一为 16dp：
     * 与 Life/Material 的 16dp 对齐，避免四套风格互切时内容横向跳动 8dp。
     * Miuix 的 12dp 是胶囊卡片的既有设计，保持不动（差 4dp，视觉可忽略）。
     */
    val pageGutter: Dp = 16.dp
    val itemGap: Dp = 12.dp
    val touchTarget: Dp = 48.dp
    val hairline: Dp = 1.dp
    val focusRingWidth: Dp = 2.dp
    val focusRingOffset: Dp = 2.dp
    val indicatorHeight: Dp = 2.dp
}

/** 圆角刻度 dp（design-tokens.json `radius`：4/8/12/16/20/24；identity = r24）。 */
object CouiRadius {
    val r4: Dp = 4.dp
    val r8: Dp = 8.dp
    val r12: Dp = 12.dp
    val r16: Dp = 16.dp
    val r20: Dp = 20.dp
    val r24: Dp = 24.dp
}

/** 字号 5 档 + 字重仅 2 档（design-tokens.json `fontSize` / `fontWeight`；禁 600/700）。 */
object CouiType {
    val caption: TextUnit = 12.sp
    val body: TextUnit = 14.sp
    val content: TextUnit = 16.sp
    val title: TextUnit = 20.sp
    val display: TextUnit = 28.sp

    val regular: FontWeight = FontWeight.W400
    val medium: FontWeight = FontWeight.W500

    // 行高（design-tokens.json `typography.lineHeight`：caption 1.4 / body·content 1.6 / title·display 1.3）
    val captionLineHeight: TextUnit = 17.sp
    val bodyLineHeight: TextUnit = 22.sp
    val contentLineHeight: TextUnit = 26.sp
    val titleLineHeight: TextUnit = 26.sp
    val displayLineHeight: TextUnit = 36.sp
}

/** 动效时长 ms（design-tokens.json `motion.durationMs`；禁回弹/旋转/弹跳）。 */
object CouiMotion {
    const val InstantMs: Int = 100
    const val ConfirmMs: Int = 150
    const val EnterMs: Int = 200
    const val ExitMs: Int = 200
}
