package org.musu.next.ui.screen.appprofile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.AppIconImage
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeSwitch
import org.musu.next.ui.component.life.LifeTag
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.ownerNameForUid

/** Life Design variant of [AppProfileScreenMaterial]. Mode box and menus live in Sections. */
@Composable
fun AppProfileScreenLife(
    state: AppProfileUiState,
    actions: AppProfileActions,
    snackBarHost: SnackbarHostState,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(R.string.profile),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                if (!state.isUidGroup) {
                    AppActionsMenu(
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
                .padding(bottom = LifeSpace.xxl),
        ) {
            ProfileHeader(state)
            ProfileModeSection(state = state, actions = actions)
            if (state.isUidGroup) {
                AffectedAppsSection(state.appGroup)
            }
        }
    }
}

@Composable
private fun ProfileHeader(state: AppProfileUiState) {
    val palette = LocalLifePalette.current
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(LifeSpace.gutter),
    ) {
        AppIconImage(
            packageInfo = primary.packageInfo,
            label = primary.label,
            modifier = Modifier.size(LifeSpace.touchTarget),
        )
        Spacer(Modifier.size(LifeSpace.md))
        Column(modifier = Modifier.weight(1f)) {
            LifeText(
                text = appLabel,
                color = palette.text,
                fontSize = LifeType.title,
                fontWeight = LifeType.semiBold,
                lineHeight = LifeType.titleLineHeight,
                maxLines = 1,
            )
            if (subtitle.isNotEmpty()) {
                Spacer(Modifier.height(LifeSpace.xs))
                LifeText(
                    text = subtitle,
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    fontFamily = LifeType.mono,
                    maxLines = 2,
                )
            }
        }
        Column {
            if (userId != 0) {
                LifeTag(text = "USER $userId", mono = true)
                Spacer(Modifier.height(LifeSpace.xs))
                LifeTag(text = "UID $appId", mono = true)
            } else {
                LifeTag(text = "UID $appUid", mono = true)
            }
        }
    }
}

@Composable
private fun ProfileModeSection(state: AppProfileUiState, actions: AppProfileActions) {
    val primary = state.appGroup.primary
    val profile = state.profile
    val isRootGranted = !primary.special && profile.allowSu

    if (!primary.special) {
        LifeListItem(
            title = stringResource(R.string.superuser),
            icon = Icons.Filled.Security,
            showChevron = false,
            trailing = {
                LifeSwitch(checked = isRootGranted, onCheckedChange = { actions.onProfileChange(profile.copy(allowSu = it)) })
            },
        )
    }
    ProfileConfigBody(state = state, actions = actions, isRootGranted = isRootGranted)
}
