package org.musu.next.ui.screen.superuser

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.data.model.AppInfo
import org.musu.next.ui.component.AppIconImage
import org.musu.next.ui.component.SearchStatus
import org.musu.next.ui.component.ScrollToTopOnChange
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiMenuPopup
import org.musu.next.ui.component.coui.CouiTag
import org.musu.next.ui.component.coui.CouiTextField
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTone
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.util.ownerNameForUid
import org.musu.next.ui.viewmodel.AppSortType

/**
 * COUI variant of [SuperUserPagerLife]. 状态读取 / actions 与 Life 版一致，仅换 COUI 视觉。
 */
@Composable
fun SuperUserPagerCoui(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
) {
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    var refreshTick by remember { mutableIntStateOf(0) }
    var localSearchText by remember { mutableStateOf(uiState.searchStatus.searchText) }
    var expandedSearchUids by remember { mutableStateOf(setOf<Int>()) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    val searching = uiState.searchStatus.shouldExpand()

    LaunchedEffect(uiState.searchStatus.searchText) {
        localSearchText = uiState.searchStatus.searchText
    }
    val latestGroupedApps = rememberUpdatedState(uiState.groupedApps)
    val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
    ScrollToTopOnChange(
        listState,
        uiState.sortConfig,
        uiState.showSystemApps,
        uiState.showOnlyPrimaryUserApps,
        refreshTick,
        isBusy = { latestRefreshing.value },
    ) { latestGroupedApps.value }

    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
            title = stringResource(R.string.superuser),
            navigationIcon = Icons.AutoMirrored.Rounded.Article,
            navigationIconContentDescription = stringResource(R.string.settings_sulog),
            onNavigationClick = actions.onOpenSulog,
            actions = {
                CouiIconAction(Icons.Rounded.Search, stringResource(R.string.sulog_filter_title)) {
                    actions.onSearchStatusChange(uiState.searchStatus.copy(current = SearchStatus.Status.EXPANDED))
                }
                CouiIconAction(Icons.AutoMirrored.Rounded.Sort, stringResource(R.string.menu_sort)) {
                    showSortMenu = !showSortMenu
                    showMoreMenu = false
                }
                CouiIconAction(Icons.Rounded.MoreVert, stringResource(R.string.settings)) {
                    showMoreMenu = !showMoreMenu
                    showSortMenu = false
                }
                CouiIconAction(Icons.Rounded.Refresh, stringResource(R.string.refresh_refresh)) {
                    actions.onRefresh()
                    refreshTick++
                }
            },
        )
        if (searching) {
            CouiTextField(
                value = localSearchText,
                onValueChange = { text ->
                    localSearchText = text
                    actions.onSearchTextChange(text)
                },
                modifier = Modifier.padding(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.sm),
                placeholder = stringResource(R.string.sulog_filter_title),
                singleLine = true,
            )
            Row(
                modifier = Modifier.padding(horizontal = CouiSpace.pageGutter),
                horizontalArrangement = Arrangement.End,
            ) {
                CouiButtonSmall(stringResource(R.string.sulog_clean_title)) {
                    localSearchText = ""
                    actions.onClearSearch()
                }
                Spacer(Modifier.width(CouiSpace.sm))
                CouiButtonSmall(stringResource(R.string.safety_view_full_log)) {
                    actions.onSearchStatusChange(uiState.searchStatus.copy(current = SearchStatus.Status.COLLAPSED))
                    actions.onClearSearch()
                }
            }
        }
        if (showSortMenu) {
            CouiSortMenu(uiState = uiState, actions = actions, onDismiss = { showSortMenu = false })
        }
        if (showMoreMenu) {
            CouiMoreMenu(uiState = uiState, actions = actions, onDismiss = { showMoreMenu = false })
        }

        val items = if (searching) uiState.searchResults else uiState.groupedApps
        LazyColumn(
            state = if (searching) searchListState else listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.sm),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.sm),
        ) {
            if (!searching && uiState.recentlyInstalledResults.isNotEmpty()) {
                item(key = "recent") {
                    uiState.recentlyInstalledResults.forEach { group ->
                        CouiGroupItem(
                            group = group,
                            selected = false,
                            onToggleExpand = {},
                            onClickPrimary = { actions.onOpenProfile(group) },
                        )
                    }
                }
            }
            itemsIndexed(items, key = { _, group -> group.uid }) { _, group ->
                val expanded = expandedSearchUids.contains(group.uid)
                CouiGroupItem(
                    group = group,
                    selected = expanded,
                    onToggleExpand = {
                        if (group.apps.size > 1) {
                            expandedSearchUids = if (expanded) expandedSearchUids - group.uid else expandedSearchUids + group.uid
                        }
                    },
                    onClickPrimary = { actions.onOpenProfile(group) },
                )
                if (expanded && group.apps.size > 1) {
                    group.apps.forEach { app ->
                        CouiSimpleAppItem(app = app) { actions.onOpenProfile(group) }
                    }
                }
            }
            item(key = "bottom") {
                Spacer(Modifier.height(bottomInnerPadding + CouiSpace.lg))
            }
        }
    }
}

@Composable
private fun CouiIconAction(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, onClick: () -> Unit) {
    val palette = LocalCouiPalette.current
    Box(
        modifier = Modifier
            .size(CouiSpace.touchTarget)
            .couiPressable(true, onClick, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r8, showFocusRing = false),
        contentAlignment = Alignment.Center,
    ) {
        CouiIcon(icon, description, palette.text, Modifier.size(24.dp))
    }
}

