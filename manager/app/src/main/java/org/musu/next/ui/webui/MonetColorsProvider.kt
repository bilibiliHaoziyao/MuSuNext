package org.musu.next.ui.webui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.theme.LocalLifePalette
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.util.concurrent.atomic.AtomicReference

/**
 * @author rifsxd
 * @date 2025/6/2.
 */
object MonetColorsProvider {

    private val colorsCss: AtomicReference<String?> = AtomicReference(null)

    fun getColorsCss(): String {
        return colorsCss.get() ?: ""
    }

    @Composable
    fun UpdateCss(materialColorScheme: ColorScheme? = null) {
        when (LocalUiMode.current) {
            UiMode.Life -> UpdateCssLife()
            UiMode.Coui -> UpdateCssCoui()
            UiMode.Miuix -> UpdateCssMiuix()
            UiMode.Material -> UpdateCssMaterial(materialColorScheme ?: MaterialTheme.colorScheme)
        }
    }

    /**
     * COUI 版 WebUI 配色注入：把 [LocalCouiPalette] 映射成同一套 CSS 变量名，
     * 让 WebUI 内核页面跟随 COUI 配色（不改注入协议，仅替换取值来源）。
     */
    @Composable
    private fun UpdateCssCoui() {
        val palette = LocalCouiPalette.current

        LaunchedEffect(palette) {
            val monetColors = mapOf(
                "primary" to palette.primary.toCssValue(),
                "onPrimary" to palette.onPrimary.toCssValue(),
                "primaryContainer" to palette.bar.toCssValue(),
                "onPrimaryContainer" to palette.text.toCssValue(),
                "inversePrimary" to palette.accent.toCssValue(),
                "secondary" to palette.accent.toCssValue(),
                "onSecondary" to palette.onAccent.toCssValue(),
                "secondaryContainer" to palette.bar.toCssValue(),
                "onSecondaryContainer" to palette.text.toCssValue(),
                "tertiary" to palette.info.toCssValue(),
                "onTertiary" to palette.onPrimary.toCssValue(),
                "tertiaryContainer" to palette.infoBg.toCssValue(),
                "onTertiaryContainer" to palette.infoText.toCssValue(),
                "background" to palette.background.toCssValue(),
                "onBackground" to palette.text.toCssValue(),
                "surface" to palette.surface.toCssValue(),
                "tonalSurface" to palette.bar.toCssValue(),
                "onSurface" to palette.textOnSurface.toCssValue(),
                "surfaceVariant" to palette.bar.toCssValue(),
                "onSurfaceVariant" to palette.textMuted.toCssValue(),
                "surfaceTint" to palette.primary.toCssValue(),
                "inverseSurface" to palette.text.toCssValue(),
                "inverseOnSurface" to palette.surface.toCssValue(),
                "error" to palette.error.toCssValue(),
                "onError" to palette.onPrimary.toCssValue(),
                "errorContainer" to palette.dangerBg.toCssValue(),
                "onErrorContainer" to palette.dangerText.toCssValue(),
                "outline" to palette.dividerOnSurface.toCssValue(),
                "outlineVariant" to palette.dividerOnSurface.toCssValue(),
                "scrim" to palette.background.toCssValue(),
                "surfaceBright" to palette.surface.toCssValue(),
                "surfaceDim" to palette.surface.toCssValue(),
                "surfaceContainer" to palette.bar.toCssValue(),
                "surfaceContainerHigh" to palette.surface.toCssValue(),
                "surfaceContainerHighest" to palette.bar.toCssValue(),
                "surfaceContainerLow" to palette.surface.toCssValue(),
                "surfaceContainerLowest" to palette.surface.toCssValue(),
                "filledTonalButtonContentColor" to palette.onAccent.toCssValue(),
                "filledTonalButtonContainerColor" to palette.accent.toCssValue(),
                "filledTonalButtonDisabledContentColor" to palette.textTertiary.toCssValue(),
                "filledTonalButtonDisabledContainerColor" to palette.bar.toCssValue(),
                "filledCardContentColor" to palette.text.toCssValue(),
                "filledCardContainerColor" to palette.bar.toCssValue(),
                "filledCardDisabledContentColor" to palette.textTertiary.toCssValue(),
                "filledCardDisabledContainerColor" to palette.bar.toCssValue(),
            )

            colorsCss.set(monetColors.toCssVars())
        }
    }

