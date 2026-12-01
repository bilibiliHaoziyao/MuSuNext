package org.musu.next.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowInsetsControllerCompat
import org.musu.next.ui.webui.MonetColorsProvider

/**
 * COUI 主题壳（spec §3 / DESIGN.md §10）。
 *
 * 固定使用 design-tokens.json 的 COUI 色板，**不消费** keyColor / paletteStyle / colorSpec / Monet
 * 的派生色；但尊重 ColorMode 的明暗语义，并在 DARK_AMOLED 下切纯黑。不引入 MiuixTheme /
 * MaterialExpressiveTheme 的视觉结论（方案乙自绘）。
 */
@Composable
fun CouiMuSuNextTheme(
    appSettings: AppSettings,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val palette = resolveCoui(appSettings.colorMode, isSystemInDarkTheme())

    // 与 MiuixTheme / MaterialTheme / LifeTheme 同构：图标色随明暗，浅色 true / 深色 false。
    LaunchedEffect(palette.isDark) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = !palette.isDark
            isAppearanceLightNavigationBars = !palette.isDark
        }
    }

    // WebUI 色注入：仅调用现有入口，不改内核/CSS 注入协议（§1.4 Out-of-Scope）。
    MonetColorsProvider.UpdateCss()

    // COUI 组件全部从 LocalCouiPalette 显式取色（零裸色）。
    // 但仍向内部遗留渲染链（GithubMarkdown、部分第三方 Compose 组件）下发一份由 COUI token
    // 映射出的 Material 色彩上下文：它们会读 MaterialTheme.colorScheme.primary 等值，若不下发
    // 就会落到 M3 基线紫色，造成 COUI 下出现紫粉色（P0 违规）。这里只提供色彩值，不使用任何
    // Material3 外观组件，视觉仍由 COUI token 决定。
    CompositionLocalProvider(
        LocalCouiPalette provides palette,
    ) {
        MaterialTheme(colorScheme = palette.toMaterialColorScheme()) {
            content()
        }
    }
}

/** 把 COUI 调色板映射成 Material `ColorScheme`，仅供内部遗留组件取色，防止回退 M3 基线紫色。 */
internal fun CouiPalette.toMaterialColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = bar,
            onPrimaryContainer = text,
            secondary = accent,
            onSecondary = onPrimary,
            secondaryContainer = bar,
            onSecondaryContainer = text,
            tertiary = info,
            onTertiary = onPrimary,
            tertiaryContainer = infoBg,
            onTertiaryContainer = text,
            background = background,
            onBackground = text,
            surface = surface,
            onSurface = textOnSurface,
            surfaceVariant = bar,
            onSurfaceVariant = textMuted,
            error = error,
            onError = onPrimary,
            errorContainer = dangerBg,
            onErrorContainer = dangerText,
            outline = dividerOnSurface,
            outlineVariant = dividerOnSurface,
            scrim = background,
            surfaceContainer = bar,
            surfaceContainerHigh = surface,
            surfaceContainerHighest = bar,
            surfaceContainerLow = surface,
            surfaceContainerLowest = surface,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = bar,
            onPrimaryContainer = text,
            secondary = accent,
            onSecondary = onPrimary,
            secondaryContainer = bar,
            onSecondaryContainer = text,
            tertiary = info,
            onTertiary = onPrimary,
            tertiaryContainer = infoBg,
            onTertiaryContainer = text,
            background = background,
            onBackground = text,
            surface = surface,
            onSurface = textOnSurface,
            surfaceVariant = bar,
            onSurfaceVariant = textMuted,
            error = error,
            onError = onPrimary,
            errorContainer = dangerBg,
            onErrorContainer = dangerText,
            outline = dividerOnSurface,
            outlineVariant = dividerOnSurface,
            scrim = background,
            surfaceContainer = bar,
            surfaceContainerHigh = surface,
            surfaceContainerHighest = bar,
            surfaceContainerLow = surface,
            surfaceContainerLowest = surface,
        )
    }
}

/**
 * 7 态 ColorMode → COUI 明暗解析（与 LifeTheme.resolve 同构）。
 *
 * - SYSTEM(0) / MONET_SYSTEM(3)：随系统（Monet 取色被屏蔽，仅取明暗语义）。
 * - LIGHT(1) / MONET_LIGHT(4)：浅色 COUI。
 * - DARK(2) / MONET_DARK(5)：深色 COUI。
 * - DARK_AMOLED(6)：深色 + 纯黑底。
 */
internal fun resolveCoui(colorMode: ColorMode, systemInDarkTheme: Boolean): CouiPalette {
    val isDark = colorMode.isDark || (colorMode.isSystem && systemInDarkTheme)
    return couiPalette(isDark = isDark, isAmoled = colorMode.isAmoled)
}
