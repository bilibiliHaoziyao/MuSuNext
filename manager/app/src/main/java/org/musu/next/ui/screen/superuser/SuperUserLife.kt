package org.musu.next.ui.screen.superuser

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.text.KeyboardOptions as FoundationKeyboardOptions
import androidx.compose.ui.unit.Dp
import org.musu.next.R
import org.musu.next.ui.component.SearchStatus
import org.musu.next.ui.component.ScrollToTopOnChange
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.viewmodel.AppSortType

/** Life Design variant of [SuperUserPagerMaterial]; every state read and action is preserved. */
@Composable
fun SuperUserPagerLife(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
) {
    val palette = LocalLifePalette.current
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
        LifeTopBar(
            title = stringResource(R.string.superuser),
            navigationIcon = Icons.AutoMirrored.Rounded.Article,
            navigationIconContentDescription = stringResource(R.string.settings_sulog),
            onNavigationClick = actions.onOpenSulog,
            actions = {
                LifeIconAction(Icons.Rounded.Search, stringResource(R.string.sulog_filter_title)) {
                    actions.onSearchStatusChange(uiState.searchStatus.copy(current = SearchStatus.Status.EXPANDED))
                }
                LifeIconAction(Icons.AutoMirrored.Rounded.Sort, stringResource(R.string.menu_sort)) {
                    showSortMenu = !showSortMenu
                    showMoreMenu = false
                }
                LifeIconAction(Icons.Rounded.MoreVert, stringResource(R.string.settings)) {
                    showMoreMenu = !showMoreMenu
                    showSortMenu = false
                }
                LifeIconAction(Icons.Rounded.Refresh, stringResource(R.string.refresh_refresh)) {
                    actions.onRefresh()
                    refreshTick++
                }
            },
        )
        if (searching) {
            LifeSearchField(
                value = localSearchText,
                onValueChange = { text ->
                    localSearchText = text
                    actions.onSearchTextChange(text)
                },
                onClear = {
                    localSearchText = ""
                    actions.onClearSearch()
                },
                onClose = {
                    actions.onSearchStatusChange(uiState.searchStatus.copy(current = SearchStatus.Status.COLLAPSED))
                    actions.onClearSearch()
                },
            )
        }
        if (showSortMenu) {
            SortMenuLife(uiState = uiState, actions = actions, onDismiss = { showSortMenu = false })
        }
        if (showMoreMenu) {
            MoreMenuLife(uiState = uiState, actions = actions, onDismiss = { showMoreMenu = false })
        }

        val items = if (searching) uiState.searchResults else uiState.groupedApps
        LazyColumn(
            state = if (searching) searchListState else listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = LifeSpace.gutter,
                vertical = LifeSpace.sm,
            ),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.sm),
        ) {
            if (!searching && uiState.recentlyInstalledResults.isNotEmpty()) {
                item(key = "recent") {
                    val recent = uiState.recentlyInstalledResults
                    repeat(recent.size) { index ->
                        LifeGroupItem(
                            group = recent[index],
                            selected = false,
                            onToggleExpand = {},
                            onClickPrimary = {
                                actions.onOpenProfile(recent[index])
                            },
                        )
                    }
                }
            }
            itemsIndexed(items, key = { _, group -> group.uid }) { index, group ->
                val expanded = expandedSearchUids.contains(group.uid)
                LifeGroupItem(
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
                        LifeSimpleAppItem(app = app) { actions.onOpenProfile(group) }
                    }
                }
            }
            item(key = "bottom") {
                Spacer(Modifier.height(bottomInnerPadding + LifeSpace.lg))
            }
        }
    }
}

@Composable
private fun LifeSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalLifePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.sm)
            .background(palette.surfaceAlt, RoundedCornerShape(LifeRadius.r8))
            .padding(horizontal = LifeSpace.sm, vertical = LifeSpace.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = FoundationKeyboardOptions.Default,
            textStyle = androidx.compose.ui.text.TextStyle(
                color = palette.text,
                fontSize = LifeType.body,
                fontFamily = LifeType.mono,
            ),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = LifeSpace.touchTarget),
        )
        if (value.isNotEmpty()) {
            LifeIconAction(Icons.Rounded.Close, stringResource(R.string.sulog_clean_title), onClear)
        }
        LifeIconAction(Icons.Rounded.Close, stringResource(R.string.safety_view_full_log), onClose)
    }
}