    /**
     * Life 版 WebUI 配色注入：把 [LocalLifePalette] 映射成同一套 CSS 变量名，
     * 让 WebUI 内核页面跟随 Life 配色（不改注入协议，仅替换取值来源）。
     */
    @Composable
    private fun UpdateCssLife() {
        val palette = LocalLifePalette.current

        LaunchedEffect(palette) {
            val monetColors = mapOf(
                "primary" to palette.primary.toCssValue(),
                "onPrimary" to palette.onPrimary.toCssValue(),
                "primaryContainer" to palette.surfaceAlt.toCssValue(),
                "onPrimaryContainer" to palette.text.toCssValue(),
                "inversePrimary" to palette.accent.toCssValue(),
                "secondary" to palette.accent.toCssValue(),
                "onSecondary" to palette.onPrimary.toCssValue(),
                "secondaryContainer" to palette.surfaceAlt.toCssValue(),
                "onSecondaryContainer" to palette.text.toCssValue(),
                "tertiary" to palette.info.toCssValue(),
                "onTertiary" to palette.onPrimary.toCssValue(),
                "tertiaryContainer" to palette.infoBg.toCssValue(),
                "onTertiaryContainer" to palette.text.toCssValue(),
                "background" to palette.background.toCssValue(),
                "onBackground" to palette.text.toCssValue(),
                "surface" to palette.surface.toCssValue(),
                "tonalSurface" to palette.surfaceAlt.toCssValue(),
                "onSurface" to palette.text.toCssValue(),
                "surfaceVariant" to palette.surfaceAlt.toCssValue(),
                "onSurfaceVariant" to palette.textMuted.toCssValue(),
                "surfaceTint" to palette.primary.toCssValue(),
                "inverseSurface" to palette.text.toCssValue(),
                "inverseOnSurface" to palette.surface.toCssValue(),
                "error" to palette.danger.toCssValue(),
                "onError" to palette.onPrimary.toCssValue(),
                "errorContainer" to palette.dangerBg.toCssValue(),
                "onErrorContainer" to palette.danger.toCssValue(),
                "outline" to palette.outline.toCssValue(),
                "outlineVariant" to palette.outline.toCssValue(),
                "scrim" to Color.Black.toCssValue(),
                "surfaceBright" to palette.surface.toCssValue(),
                "surfaceDim" to palette.surface.toCssValue(),
                "surfaceContainer" to palette.surfaceAlt.toCssValue(),
                "surfaceContainerHigh" to palette.surface.toCssValue(),
                "surfaceContainerHighest" to palette.surfaceAlt.toCssValue(),
                "surfaceContainerLow" to palette.surface.toCssValue(),
                "surfaceContainerLowest" to palette.surface.toCssValue(),
                "filledTonalButtonContentColor" to palette.onPrimary.toCssValue(),
                "filledTonalButtonContainerColor" to palette.primary.toCssValue(),
                "filledTonalButtonDisabledContentColor" to palette.textMuted.toCssValue(),
                "filledTonalButtonDisabledContainerColor" to palette.surfaceAlt.toCssValue(),
                "filledCardContentColor" to palette.text.toCssValue(),
                "filledCardContainerColor" to palette.surfaceAlt.toCssValue(),
                "filledCardDisabledContentColor" to palette.textMuted.toCssValue(),
                "filledCardDisabledContainerColor" to palette.surfaceAlt.toCssValue()
            )

            colorsCss.set(monetColors.toCssVars())
        }
    }

