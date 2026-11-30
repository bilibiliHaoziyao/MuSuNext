package org.musu.next.ui.screen.sulog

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import org.musu.next.R
import org.musu.next.ui.component.ScrollToTopOnChange
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.SulogEntry
import org.musu.next.ui.util.SulogEventFilter

/** Life Design variant of [SulogScreenMaterial]; state reads, filters and actions are identical. */
@Composable
fun SulogScreenLife(
    state: SulogScreenState,
    actions: SulogActions,
) {
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    var selectedEntry by remember { mutableStateOf<SulogEntry?>(null) }
    var showFilterMenu by remember { mutableStateOf(false) }
    var showFileMenu by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var localSearchText by remember { mutableStateOf(state.searchText) }
    val fileSelector = buildSulogFileSelector(state.files, state.selectedFilePath)

    LaunchedEffect(state.searchText) { localSearchText = state.searchText }
    if (selectedEntry != null) {
        Dialog(onDismissRequest = { selectedEntry = null }) {
            SulogDetailDialogLife(entry = selectedEntry!!, onDismiss = { selectedEntry = null })
        }
    }
    val latestVisibleEntries = rememberUpdatedState(state.visibleEntries)
    ScrollToTopOnChange(listState, state.selectedFilters, state.selectedFilePath) { latestVisibleEntries.value }
    if (searching) {
        val latestSearchEntries = rememberUpdatedState(state.visibleEntries)
        ScrollToTopOnChange(searchListState, state.searchText) { latestSearchEntries.value }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(R.string.settings_sulog),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                LifeIconAction(Icons.Rounded.Search, stringResource(R.string.sulog_filter_title)) {
                    searching = !searching
                }
                LifeIconAction(Icons.Rounded.FilterList, stringResource(R.string.sulog_filter_title)) {
                    showFilterMenu = !showFilterMenu
                    showFileMenu = false
                }
                LifeIconAction(Icons.Rounded.DeleteSweep, stringResource(R.string.sulog_clean_title), actions.onCleanFile)
                LifeIconAction(Icons.Rounded.Refresh, stringResource(R.string.refresh_refresh), actions.onRefresh)
            },
        )
        if (searching) {
            SulogSearchField(
                value = localSearchText,
                onValueChange = { text ->
                    localSearchText = text
                    actions.onSearchTextChange(text)
                },
                onClear = { actions.onSearchTextChange("") },
                onClose = {
                    searching = false
                    actions.onSearchTextChange("")
                },
            )
        }
        if (showFilterMenu) {
            SulogFilterPanel(
                selected = state.selectedFilters,
                onToggle = actions.onToggleFilter,
                onDismiss = { showFilterMenu = false },
            )
        }

        LazyColumn(
            state = if (searching) searchListState else listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = LifeSpace.gutter, vertical = LifeSpace.sm),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        ) {
            if (!searching) {
                item(key = "status") { SulogStatusSectionLife(state = state, actions = actions) }
                item(key = "files") {
                    SulogFileSelectorLife(
                        items = fileSelector.items,
                        selectedIndex = fileSelector.selectedIndex,
                        expanded = showFileMenu,
                        onToggle = { showFileMenu = !showFileMenu },
                        onSelect = { index ->
                            state.files.getOrNull(index)?.let { file -> actions.onSelectFile(file.path) }
                            showFileMenu = false
                        },
                    )
                }
            }
            if (state.errorMessage != null) {
                item(key = "error") {
                    SulogMessageCardLife(
                        modifier = Modifier.fillParentMaxSize(),
                        title = stringResource(R.string.sulog_failed_to_load),
                        summary = state.errorMessage,
                    )
                }
            } else {
                itemsIndexed(state.visibleEntries, key = { index, entry -> "$index-${entry.key}" }) { _, entry ->
                    SulogEntryCardLife(entry = entry, onClick = { selectedEntry = entry })
                }
            }
            item(key = "bottom") {
                Spacer(Modifier.height(LifeSpace.xxl))
            }
        }
    }
}

@Composable
private fun SulogSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
) {
    val palette = LocalLifePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.text.BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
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

@Composable
private fun SulogFilterPanel(
    selected: Set<SulogEventFilter>,
    onToggle: (SulogEventFilter) -> Unit,
    onDismiss: () -> Unit,
) {
    LifeMenuPanelLife(
        rows = SulogEventFilter.entries.map { filter ->
            LifeMenuRowLife(sulogFilterLabel(filter), filter in selected) { onToggle(filter) }
        },
        onDismiss = onDismiss,
    )
}
