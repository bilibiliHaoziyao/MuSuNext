package org.musu.next.ui.webui

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.theme.COUITheme
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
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
            UiMode.Coui -> UpdateCssCoui()
            UiMode.Material -> UpdateCssMaterial(materialColorScheme ?: MaterialTheme.colorScheme)
        }
    }

    /** Material 版 WebUI 配色注入：把 [ColorScheme] 映射成 WebUI 使用的同一套 CSS 变量名。 */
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

    /** COUI 版 WebUI 配色注入：把 [COUITheme.colorScheme] 映射到同一套 CSS 变量名。 */
    @Composable
    private fun UpdateCssCoui() {
        val colorScheme = COUITheme.colorScheme

        LaunchedEffect(colorScheme) {
            val monetColors = mapOf(
                "primary" to colorScheme.primary.toCssValue(),
                "onPrimary" to colorScheme.onPrimary.toCssValue(),
                "primaryContainer" to colorScheme.containerTheme.toCssValue(),
                "onPrimaryContainer" to colorScheme.labelOnColor.toCssValue(),
                "inversePrimary" to colorScheme.primary.toCssValue(),
                "secondary" to colorScheme.secondaryContainer.toCssValue(),
                "onSecondary" to colorScheme.labelPrimary.toCssValue(),
                "secondaryContainer" to colorScheme.secondaryContainer.toCssValue(),
                "onSecondaryContainer" to colorScheme.labelPrimary.toCssValue(),
                "tertiary" to colorScheme.secondary.toCssValue(),
                "onTertiary" to colorScheme.primaryText.toCssValue(),
                "tertiaryContainer" to colorScheme.secondary.toCssValue(),
                "onTertiaryContainer" to colorScheme.primaryText.toCssValue(),
                "background" to colorScheme.backgroundWithCard.toCssValue(),
                "onBackground" to colorScheme.labelPrimary.toCssValue(),
                "surface" to colorScheme.cardBackground.toCssValue(),
                "tonalSurface" to colorScheme.cardBackground.toCssValue(),
                "onSurface" to colorScheme.labelPrimary.toCssValue(),
                "surfaceVariant" to colorScheme.card.toCssValue(),
                "onSurfaceVariant" to colorScheme.labelSecondaryVariant.toCssValue(),
                "surfaceTint" to colorScheme.primary.toCssValue(),
                "inverseSurface" to colorScheme.labelPrimary.toCssValue(),
                "inverseOnSurface" to colorScheme.backgroundWithCard.toCssValue(),
                "error" to colorScheme.error.toCssValue(),
                "onError" to colorScheme.onError.toCssValue(),
                "errorContainer" to colorScheme.containerRed.toCssValue(),
                "onErrorContainer" to colorScheme.error.toCssValue(),
                "outline" to colorScheme.outline.toCssValue(),
                "outlineVariant" to colorScheme.divider.toCssValue(),
                "scrim" to colorScheme.mask.toCssValue(),
                "surfaceBright" to colorScheme.cardBackground.toCssValue(),
                "surfaceDim" to colorScheme.backgroundWithCard.toCssValue(),
                "surfaceContainer" to colorScheme.cardBackground.toCssValue(),
                "surfaceContainerHigh" to colorScheme.cardPressed.toCssValue(),
                "surfaceContainerHighest" to colorScheme.surfaceContainerHighest.toCssValue(),
                "surfaceContainerLow" to colorScheme.cardBackground.toCssValue(),
                "surfaceContainerLowest" to colorScheme.cardBackground.toCssValue(),
                "filledTonalButtonContentColor" to colorScheme.labelOnColor.toCssValue(),
                "filledTonalButtonContainerColor" to colorScheme.secondaryContainer.toCssValue(),
                "filledTonalButtonDisabledContentColor" to colorScheme.labelSecondaryVariant.toCssValue(),
                "filledTonalButtonDisabledContainerColor" to colorScheme.card.toCssValue(),
                "filledCardContentColor" to colorScheme.labelOnColor.toCssValue(),
                "filledCardContainerColor" to colorScheme.containerTheme.toCssValue(),
                "filledCardDisabledContentColor" to colorScheme.labelSecondaryVariant.toCssValue(),
                "filledCardDisabledContainerColor" to colorScheme.card.toCssValue(),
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