    @Composable
    private fun UpdateCssMiuix() {
        val colorScheme = MiuixTheme.colorScheme

        LaunchedEffect(colorScheme) {
            val monetColors = mapOf(
                "primary" to colorScheme.primary.toCssValue(),
                "onPrimary" to colorScheme.onPrimary.toCssValue(),
                "primaryContainer" to colorScheme.primaryContainer.toCssValue(),
                "onPrimaryContainer" to colorScheme.onPrimaryContainer.toCssValue(),
                "inversePrimary" to colorScheme.primaryVariant.toCssValue(),
                "secondary" to colorScheme.secondary.toCssValue(),
                "onSecondary" to colorScheme.onSecondary.toCssValue(),
                "secondaryContainer" to colorScheme.secondaryContainer.toCssValue(),
                "onSecondaryContainer" to colorScheme.onSecondaryContainer.toCssValue(),
                "tertiary" to colorScheme.tertiaryContainerVariant.toCssValue(),
                "onTertiary" to colorScheme.tertiaryContainer.toCssValue(),
                "tertiaryContainer" to colorScheme.tertiaryContainer.toCssValue(),
                "onTertiaryContainer" to colorScheme.onTertiaryContainer.toCssValue(),
                "background" to colorScheme.background.toCssValue(),
                "onBackground" to colorScheme.onBackground.toCssValue(),
                "surface" to colorScheme.surface.toCssValue(),
                "tonalSurface" to colorScheme.surfaceContainer.toCssValue(),
                "onSurface" to colorScheme.onSurface.toCssValue(),
                "surfaceVariant" to colorScheme.surfaceVariant.toCssValue(),
                "onSurfaceVariant" to colorScheme.onSurfaceVariantSummary.toCssValue(),
                "surfaceTint" to colorScheme.primary.toCssValue(),
                "inverseSurface" to colorScheme.disabledOnSurface.toCssValue(),
                "inverseOnSurface" to colorScheme.surfaceContainer.toCssValue(),
                "error" to colorScheme.error.toCssValue(),
                "onError" to colorScheme.onError.toCssValue(),
                "errorContainer" to colorScheme.errorContainer.toCssValue(),
                "onErrorContainer" to colorScheme.onErrorContainer.toCssValue(),
                "outline" to colorScheme.outline.toCssValue(),
                "outlineVariant" to colorScheme.dividerLine.toCssValue(),
                "scrim" to colorScheme.windowDimming.toCssValue(),
                "surfaceBright" to colorScheme.surface.toCssValue(),
                "surfaceDim" to colorScheme.surface.toCssValue(),
                "surfaceContainer" to colorScheme.surfaceContainer.toCssValue(),
                "surfaceContainerHigh" to colorScheme.surfaceContainerHigh.toCssValue(),
                "surfaceContainerHighest" to colorScheme.surfaceContainerHighest.toCssValue(),
                "surfaceContainerLow" to colorScheme.surfaceContainer.toCssValue(),
                "surfaceContainerLowest" to colorScheme.surfaceContainer.toCssValue(),
                "filledTonalButtonContentColor" to colorScheme.onPrimaryContainer.toCssValue(),
                "filledTonalButtonContainerColor" to colorScheme.secondaryContainer.toCssValue(),
                "filledTonalButtonDisabledContentColor" to colorScheme.onSurfaceVariantSummary.toCssValue(),
                "filledTonalButtonDisabledContainerColor" to colorScheme.surfaceVariant.toCssValue(),
                "filledCardContentColor" to colorScheme.onPrimaryContainer.toCssValue(),
                "filledCardContainerColor" to colorScheme.primaryContainer.toCssValue(),
                "filledCardDisabledContentColor" to colorScheme.onSurfaceVariantSummary.toCssValue(),
                "filledCardDisabledContainerColor" to colorScheme.surfaceVariant.toCssValue()
            )

            colorsCss.set(monetColors.toCssVars())
        }
    }

