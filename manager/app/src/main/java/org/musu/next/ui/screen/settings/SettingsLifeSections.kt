package org.musu.next.ui.screen.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.SystemUpdateAlt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.UiMode
import org.musu.next.ui.component.KsuIsValid
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeSwitch
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** KsuIsValid-guarded update switches. */
@Composable
internal fun UpdateSection(uiState: SettingsUiState, actions: SettingsScreenActions) {
    KsuIsValid {
        Column {
            LifeToggleItem(
                icon = Icons.Filled.SystemUpdate,
                title = stringResource(R.string.settings_check_update),
                subtitle = stringResource(R.string.settings_check_update_summary),
                checked = uiState.checkUpdate,
                onCheckedChange = actions.onSetCheckUpdate,
            )
            LifeToggleItem(
                icon = Icons.Filled.SystemUpdateAlt,
                title = stringResource(R.string.settings_module_check_update),
                subtitle = stringResource(R.string.settings_check_update_summary),
                checked = uiState.checkModuleUpdate,
                onCheckedChange = actions.onSetCheckModuleUpdate,
            )
        }
    }
}

/** UI mode selector + theme entry. The four-mode selector mirrors the SegmentedDropdownItem logic. */
@Composable
internal fun AppearanceSection(uiState: SettingsUiState, actions: SettingsScreenActions) {
    val items = listOf(
        stringResource(R.string.settings_ui_mode_miuix),
        stringResource(R.string.settings_ui_mode_material),
        stringResource(R.string.settings_ui_mode_life_design),
        stringResource(R.string.settings_ui_mode_coui),
    )
    val selectedIndex = UiMode.entries.indexOfFirst { it.value == uiState.uiMode }.coerceAtLeast(0)
    val currentSummary = when (UiMode.entries.getOrNull(selectedIndex)) {
        UiMode.Life -> stringResource(R.string.settings_ui_mode_life_design_summary)
        UiMode.Coui -> stringResource(R.string.settings_ui_mode_coui_summary)
        else -> stringResource(R.string.settings_ui_mode_summary)
    }

    LifeModeSelector(
        icon = Icons.Filled.DisplaySettings,
        title = stringResource(R.string.settings_ui_mode),
        subtitle = stringResource(R.string.settings_ui_mode_summary),
        items = items,
        selectedIndex = selectedIndex,
        onItemSelected = actions.onSetUiModeIndex,
        selectedSummary = currentSummary,
    )
    LifeNavItem(
        icon = Icons.Filled.Palette,
        title = stringResource(R.string.settings_theme),
        subtitle = stringResource(R.string.settings_theme_summary),
        onClick = actions.onOpenTheme,
    )
    LifeNavItem(
        icon = Icons.Filled.Description,
        title = stringResource(R.string.settings_manager_title),
        subtitle = stringResource(R.string.settings_manager_title_summary),
        onClick = actions.onOpenManagerTitleDialog,
    )
}

@Composable
internal fun ProfileTemplateSection(actions: SettingsScreenActions) {
    val profileTemplate = stringResource(R.string.settings_profile_template)
    LifeNavItem(
        icon = Icons.Filled.Description,
        title = profileTemplate,
        subtitle = stringResource(R.string.settings_profile_template_summary),
        onClick = actions.onOpenProfileTemplate,
    )
}

@Composable
internal fun UninstallSection(enabled: Boolean, onClick: () -> Unit) {
    LifeNavItem(
        icon = Icons.Filled.Delete,
        title = stringResource(R.string.settings_uninstall),
        onClick = onClick,
        enabled = enabled,
    )
}

@Composable
internal fun AboutSection(onSendLog: () -> Unit, onOpenAbout: () -> Unit) {
    Column {
        LifeNavItem(
            icon = Icons.Filled.BugReport,
            title = stringResource(R.string.send_log),
            onClick = onSendLog,
        )
        LifeNavItem(
            icon = Icons.Filled.Info,
            title = stringResource(R.string.about),
            onClick = onOpenAbout,
        )
    }
}

/** Generic toggle row: title/subtitle on the left, LifeSwitch on the trailing edge. */
@Composable
internal fun LifeToggleItem(
    icon: ImageVector?,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    LifeListItem(
        title = title,
        subtitle = subtitle,
        icon = icon,
        enabled = enabled,
        trailing = {
            LifeSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
            )
        },
    )
}

@Composable
internal fun LifeNavItem(
    icon: ImageVector?,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    LifeListItem(
        title = title,
        subtitle = subtitle,
        icon = icon,
        onClick = onClick,
        enabled = enabled,
        showChevron = true,
    )
}

/**
 * Life three-state selector built from Foundation + tokens (no dropdown component in the Life kit).
 * Selected item uses primary fill; unselected uses surfaceAlt + outline; pressed flashes surface.
 */
@Composable
internal fun LifeModeSelector(
    icon: ImageVector,
    title: String,
    subtitle: String,
    items: List<String>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    selectedSummary: String? = null,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r8)
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = LifeSpace.sm)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeIcon(icon, null, palette.textMuted, Modifier.size(24.dp))
            Spacer(Modifier.width(LifeSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                LifeText(title, palette.text, LifeType.body, fontWeight = LifeType.regular)
                LifeText(subtitle, palette.textMuted, LifeType.caption, lineHeight = LifeType.captionLineHeight)
            }
        }
        Spacer(Modifier.height(LifeSpace.md))
        Row(horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm)) {
            items.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val background = when {
                    selected -> palette.primary
                    pressed -> palette.surface
                    else -> palette.surfaceAlt
                }
                val foreground = if (selected) palette.onPrimary else palette.text
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = LifeSpace.touchTarget)
                        .background(background, shape)
                        .border(LifeSpace.hairline, if (selected) palette.primary else palette.outline, shape)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onItemSelected(index) },
                        )
                        .padding(horizontal = LifeSpace.xs, vertical = LifeSpace.sm),
                    contentAlignment = Alignment.Center,
                ) {
                    LifeText(
                        text = label,
                        color = foreground,
                        fontSize = LifeType.caption,
                        fontWeight = if (selected) LifeType.semiBold else LifeType.regular,
                        maxLines = 1,
                    )
                }
            }
        }
        if (selectedSummary != null) {
            LifeText(
                text = selectedSummary,
                color = palette.textMuted,
                fontSize = LifeType.meta,
                lineHeight = LifeType.metaLineHeight,
                modifier = Modifier.padding(top = LifeSpace.sm),
                maxLines = 2,
            )
        }
    }
}
