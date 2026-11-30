package org.musu.next.ui.screen.colorpalette

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import org.musu.next.R
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.ColorMode
import org.musu.next.ui.theme.LifeSpace
import kotlin.math.roundToInt

/**
 * Life Design variant of [ColorPaletteScreenMaterial]. Every setter and option is preserved;
 * per spec §5.4 the picked color is stored normally but Life visuals stay on Life tokens.
 */
@Composable
fun ColorPaletteScreenLife(
    state: ColorPaletteUiState,
    actions: ColorPaletteScreenActions,
) {
    val uiState = state.uiState
    val currentColorMode = state.currentColorMode
    val currentKeyColor = uiState.keyColor
    val colorStyle = state.currentPaletteStyle
    val colorSpec = state.currentColorSpec
    val isDark = currentColorMode.isDark || currentColorMode.isSystem && isSystemInDarkTheme()
    val isAmoled = currentColorMode.isAmoled

    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(R.string.settings_theme),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        ) {
            item(key = "preview") {
                LifeThemePreviewCard(
                    keyColor = currentKeyColor,
                    mode = currentColorMode,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    paletteStyle = colorStyle,
                    colorSpec = colorSpec,
                )
            }
            item(key = "key_colors") {
                LifeKeyColorRow(currentKeyColor = currentKeyColor, onSetKeyColor = actions.onSetKeyColor)
            }
            item(key = "color_mode") {
                LifeColorModeRow(current = currentColorMode, onSetColorMode = actions.onSetColorMode)
            }
            item(key = "palette_options") {
                Column(
                    modifier = Modifier.padding(horizontal = LifeSpace.gutter),
                    verticalArrangement = Arrangement.spacedBy(LifeSpace.sm),
                ) {
                    val styles = PaletteStyle.entries
                    LifeChoiceRow(
                        icon = Icons.Rounded.Style,
                        title = stringResource(R.string.settings_color_style),
                        items = styles.map { it.name },
                        selectedIndex = styles.indexOf(colorStyle),
                        onSelect = { actions.onSetColorStyle(styles[it].name) },
                    )
                    val specs = ColorSpec.SpecVersion.entries
                    LifeChoiceRow(
                        icon = Icons.Rounded.DesignServices,
                        title = stringResource(R.string.settings_color_spec),
                        items = specs.map { it.name },
                        selectedIndex = specs.indexOf(colorSpec).coerceAtLeast(0),
                        onSelect = { actions.onSetColorSpec(specs[it].name) },
                    )
                }
            }
            item(key = "badge") {
                LifeToggleRow(
                    icon = Icons.Rounded.Pin,
                    title = stringResource(R.string.settings_navigation_badge),
                    summary = stringResource(R.string.settings_navigation_badge_summary),
                    checked = uiState.enableNavigationBadge,
                    onCheckedChange = actions.onSetEnableNavigationBadge,
                )
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                item(key = "predictive_back") {
                    LifeToggleRow(
                        icon = Icons.Rounded.MenuOpen,
                        title = stringResource(R.string.settings_enable_predictive_back),
                        summary = stringResource(R.string.settings_enable_predictive_back_summary),
                        checked = uiState.enablePredictiveBack,
                        onCheckedChange = actions.onSetEnablePredictiveBack,
                    )
                }
            }
            item(key = "gestures") {
                Column(
                    modifier = Modifier.padding(horizontal = LifeSpace.gutter),
                    verticalArrangement = Arrangement.spacedBy(LifeSpace.sm),
                ) {
                    LifeToggleRow(
                        icon = Icons.Rounded.Swipe,
                        title = stringResource(R.string.settings_enable_swipe_dismiss),
                        checked = uiState.enableSwipeDismiss,
                        onCheckedChange = actions.onSetEnableSwipeDismiss,
                    )
                    LifeChoiceRow(
                        icon = Icons.Rounded.ViewCarousel,
                        title = stringResource(R.string.settings_pager_gesture_mode),
                        items = listOf(
                            stringResource(R.string.settings_pager_gesture_native),
                            stringResource(R.string.settings_pager_gesture_cross_axis),
                            stringResource(R.string.settings_pager_gesture_ios_like),
                        ),
                        selectedIndex = uiState.pagerInterceptionMode.coerceIn(0, 2),
                        onSelect = actions.onSetPagerInterceptionMode,
                    )
                }
            }
            item(key = "page_scale") {
                LifeSliderCard(
                    icon = Icons.Rounded.AspectRatio,
                    title = stringResource(R.string.settings_page_scale),
                    summary = stringResource(R.string.settings_page_scale_summary),
                    valueText = "${(uiState.pageScale * 100).toInt()}%",
                    value = uiState.pageScale,
                    range = 0.8f..1.1f,
                    steps = 0,
                    onValueChangeFinished = actions.onSetPageScale,
                )
            }
            item(key = "max_lines") {
                LifeSliderCard(
                    icon = Icons.Rounded.Description,
                    title = stringResource(R.string.settings_module_description_max_lines),
                    summary = stringResource(R.string.settings_module_description_max_lines_summary),
                    valueText = "${uiState.moduleDescriptionMaxLines} ${stringResource(R.string.unit_lines)}",
                    value = uiState.moduleDescriptionMaxLines.toFloat(),
                    range = 1f..5f,
                    steps = 3,
                    onValueChangeFinished = { actions.onSetModuleDescriptionMaxLines(it.roundToInt()) },
                )
            }
            item(key = "bottom") {
                Spacer(
                    Modifier.height(
                        LifeSpace.lg +
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                            WindowInsets.captionBar.asPaddingValues().calculateBottomPadding(),
                    ),
                )
            }
        }
    }
}