    @Composable
    private fun UpdateCssMaterial(colorScheme: ColorScheme) {
        LaunchedEffect(colorScheme) {
            val monetColors = mapOf(
                "primary" to colorScheme.primary.toCssValue(),
                "onPrimary" to colorScheme.onPrimary.toCssValue(),
                "primaryContainer" to colorScheme.primaryContainer.toCssValue(),
                "onPrimaryContainer" to colorScheme.onPrimaryContainer.toCssValue(),
                "inversePrimary" to colorScheme.inversePrimary.toCssValue(),
                "secondary" to colorScheme.secondary.toCssValue(),
                "onSecondary" to colorScheme.onSecondary.toCssValue(),
                "secondaryContainer" to colorScheme.secondaryContainer.toCssValue(),
                "onSecondaryContainer" to colorScheme.onSecondaryContainer.toCssValue(),
                "tertiary" to colorScheme.tertiary.toCssValue(),
                "onTertiary" to colorScheme.onTertiary.toCssValue(),
                "tertiaryContainer" to colorScheme.tertiaryContainer.toCssValue(),
                "onTertiaryContainer" to colorScheme.onTertiaryContainer.toCssValue(),
                "background" to colorScheme.background.toCssValue(),
                "onBackground" to colorScheme.onBackground.toCssValue(),
                "surface" to colorScheme.surface.toCssValue(),
                "tonalSurface" to colorScheme.surfaceColorAtElevation(1.dp).toCssValue(),
                "onSurface" to colorScheme.onSurface.toCssValue(),
                "surfaceVariant" to colorScheme.surfaceVariant.toCssValue(),
                "onSurfaceVariant" to colorScheme.onSurfaceVariant.toCssValue(),
                "surfaceTint" to colorScheme.surfaceTint.toCssValue(),
                "inverseSurface" to colorScheme.inverseSurface.toCssValue(),
                "inverseOnSurface" to colorScheme.inverseOnSurface.toCssValue(),
                "error" to colorScheme.error.toCssValue(),
                "onError" to colorScheme.onError.toCssValue(),
                "errorContainer" to colorScheme.errorContainer.toCssValue(),
                "onErrorContainer" to colorScheme.onErrorContainer.toCssValue(),
                "outline" to colorScheme.outline.toCssValue(),
                "outlineVariant" to colorScheme.outlineVariant.toCssValue(),
                "scrim" to colorScheme.scrim.toCssValue(),
                "surfaceBright" to colorScheme.surfaceBright.toCssValue(),
                "surfaceDim" to colorScheme.surfaceDim.toCssValue(),
                "surfaceContainer" to colorScheme.surfaceContainer.toCssValue(),
                "surfaceContainerHigh" to colorScheme.surfaceContainerHigh.toCssValue(),
                "surfaceContainerHighest" to colorScheme.surfaceContainerHighest.toCssValue(),
                "surfaceContainerLow" to colorScheme.surfaceContainerLow.toCssValue(),
                "surfaceContainerLowest" to colorScheme.surfaceContainerLowest.toCssValue(),
                "filledTonalButtonContentColor" to colorScheme.onPrimaryContainer.toCssValue(),
                "filledTonalButtonContainerColor" to colorScheme.secondaryContainer.toCssValue(),
                "filledTonalButtonDisabledContentColor" to colorScheme.onSurfaceVariant.toCssValue(),
                "filledTonalButtonDisabledContainerColor" to colorScheme.surfaceVariant.toCssValue(),
                "filledCardContentColor" to colorScheme.onPrimaryContainer.toCssValue(),
                "filledCardContainerColor" to colorScheme.primaryContainer.toCssValue(),
                "filledCardDisabledContentColor" to colorScheme.onSurfaceVariant.toCssValue(),
                "filledCardDisabledContainerColor" to colorScheme.surfaceVariant.toCssValue()
            )

            colorsCss.set(monetColors.toCssVars())
        }
    }

    private fun Map<String, String>.toCssVars(): String {
        return buildString {
            append(":root {\n")
            for ((k, v) in this@toCssVars) {
                append("  --$k: $v;\n")
            }
            append("}\n")
        }
    }

    private fun Color.toCssValue(): String {
        fun Float.toHex(): String {
            return (this * 255).toInt().coerceIn(0, 255).toString(16).padStart(2, '0')
        }
        return if (alpha == 1f) {
            "#${red.toHex()}${green.toHex()}${blue.toHex()}"
        } else {
            "#${red.toHex()}${green.toHex()}${blue.toHex()}${alpha.toHex()}"
        }
    }
}
