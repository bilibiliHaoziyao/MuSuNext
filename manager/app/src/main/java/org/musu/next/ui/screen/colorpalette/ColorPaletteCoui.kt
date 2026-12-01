package org.musu.next.ui.screen.colorpalette

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Brightness1
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiSingleSelectDialog
import org.musu.next.ui.component.coui.CouiSwitch
import org.musu.next.ui.component.coui.CouiTag
import org.musu.next.ui.component.coui.CouiTone
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.theme.ColorMode
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.theme.keyColorOptions
import kotlin.math.roundToInt

/**
 * COUI 主题/颜色设置页。所有 setter 与选项与 Life 版一一对应；选中的 key color 正常写入设置，
 * 但 COUI 页面自身始终只使用 CouiTokens 的色阶，不把用户选色涂抹到 COUI 表面。
 */
@Composable
fun ColorPaletteScreenCoui(
    state: ColorPaletteUiState,
    actions: ColorPaletteScreenActions,
) {
    val palette = LocalCouiPalette.current
    val uiState = state.uiState
    val currentColorMode = state.currentColorMode
    val colorStyle = state.currentPaletteStyle
    val colorSpec = state.currentColorSpec
    val isDark = currentColorMode.isDark || currentColorMode.isSystem && isSystemInDarkTheme()
    val isAmoled = currentColorMode.isAmoled
    var activeDialog by remember { mutableIntStateOf(-1) }
    val gestureLabels = pagerGestureLabels()

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        CouiTopBar(
            title = stringResource(R.string.settings_theme),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            item(key = "preview") {
                CouiThemePreviewCard(
                    keyColor = uiState.keyColor,
                    mode = currentColorMode,
                    isDark = isDark,
                    isAmoled = isAmoled,
                    paletteStyle = colorStyle,
                    colorSpec = colorSpec,
                )
            }
            item(key = "key_colors") {
                CouiKeyColorRow(
                    currentKeyColor = uiState.keyColor,
                    onSetKeyColor = actions.onSetKeyColor,
                )
            }
            item(key = "color_mode") {
                CouiColorModeRow(current = currentColorMode, onSetColorMode = actions.onSetColorMode)
            }
            item(key = "palette_options") {
                CouiCard {
                    CouiChoiceItem(
                        icon = Icons.Rounded.Style,
                        title = stringResource(R.string.settings_color_style),
                        value = colorStyle.name,
                        showDivider = true,
                        onClick = { activeDialog = 0 },
                    )
                    CouiChoiceItem(
                        icon = Icons.Rounded.DesignServices,
                        title = stringResource(R.string.settings_color_spec),
                        value = colorSpec.name,
                        showDivider = false,
                        onClick = { activeDialog = 1 },
                    )
                }
            }
            item(key = "badge") {
                CouiCard {
                    CouiToggleItem(
                        icon = Icons.Rounded.Pin,
                        title = stringResource(R.string.settings_navigation_badge),
                        subtitle = stringResource(R.string.settings_navigation_badge_summary),
                        checked = uiState.enableNavigationBadge,
                        onCheckedChange = actions.onSetEnableNavigationBadge,
                        showDivider = false,
                    )
                }
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                item(key = "predictive_back") {
                    CouiCard {
                        CouiToggleItem(
                            icon = Icons.Rounded.MenuOpen,
                            title = stringResource(R.string.settings_enable_predictive_back),
                            subtitle = stringResource(R.string.settings_enable_predictive_back_summary),
                            checked = uiState.enablePredictiveBack,
                            onCheckedChange = actions.onSetEnablePredictiveBack,
                            showDivider = false,
                        )
                    }
                }
            }
            item(key = "gestures") {
                CouiCard {
                    CouiToggleItem(
                        icon = Icons.Rounded.Swipe,
                        title = stringResource(R.string.settings_enable_swipe_dismiss),
                        checked = uiState.enableSwipeDismiss,
                        onCheckedChange = actions.onSetEnableSwipeDismiss,
                        showDivider = true,
                    )
                    CouiChoiceItem(
                        icon = Icons.Rounded.ViewCarousel,
                        title = stringResource(R.string.settings_pager_gesture_mode),
                        value = gestureLabels[uiState.pagerInterceptionMode.coerceIn(0, 2)],
                        showDivider = false,
                        onClick = { activeDialog = 2 },
                    )
                }
            }
            item(key = "page_scale") {
                CouiSliderCard(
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
                CouiSliderCard(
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
                Spacer(Modifier.height(CouiSpace.xl))
            }
        }
    }

    val styles = PaletteStyle.entries
    CouiSingleSelectDialog(
        visible = activeDialog == 0,
        title = stringResource(R.string.settings_color_style),
        items = styles.indices.toList(),
        selectedItem = styles.indexOf(colorStyle).takeIf { it >= 0 },
        itemTitle = { styles[it].name },
        onConfirm = {
            actions.onSetColorStyle(styles[it].name)
            activeDialog = -1
        },
        onDismiss = { activeDialog = -1 },
    )
    val specs = ColorSpec.SpecVersion.entries
    CouiSingleSelectDialog(
        visible = activeDialog == 1,
        title = stringResource(R.string.settings_color_spec),
        items = specs.indices.toList(),
        selectedItem = specs.indexOf(colorSpec).takeIf { it >= 0 },
        itemTitle = { specs[it].name },
        onConfirm = {
            actions.onSetColorSpec(specs[it].name)
            activeDialog = -1
        },
        onDismiss = { activeDialog = -1 },
    )
    CouiSingleSelectDialog(
        visible = activeDialog == 2,
        title = stringResource(R.string.settings_pager_gesture_mode),
        items = listOf(0, 1, 2),
        selectedItem = uiState.pagerInterceptionMode.coerceIn(0, 2),
        itemTitle = { gestureLabels[it] },
        onConfirm = {
            actions.onSetPagerInterceptionMode(it)
            activeDialog = -1
        },
        onDismiss = { activeDialog = -1 },
    )
}

@Composable
private fun CouiThemePreviewCard(
    keyColor: Int,
    mode: ColorMode,
    isDark: Boolean,
    isAmoled: Boolean,
    paletteStyle: PaletteStyle,
    colorSpec: ColorSpec.SpecVersion,
) {
    val palette = LocalCouiPalette.current
    CouiCard(modifier = Modifier.padding(horizontal = CouiSpace.pageGutter)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CouiText(
                text = stringResource(R.string.app_name),
                color = palette.textOnSurface,
                fontSize = CouiType.title,
                fontWeight = CouiType.medium,
                lineHeight = CouiType.titleLineHeight,
                modifier = Modifier.weight(1f),
            )
            CouiTag(text = colorLabel(keyColor))
        }
        Spacer(Modifier.height(CouiSpace.sm))
        Row {
            val modeLabel = themeModeLabel(mode)
            CouiTag(
                text = if (isAmoled) "$modeLabel AMOLED" else modeLabel,
                tone = if (isDark) CouiTone.Info else CouiTone.Neutral,
            )
            Spacer(Modifier.width(CouiSpace.sm))
            CouiTag(text = paletteStyle.name)
            Spacer(Modifier.width(CouiSpace.sm))
            CouiTag(text = colorSpec.name)
        }
        Spacer(Modifier.height(CouiSpace.md))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.background, RoundedCornerShape(CouiRadius.r8))
                .padding(CouiSpace.sm),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.sm),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(CouiSpace.xl)
                    .background(palette.surface, RoundedCornerShape(CouiRadius.r4)),
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(CouiSpace.touchTarget)
                    .background(palette.surface, RoundedCornerShape(CouiRadius.r4)),
            )
        }
    }
}

