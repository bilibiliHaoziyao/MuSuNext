package org.musu.next.ui.screen.appprofile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.SnackbarHostState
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
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiMenuPopup
import org.musu.next.ui.component.coui.CouiMenuItem
import org.musu.next.ui.component.coui.CouiSwitch
import org.musu.next.ui.component.coui.CouiTag
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.component.profile.AppProfileConfigCoui
import org.musu.next.ui.component.profile.RootProfileConfigCoui
import org.musu.next.ui.component.profile.TemplateConfigCoui
import org.musu.next.ui.screen.superuser.GroupedApps
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.util.ownerNameForUid

/** COUI variant of [AppProfileScreenMaterial]. Mode box and menus mirror the Life variant. */
@Composable
fun AppProfileScreenCoui(
    state: AppProfileUiState,
    actions: AppProfileActions,
    snackBarHost: SnackbarHostState,
) {
    Column(modifier = Modifier.fillMaxSize().background(LocalCouiPalette.current.background)) {
        CouiTopBar(
            title = stringResource(R.string.profile),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                if (!state.isUidGroup) {
                    AppActionsMenuCoui(
                        packageName = state.packageName,
                        userId = state.uid / 100000,
                        onLaunch = actions.onLaunchApp,
                        onForceStop = actions.onForceStopApp,
                        onRestart = actions.onRestartApp,
                    )
                }
            },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = CouiSpace.xl),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            ProfileHeaderCoui(state)
            ProfileModeSectionCoui(state = state, actions = actions)
            if (state.isUidGroup) {
                AffectedAppsSectionCoui(state.appGroup)
            }
        }
    }
}

@Composable
private fun ProfileHeaderCoui(state: AppProfileUiState) {
    val palette = LocalCouiPalette.current
    val primary = state.appGroup.primary
    val appLabel = if (state.isUidGroup) ownerNameForUid(primary.uid) else primary.label
    val appUid = state.uid
    val appId = appUid % 100000
    val userId = appUid / 100000
    val subtitle = when {
        primary.special -> state.packageName
        !state.isUidGroup -> {
            val pi = primary.packageInfo
            val code = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                pi.longVersionCode
            } else {
                @Suppress("DEPRECATION") pi.versionCode.toLong()
            }
            "${pi.versionName ?: ""} ($code) · ${state.packageName}"
        }

        state.sharedUserId.isNotEmpty() -> state.sharedUserId
        else -> ""
    }
    CouiCard(
        modifier = Modifier
            .padding(horizontal = CouiSpace.pageGutter)
            .padding(top = CouiSpace.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIconImage(
                packageInfo = primary.packageInfo,
                label = primary.label,
                modifier = Modifier.size(CouiSpace.touchTarget),
            )
            Spacer(Modifier.size(CouiSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                CouiText(
                    text = appLabel,
                    color = palette.textOnSurface,
                    fontSize = CouiType.title,
                    fontWeight = CouiType.medium,
                    lineHeight = CouiType.titleLineHeight,
                    maxLines = 1,
                )
                if (subtitle.isNotEmpty()) {
                    Spacer(Modifier.height(CouiSpace.xs))
                    CouiText(
                        text = subtitle,
                        color = palette.textMutedOnSurface,
                        fontSize = CouiType.caption,
                        lineHeight = CouiType.captionLineHeight,
                        maxLines = 2,
                    )
                }
            }
            Column {
                if (userId != 0) {
                    CouiTag(text = "USER $userId")
                    Spacer(Modifier.height(CouiSpace.xs))
                    CouiTag(text = "UID $appId")
                } else {
                    CouiTag(text = "UID $appUid")
                }
            }
        }
    }
}

@Composable
private fun ProfileModeSectionCoui(
    state: AppProfileUiState,
    actions: AppProfileActions,
) {
    val primary = state.appGroup.primary
    val profile = state.profile
    val isRootGranted = !primary.special && profile.allowSu

    CouiCard(modifier = Modifier.padding(horizontal = CouiSpace.pageGutter)) {
        if (!primary.special) {
            CouiListItem(
                title = stringResource(R.string.superuser),
                icon = Icons.Filled.Security,
                showChevron = false,
                trailing = {
                    CouiSwitch(
                        checked = isRootGranted,
                        onCheckedChange = { actions.onProfileChange(profile.copy(allowSu = it)) },
                    )
                },
                showDivider = true,
            )
        }
        CouiListItem(
            title = stringResource(R.string.profile),
            icon = Icons.Filled.AccountCircle,
            showChevron = false,
            showDivider = false,
        )
    }
    ProfileConfigBodyCoui(state = state, actions = actions, isRootGranted = isRootGranted)
}

