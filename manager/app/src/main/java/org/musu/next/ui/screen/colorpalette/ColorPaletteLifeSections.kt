package org.musu.next.ui.screen.colorpalette

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness1
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.materialkolor.PaletteStyle
import kotlin.math.roundToInt
import com.materialkolor.dynamiccolor.ColorSpec
import org.musu.next.R
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeSwitch
import org.musu.next.ui.component.life.LifeTag
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTone
import org.musu.next.ui.theme.ColorMode
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.theme.keyColorOptions

/** Static Life preview: no picked colors are applied (spec §5.4), only Life tokens. */
@Composable
internal fun LifeThemePreviewCard(
    keyColor: Int,
    mode: ColorMode,
    isDark: Boolean,
    isAmoled: Boolean,
    paletteStyle: PaletteStyle,
    colorSpec: ColorSpec.SpecVersion,
) {
    val palette = LocalLifePalette.current
    val modeLabel = when (mode) {
        ColorMode.SYSTEM -> stringResource(R.string.settings_theme_mode_system)
        ColorMode.LIGHT -> stringResource(R.string.settings_theme_mode_light)
        ColorMode.DARK, ColorMode.DARK_AMOLED -> stringResource(R.string.settings_theme_mode_dark)
        else -> stringResource(R.string.settings_theme_mode_system)
    }
    LifeCard(modifier = Modifier.padding(horizontal = LifeSpace.gutter)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeText(
                text = stringResource(R.string.app_name),
                color = palette.text,
                fontSize = LifeType.title,
                fontWeight = LifeType.semiBold,
                lineHeight = LifeType.titleLineHeight,
                modifier = Modifier.weight(1f),
            )
            LifeTag(text = colorLabel(keyColor), mono = true)
        }
        Spacer(Modifier.height(LifeSpace.sm))
        Row {
            LifeTag(
                text = if (isAmoled) "$modeLabel AMOLED" else if (isDark) modeLabel else modeLabel,
                tone = if (isDark) LifeTone.Info else LifeTone.Neutral,
            )
            Spacer(Modifier.width(LifeSpace.sm))
            LifeTag(text = paletteStyle.name, mono = true)
            Spacer(Modifier.width(LifeSpace.sm))
            LifeTag(text = colorSpec.name, mono = true)
        }
        Spacer(Modifier.height(LifeSpace.md))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surfaceAlt, RoundedCornerShape(LifeRadius.r8))
                .padding(LifeSpace.sm),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(LifeSpace.sm),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(LifeSpace.xl)
                    .background(palette.surface, RoundedCornerShape(LifeRadius.r4)),
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(LifeSpace.xxxl)
                    .background(palette.surface, RoundedCornerShape(LifeRadius.r4)),
            )
        }
    }
}

/** Swatches store the picked value through [onSetKeyColor]; Life colors never change. */
@Composable
internal fun LifeKeyColorRow(
    currentKeyColor: Int,
    onSetKeyColor: (Int) -> Unit,
) {
    LazyRow(
        modifier = Modifier.padding(horizontal = LifeSpace.gutter),
    ) {
        item {
            LifeKeyColorButton(
                label = "AUTO",
                selected = currentKeyColor == 0,
                onClick = { onSetKeyColor(0) },
            )
        }
        items(keyColorOptions) { color ->
            LifeKeyColorButton(
                label = colorLabel(color),
                selected = currentKeyColor == color,
                onClick = { onSetKeyColor(color) },
            )
        }
    }
}

@Composable
private fun LifeKeyColorButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r12)
    Box(
        modifier = Modifier
            .size(width = LifeSpace.xxxxl, height = LifeSpace.xxxl)
            .padding(end = LifeSpace.sm)
            .background(if (selected) palette.surfaceAlt else palette.surface, shape)
            .border(LifeSpace.hairline, if (selected) palette.primary else palette.outline, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LifeText(
            text = label,
            color = if (selected) palette.primary else palette.textMuted,
            fontSize = LifeType.meta,
            fontFamily = LifeType.mono,
            maxLines = 1,
        )
    }
}

@Composable
internal fun LifeColorModeRow(
    current: ColorMode,
    onSetColorMode: (ColorMode) -> Unit,
) {
    val palette = LocalLifePalette.current
    val options = listOf(
        ColorMode.SYSTEM to stringResource(R.string.settings_theme_mode_system),
        ColorMode.LIGHT to stringResource(R.string.settings_theme_mode_light),
        ColorMode.DARK to stringResource(R.string.settings_theme_mode_dark),
        ColorMode.DARK_AMOLED to stringResource(R.string.settings_theme_mode_dark),
    )
    Row(
        modifier = Modifier.padding(horizontal = LifeSpace.gutter),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(LifeSpace.sm),
    ) {
        options.forEach { (mode, label) ->
            val selected = current == mode
            val shape = RoundedCornerShape(LifeRadius.r8)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = LifeSpace.touchTarget)
                    .background(if (selected) palette.primary else palette.surfaceAlt, shape)
                    .border(LifeSpace.hairline, if (selected) palette.primary else palette.outline, shape)
                    .clickable { onSetColorMode(mode) }
                    .padding(LifeSpace.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(LifeSpace.xs),
            ) {
                LifeIcon(
                    when (mode) {
                        ColorMode.SYSTEM -> Icons.Filled.Brightness4
                        ColorMode.LIGHT -> Icons.Filled.Brightness7
                        ColorMode.DARK -> Icons.Filled.Brightness3
                        else -> Icons.Filled.Brightness1
                    },
                    label,
                    if (selected) palette.onPrimary else palette.textMuted,
                    Modifier.size(LifeSpace.xl),
                )
                LifeText(
                    text = if (mode == ColorMode.DARK_AMOLED) "AMOLED" else label,
                    color = if (selected) palette.onPrimary else palette.textMuted,
                    fontSize = LifeType.meta,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun LifeChoiceRow(
    icon: ImageVector,
    title: String,
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    LifeListItem(
        title = title,
        icon = icon,
        value = items.getOrNull(selectedIndex),
        onClick = { expanded = !expanded },
        showChevron = true,
    )
    if (expanded) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocalLifePalette.current.surfaceAlt, RoundedCornerShape(LifeRadius.r12))
                .padding(LifeSpace.xs),
        ) {
            items.forEachIndexed { index, label ->
                LifeOptionRow(
                    label = label,
                    selected = index == selectedIndex,
                    onClick = {
                        onSelect(index)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
internal fun LifeToggleRow(
    icon: ImageVector,
    title: String,
    summary: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    LifeListItem(
        title = title,
        subtitle = summary,
        icon = icon,
        trailing = {
            LifeSwitch(checked = checked, onCheckedChange = onCheckedChange)
        },
    )
}

private fun colorLabel(color: Int): String = Integer.toHexString(color).uppercase().takeLast(6)