@Composable
private fun CouiKeyColorRow(
    currentKeyColor: Int,
    onSetKeyColor: (Int) -> Unit,
) {
    LazyRow(
        modifier = Modifier.padding(horizontal = CouiSpace.pageGutter),
        horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm),
    ) {
        item {
            CouiKeyColorButton(
                label = "AUTO",
                selected = currentKeyColor == 0,
                onClick = { onSetKeyColor(0) },
            )
        }
        items(keyColorOptions) { color ->
            CouiKeyColorButton(
                label = colorLabel(color),
                selected = currentKeyColor == color,
                onClick = { onSetKeyColor(color) },
            )
        }
    }
}

@Composable
private fun CouiKeyColorButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    val shape = RoundedCornerShape(CouiRadius.r12)
    Box(
        modifier = Modifier
            .size(width = CouiSpace.touchTarget + CouiSpace.xl, height = CouiSpace.touchTarget)
            .background(if (selected) palette.bar else palette.surface, shape)
            .border(CouiSpace.hairline, if (selected) palette.primary else palette.dividerOnSurface, shape)
            .couiPressable(
                enabled = true,
                onClick = onClick,
                pressedColor = palette.cardPressed,
                focusColor = palette.focus,
                hoverColor = palette.hoverOverlay(),
                shapeRadius = CouiRadius.r12,
            ),
        contentAlignment = Alignment.Center,
    ) {
        CouiText(
            text = label,
            color = if (selected) palette.primary else palette.textMuted,
            fontSize = CouiType.body,
            maxLines = 1,
        )
    }
}