@Composable
private fun CouiButtonSmall(text: String, onClick: () -> Unit) {
    val palette = LocalCouiPalette.current
    Box(
        modifier = Modifier
            .heightIn(min = CouiSpace.touchTarget)
            .couiPressable(true, onClick, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r8),
        contentAlignment = Alignment.Center,
    ) {
        CouiText(text, palette.text, CouiType.body, modifier = Modifier.padding(horizontal = CouiSpace.sm))
    }
}

@Composable
private fun CouiSortMenu(uiState: SuperUserUiState, actions: SuperUserActions, onDismiss: () -> Unit) {
    val sortConfig = uiState.sortConfig
    val entries = listOf(
        AppSortType.NAME to R.string.sort_by_name,
        AppSortType.PACKAGE_NAME to R.string.sort_by_package_name,
        AppSortType.INSTALL_TIME to R.string.sort_by_install_time,
        AppSortType.UPDATE_TIME to R.string.sort_by_update_time,
    )
    CouiMenuPopup(expanded = true, onDismissRequest = onDismiss) {
        entries.forEach { (type, label) ->
            CouiMenuRow(stringResource(label), sortConfig.sortType == type) {
                actions.onUpdateSortConfig(sortConfig.withType(type)); onDismiss()
            }
        }
        CouiMenuRow(stringResource(R.string.sort_reverse), sortConfig.reversed) {
            actions.onUpdateSortConfig(sortConfig.toggleReversed()); onDismiss()
        }
    }
}

@Composable
private fun CouiMoreMenu(uiState: SuperUserUiState, actions: SuperUserActions, onDismiss: () -> Unit) {
    CouiMenuPopup(expanded = true, onDismissRequest = onDismiss) {
        CouiMenuRow(stringResource(R.string.show_system_apps), uiState.showSystemApps) {
            actions.onToggleShowSystemApps(); onDismiss()
        }
        if (uiState.userIds.size > 1) {
            CouiMenuRow(stringResource(R.string.show_only_primary_user_apps), uiState.showOnlyPrimaryUserApps) {
                actions.onToggleShowOnlyPrimaryUserApps(); onDismiss()
            }
        }
    }
}

@Composable
private fun CouiMenuRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = LocalCouiPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = CouiSpace.touchTarget)
            .couiPressable(true, onClick, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r4)
            .padding(horizontal = CouiSpace.lg, vertical = CouiSpace.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CouiText(label, palette.text, CouiType.content, modifier = Modifier.weight(1f), maxLines = 1)
        if (selected) CouiIcon(Icons.Rounded.Check, null, palette.primary, Modifier.size(20.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CouiGroupItem(
    group: GroupedApps,
    selected: Boolean,
    onToggleExpand: () -> Unit,
    onClickPrimary: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    val multi = group.apps.size > 1
    val title = if (multi) ownerNameForUid(group.uid) else group.primary.label
    val summary = if (multi) stringResource(R.string.group_contains_apps, group.apps.size) else group.primary.displayIdentifier
    val tags = buildList {
        if (group.anyAllowSu) add("ROOT" to CouiTone.Danger)
        if (group.shouldUmount) add("UMOUNT" to CouiTone.Warning)
        if (group.anyCustom) add("CUSTOM" to CouiTone.Success)
        val userId = group.uid / 100000
        if (userId != 0) add("USER $userId" to CouiTone.Neutral)
    }
    CouiCard(
        modifier = Modifier.padding(vertical = CouiSpace.xs),
        onClick = onClickPrimary,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIconImage(
                packageInfo = group.primary.packageInfo,
                label = group.primary.label,
                modifier = Modifier.size(48.dp),
            )
            Spacer(Modifier.width(CouiSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                CouiText(title, palette.text, CouiType.content, fontWeight = CouiType.medium, maxLines = 1)
                CouiText(summary, palette.textMuted, CouiType.caption, lineHeight = CouiType.captionLineHeight, maxLines = 1)
            }
            if (multi) {
                Spacer(Modifier.width(CouiSpace.sm))
                Box(
                    modifier = Modifier
                        .size(CouiSpace.touchTarget)
                        .couiPressable(true, onToggleExpand, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r8),
                    contentAlignment = Alignment.Center,
                ) {
                    CouiIcon(
                        if (selected) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        null,
                        palette.textMuted,
                        Modifier.size(24.dp),
                    )
                }
            }
        }
        if (tags.isNotEmpty()) {
            Spacer(Modifier.height(CouiSpace.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
                tags.forEach { (label, tone) -> CouiTag(text = label, tone = tone) }
            }
        }
    }
}

@Composable
private fun CouiSimpleAppItem(app: AppInfo, onClick: () -> Unit) {
    val palette = LocalCouiPalette.current
    CouiCard(modifier = Modifier.padding(horizontal = CouiSpace.md, vertical = CouiSpace.xs), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIconImage(
                packageInfo = app.packageInfo,
                label = app.label,
                modifier = Modifier.size(40.dp),
            )
            Spacer(Modifier.width(CouiSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                CouiText(app.label, palette.text, CouiType.caption, maxLines = 1)
                CouiText(app.displayIdentifier, palette.textMuted, CouiType.caption, maxLines = 1)
            }
        }
    }
}
