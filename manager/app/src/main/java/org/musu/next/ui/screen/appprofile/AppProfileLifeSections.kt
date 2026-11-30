package org.musu.next.ui.screen.appprofile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.AppIconImage
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.profile.AppProfileConfig
import org.musu.next.ui.component.profile.RootProfileConfig
import org.musu.next.ui.component.profile.TemplateConfig
import org.musu.next.ui.screen.sulog.LifeMenuPanelLife
import org.musu.next.ui.screen.sulog.LifeMenuRowLife
import org.musu.next.ui.screen.superuser.GroupedApps
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

@Composable
internal fun ProfileConfigBody(
    state: AppProfileUiState,
    actions: AppProfileActions,
    isRootGranted: Boolean,
) {
    val profile = state.profile
    val initialRootMode = if (profile.rootUseDefault) {
        Mode.Default
    } else if (profile.rootTemplate != null) {
        Mode.Template
    } else {
        Mode.Custom
    }
    var rootMode by rememberSaveable(profile) { mutableStateOf(initialRootMode) }
    val nonRootMode = if (profile.nonRootUseDefault) Mode.Default else Mode.Custom
    val mode = if (isRootGranted) rootMode else nonRootMode

    LifeListItem(
        title = stringResource(R.string.profile),
        subtitle = mode.text,
        icon = Icons.Filled.AccountCircle,
        showChevron = false,
    )

    Crossfade(targetState = isRootGranted, label = "profileConfig") { current ->
        Column(modifier = Modifier.padding(bottom = LifeSpace.lg)) {
            if (current) {
                LifeProfileBox(
                    mode = mode,
                    hasTemplate = true,
                    onModeChange = { selected ->
                        // Template mode must not overwrite the profile here.
                        if (selected == Mode.Default || selected == Mode.Custom) {
                            actions.onProfileChange(
                                profile.copy(rootUseDefault = selected == Mode.Default, rootTemplate = null)
                            )
                        }
                        rootMode = selected
                    },
                )
                AnimatedVisibility(visible = mode == Mode.Template, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    TemplateConfig(
                        profile = profile,
                        onViewTemplate = actions.onViewTemplate,
                        onManageTemplate = actions.onManageTemplate,
                        onProfileChange = actions.onProfileChange,
                    )
                }
                AnimatedVisibility(visible = mode == Mode.Custom, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    RootProfileConfig(fixedName = true, enabled = mode == Mode.Custom, profile = profile, onProfileChange = actions.onProfileChange)
                }
            } else {
                LifeProfileBox(
                    mode = mode,
                    hasTemplate = false,
                    onModeChange = { actions.onProfileChange(profile.copy(nonRootUseDefault = it == Mode.Default)) },
                )
                AnimatedVisibility(visible = true, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                    AppProfileConfig(fixedName = true, profile = profile, enabled = mode == Mode.Custom, onProfileChange = actions.onProfileChange)
                }
            }
        }
    }
}

/** Segmented Default/Template/Custom control, rebuilt with Life tokens. */
@Composable
internal fun LifeProfileBox(
    mode: Mode,
    hasTemplate: Boolean,
    onModeChange: (Mode) -> Unit,
) {
    val palette = LocalLifePalette.current
    val options = listOf(Mode.Default, Mode.Template, Mode.Custom)
    val shape = RoundedCornerShape(LifeRadius.r8)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.sm)
            .border(LifeSpace.hairline, palette.outline, shape),
    ) {
        options.forEachIndexed { index, option ->
            val selected = mode == option
            val enabled = option != Mode.Template || hasTemplate
            val bg = if (selected) palette.primary else androidx.compose.ui.graphics.Color.Transparent
            val fg = if (selected) palette.onPrimary else if (enabled) palette.text else palette.textMuted
            val cellShape = when (index) {
                0 -> RoundedCornerShape(topStart = LifeRadius.r8, bottomStart = LifeRadius.r8)
                options.lastIndex -> RoundedCornerShape(topEnd = LifeRadius.r8, bottomEnd = LifeRadius.r8)
                else -> RoundedCornerShape(0.dp)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = LifeSpace.touchTarget)
                    .background(bg, cellShape)
                    .clickable(enabled = enabled) { if (enabled) onModeChange(option) }
                    .padding(LifeSpace.xs),
                contentAlignment = Alignment.Center,
            ) {
                LifeText(
                    text = option.text,
                    color = fg,
                    fontSize = LifeType.caption,
                    fontWeight = if (selected) LifeType.semiBold else LifeType.regular,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
internal fun AppActionsMenu(
    packageName: String,
    userId: Int,
    onLaunch: (String, Int) -> Unit,
    onForceStop: (String, Int) -> Unit,
    onRestart: (String, Int) -> Unit,
) {
    var showMenu by rememberSaveable { mutableStateOf(false) }
    val palette = LocalLifePalette.current
    Box {
        Box(
            modifier = Modifier
                .size(LifeSpace.touchTarget)
                .clickable { showMenu = !showMenu },
            contentAlignment = Alignment.Center,
        ) {
            LifeIcon(Icons.Filled.MoreVert, stringResource(R.string.settings), palette.text, Modifier.size(LifeSpace.xl))
        }
        if (showMenu) {
            androidx.compose.ui.window.Popup(
                onDismissRequest = { showMenu = false },
                alignment = Alignment.TopEnd,
            ) {
                LifeMenuPanelLife(
                    rows = listOf(
                        LifeMenuRowLife(stringResource(R.string.launch_app), false) { onLaunch(packageName, userId) },
                        LifeMenuRowLife(stringResource(R.string.force_stop_app), false) { onForceStop(packageName, userId) },
                        LifeMenuRowLife(stringResource(R.string.restart_app), false) { onRestart(packageName, userId) },
                    ),
                    onDismiss = { showMenu = false },
                )
            }
        }
    }
}

@Composable
internal fun AffectedAppsSection(group: GroupedApps) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = LifeSpace.gutter)) {
        LifeText(
            text = stringResource(R.string.app_profile_affects_following_apps),
            color = LocalLifePalette.current.textMuted,
            fontSize = LifeType.caption,
            fontWeight = LifeType.semiBold,
            maxLines = 1,
        )
        Spacer(Modifier.height(LifeSpace.sm))
        group.apps.forEach { app ->
            LifeListItem(
                title = app.label,
                subtitle = app.displayIdentifier,
                showChevron = false,
                trailing = {
                    AppIconImage(
                        packageInfo = app.packageInfo,
                        label = app.label,
                        modifier = Modifier.size(LifeSpace.xl),
                    )
                },
            )
        }
    }
}