@Composable
private fun CouiColorModeRow(
    current: ColorMode,
    onSetColorMode: (ColorMode) -> Unit,
) {
    val palette = LocalCouiPalette.current
    val options = listOf(
        ColorMode.SYSTEM to Icons.Filled.Brightness4,
        ColorMode.LIGHT to Icons.Filled.Brightness7,
        ColorMode.DARK to Icons.Filled.Brightness3,
        ColorMode.DARK_AMOLED to Icons.Filled.Brightness1,
    )
    Row(
        modifier = Modifier.padding(horizontal = CouiSpace.pageGutter),
        horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm),
    ) {
        options.forEach { (mode, icon) ->
            val selected = current == mode
            val shape = RoundedCornerShape(CouiRadius.r8)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = CouiSpace.touchTarget)
                    .background(if (selected) palette.primary else palette.surface, shape)
                    .border(CouiSpace.hairline, if (selected) palette.primary else palette.dividerOnSurface, shape)
                    .couiPressable(
                        enabled = true,
                        onClick = { onSetColorMode(mode) },
                        pressedColor = palette.cardPressed,
                        focusColor = palette.focus,
                        hoverColor = palette.hoverOverlay(),
                        shapeRadius = CouiRadius.r8,
                    )
                    .padding(CouiSpace.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(CouiSpace.xs),
            ) {
                CouiText(
                    text = if (mode == ColorMode.DARK_AMOLED) "AMOLED" else themeModeLabel(mode),
                    color = if (selected) palette.onPrimary else palette.textMuted,
                    fontSize = CouiType.caption,
                    maxLines = 1,
                )
                CouiIcon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) palette.onPrimary else palette.textMuted,
                    modifier = Modifier.size(CouiSpace.xl),
                )
            }
        }
    }
}

@Composable
private fun CouiChoiceItem(
    icon: ImageVector,
    title: String,
    value: String,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    CouiListItem(
        title = title,
        value = value,
        icon = icon,
        onClick = onClick,
        showChevron = true,
        showDivider = showDivider,
    )
}

@Composable
private fun CouiToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean,
) {
    CouiListItem(
        title = title,
        subtitle = subtitle,
        icon = icon,
        trailing = { CouiSwitch(checked = checked, onCheckedChange = onCheckedChange) },
        showDivider = showDivider,
    )
}

@Composable
private fun CouiSliderCard(
    icon: ImageVector,
    title: String,
    summary: String?,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChangeFinished: (Float) -> Unit,
) {
    val palette = LocalCouiPalette.current
    var current by remember { mutableFloatStateOf(value) }
    LaunchedEffect(value) { current = value }
    val fraction = ((current - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    val commit = { x: Float, width: Int ->
        if (width > 0) {
            val raw = range.start + (x / width) * (range.endInclusive - range.start)
            val next = if (steps > 0) {
                val step = (range.endInclusive - range.start) / steps
                (range.start + ((raw - range.start) / step).roundToInt() * step).coerceIn(range)
            } else {
                raw.coerceIn(range)
            }
            current = next
            onValueChangeFinished(next)
        }
    }
    CouiCard(modifier = Modifier.padding(horizontal = CouiSpace.pageGutter)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CouiIcon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.textMuted,
                modifier = Modifier.size(CouiSpace.xl),
            )
            Spacer(Modifier.width(CouiSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                CouiText(
                    text = title,
                    color = palette.textOnSurface,
                    fontSize = CouiType.body,
                    lineHeight = CouiType.bodyLineHeight,
                )
                if (summary != null) {
                    CouiText(
                        text = summary,
                        color = palette.textMutedOnSurface,
                        fontSize = CouiType.caption,
                        lineHeight = CouiType.captionLineHeight,
                        maxLines = 2,
                    )
                }
            }
            CouiText(
                text = valueText,
                color = palette.textMutedOnSurface,
                fontSize = CouiType.caption,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(CouiSpace.md))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(CouiSpace.touchTarget)
                .pointerInput(Unit) {
                    detectTapGestures { offset -> commit(offset.x, size.width) }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, _ -> commit(change.position.x, size.width) },
                        onDragEnd = { onValueChangeFinished(current) },
                    )
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(CouiSpace.xs)
                    .background(palette.dividerOnSurface, RoundedCornerShape(CouiRadius.r4)),
            )
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(CouiSpace.xs)
                    .background(palette.primary, RoundedCornerShape(CouiRadius.r4)),
            )
            Box(
                Modifier
                    .offset(x = (maxWidth - CouiSpace.lg) * fraction)
                    .size(CouiSpace.lg)
                    .background(palette.primary, RoundedCornerShape(CouiRadius.r4)),
            )
        }
    }
}

@Composable
private fun themeModeLabel(mode: ColorMode): String = when (mode) {
    ColorMode.SYSTEM, ColorMode.MONET_SYSTEM -> stringResource(R.string.settings_theme_mode_system)
    ColorMode.LIGHT, ColorMode.MONET_LIGHT -> stringResource(R.string.settings_theme_mode_light)
    else -> stringResource(R.string.settings_theme_mode_dark)
}

@Composable
private fun pagerGestureLabels(): List<String> = listOf(
    stringResource(R.string.settings_pager_gesture_native),
    stringResource(R.string.settings_pager_gesture_cross_axis),
    stringResource(R.string.settings_pager_gesture_ios_like),
)

private fun colorLabel(color: Int): String = Integer.toHexString(color).uppercase().takeLast(6)