@Composable
private fun ProfileConfigBodyCoui(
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

    CouiProfileBox(
        mode = mode,
        hasTemplate = true,
        onModeChange = { selected ->
            if (selected == Mode.Default || selected == Mode.Custom) {
                actions.onProfileChange(
                    profile.copy(rootUseDefault = selected == Mode.Default, rootTemplate = null)
                )
            }
            rootMode = selected
        },
    )
    Crossfade(targetState = isRootGranted, label = "couiProfileConfig") { current ->
        Column(modifier = Modifier.padding(bottom = CouiSpace.lg)) {
            if (current) {
                AnimatedVisibility(
                    visible = mode == Mode.Template,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    TemplateConfigCoui(
                        profile = profile,
                        onViewTemplate = actions.onViewTemplate,
                        onManageTemplate = actions.onManageTemplate,
                        onProfileChange = actions.onProfileChange,
                    )
                }
                AnimatedVisibility(
                    visible = mode == Mode.Custom,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    RootProfileConfigCoui(
                        enabled = mode == Mode.Custom,
                        profile = profile,
                        onProfileChange = actions.onProfileChange,
                    )
                }
            } else {
                AnimatedVisibility(
                    visible = true,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    AppProfileConfigCoui(
                        fixedName = true,
                        profile = profile,
                        enabled = mode == Mode.Custom,
                        onProfileChange = actions.onProfileChange,
                    )
                }
            }
        }
    }
}

@Composable
private fun CouiProfileBox(
    mode: Mode,
    hasTemplate: Boolean,
    onModeChange: (Mode) -> Unit,
) {
    val palette = LocalCouiPalette.current
    val options = listOf(Mode.Default, Mode.Template, Mode.Custom)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.sm),
        horizontalArrangement = Arrangement.spacedBy(CouiSpace.xs),
    ) {
        options.forEach { option ->
            val selected = mode == option
            val enabled = option != Mode.Template || hasTemplate
            val shape = RoundedCornerShape(CouiRadius.r8)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(if (selected) palette.primary else palette.surface, shape)
                    .couiPressable(
                        enabled = enabled,
                        onClick = { if (enabled) onModeChange(option) },
                        pressedColor = palette.cardPressed,
                        focusColor = palette.focus,
                        hoverColor = palette.hoverOverlay(),
                        shapeRadius = CouiRadius.r8,
                    )
                    .padding(CouiSpace.xs),
                contentAlignment = Alignment.Center,
            ) {
                CouiText(
                    text = option.text,
                    color = if (selected) palette.onPrimary else if (enabled) palette.text else palette.textTertiary,
                    fontSize = CouiType.body,
                    fontWeight = if (selected) CouiType.medium else CouiType.regular,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AppActionsMenuCoui(
    packageName: String,
    userId: Int,
    onLaunch: (String, Int) -> Unit,
    onForceStop: (String, Int) -> Unit,
    onRestart: (String, Int) -> Unit,
) {
    var showMenu by rememberSaveable { mutableStateOf(false) }
    val palette = LocalCouiPalette.current
    Box {
        Box(
            modifier = Modifier
                .size(CouiSpace.touchTarget)
                .couiPressable(
                    enabled = true,
                    onClick = { showMenu = !showMenu },
                    pressedColor = palette.cardPressed,
                    focusColor = palette.focus,
                    hoverColor = palette.hoverOverlay(),
                    shapeRadius = CouiRadius.r8,
                ),
            contentAlignment = Alignment.Center,
        ) {
            CouiIcon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = stringResource(R.string.settings),
                tint = palette.text,
                modifier = Modifier.size(CouiSpace.xl),
            )
        }
        CouiMenuPopup(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            CouiMenuItem(
                text = stringResource(R.string.launch_app),
                onClick = { onLaunch(packageName, userId); showMenu = false },
            )
            CouiMenuItem(
                text = stringResource(R.string.force_stop_app),
                onClick = { onForceStop(packageName, userId); showMenu = false },
            )
            CouiMenuItem(
                text = stringResource(R.string.restart_app),
                onClick = { onRestart(packageName, userId); showMenu = false },
            )
        }
    }
}

@Composable
private fun AffectedAppsSectionCoui(group: GroupedApps) {
    CouiCard(modifier = Modifier.padding(horizontal = CouiSpace.pageGutter)) {
        CouiText(
            text = stringResource(R.string.app_profile_affects_following_apps),
            color = LocalCouiPalette.current.textMutedOnSurface,
            fontSize = CouiType.body,
            fontWeight = CouiType.medium,
            maxLines = 1,
        )
        group.apps.forEach { app ->
            CouiListItem(
                title = app.label,
                subtitle = app.displayIdentifier,
                showChevron = false,
                trailing = {
                    AppIconImage(
                        packageInfo = app.packageInfo,
                        label = app.label,
                        modifier = Modifier.size(CouiSpace.xl),
                    )
                },
                showDivider = true,
            )
        }
    }
}
