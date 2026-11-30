package org.musu.next.ui.screen.modulerepo
import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.ScrollToTopOnChange
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.screen.module.LifeSearchField
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.rememberContentReady
import androidx.compose.foundation.background
import androidx.compose.foundation.border

/**
 * Life Design variant of [ModuleRepoScreenMaterial]. State/actions copied verbatim; only the
 * visual layer is rebuilt. Paired with [ModuleRepoDetailScreenLife] (坑 K2: both when branches).
 */
@Composable
fun ModuleRepoScreenLife(
    state: ModuleRepoUiState,
    actions: ModuleRepoActions,
) {
    val palette = LocalLifePalette.current
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(R.string.module_repos),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                RepoSortMenuLife(state.sortOrder, actions.onSetSortOrder)
            },
        )
        LifeSearchField(
            text = state.searchStatus.searchText,
            onTextChange = actions.onSearchTextChange,
            onClear = actions.onClearSearch,
        )

        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            val isLoading = state.modules.isEmpty()
            val hadDataOnEntry = remember { state.modules.isNotEmpty() }
            val contentReady = hadDataOnEntry || rememberContentReady()

            if (!contentReady || isLoading) {
                Box(modifier = Modifier.fillMaxSize().padding(LifeSpace.xxxl), contentAlignment = Alignment.Center) {
                    val emptyMessage = state.emptyStateMessage
                    if (emptyMessage != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            LifeText(
                                text = stringResource(emptyMessage),
                                color = palette.textMuted,
                                fontSize = LifeType.body,
                                maxLines = 6,
                            )
                            Spacer(Modifier.heightIn(min = LifeSpace.md))
                            LifeButton(text = stringResource(R.string.network_retry), onClick = actions.onRefresh)
                        }
                    } else {
                        LifeText(
                            text = stringResource(R.string.snapshot_loading),
                            color = palette.textMuted,
                            fontSize = LifeType.body,
                        )
                    }
                }
            }

            if (!isLoading && contentReady) {
                val isSearching = state.searchStatus.searchText.isNotBlank()
                val latestModules = rememberUpdatedState(
                    if (isSearching) state.searchResults else state.modules
                )
                val latestRefreshing = rememberUpdatedState(state.isRefreshing)
                ScrollToTopOnChange(
                    if (isSearching) searchListState else listState,
                    state.sortOrder,
                    refreshTick.intValue,
                    isBusy = { latestRefreshing.value },
                ) { latestModules.value }
                RepoModuleListLife(
                    modules = if (isSearching) state.searchResults else state.modules,
                    installedVersions = state.installedVersions,
                    listState = if (isSearching) searchListState else listState,
                    stale = state.stale,
                    modifier = Modifier.fillMaxSize(),
                    onModuleClick = {
                        actions.onOpenRepoDetail(it)
                    },
                )
            }
        }
    }
}

@Composable
private fun RepoSortMenuLife(sortOrder: RepoSort, onSetSortOrder: (RepoSort) -> Unit) {
    val palette = LocalLifePalette.current
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(
        RepoSort.UPDATED to R.string.module_repos_sort_updated,
        RepoSort.NAME to R.string.module_repos_sort_name,
        RepoSort.STARS to R.string.module_repos_sort_stars,
    )
    Box {
        Box(
            modifier = Modifier.size(LifeSpace.touchTarget).clickable { expanded = true },
            contentAlignment = Alignment.Center,
        ) {
            LifeIcon(Icons.Filled.MoreVert, null, palette.text, Modifier.size(24.dp))
        }
        if (expanded) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = LifeSpace.touchTarget)
                    .background(palette.surface, RoundedCornerShape(LifeRadius.r12))
                    .border(LifeSpace.hairline, palette.outline, RoundedCornerShape(LifeRadius.r12))
                    .padding(LifeSpace.sm)
                    .clickable { expanded = false },
            ) {
                Column {
                    options.forEach { (order, resId) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = LifeSpace.touchTarget)
                                .clickable {
                                    onSetSortOrder(order)
                                    expanded = false
                                }
                                .padding(horizontal = LifeSpace.sm),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (sortOrder == order) {
                                LifeIcon(Icons.Filled.Check, null, palette.primary, Modifier.size(20.dp))
                            } else {
                                Spacer(Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(LifeSpace.sm))
                            LifeText(stringResource(resId), palette.text, LifeType.caption, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}
