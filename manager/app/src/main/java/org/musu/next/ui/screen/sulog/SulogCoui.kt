package org.musu.next.ui.screen.sulog

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.ScrollToTopOnChange
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiDialogActions
import org.musu.next.ui.component.coui.CouiDialogFrame
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiMenuPopup
import org.musu.next.ui.component.coui.CouiRadioRow
import org.musu.next.ui.component.coui.CouiTag
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTextField
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.CouiTone
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.util.SulogEntry
import org.musu.next.ui.util.SulogEventFilter

/** COUI variant of [SulogScreenMaterial]; state reads, filters and actions are identical to the Life variant. */
@Composable
fun SulogScreenCoui(
    state: SulogScreenState,
    actions: SulogActions,
) {
    val palette = LocalCouiPalette.current
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    var selectedEntry by remember { mutableStateOf<SulogEntry?>(null) }
    var showFilterMenu by remember { mutableStateOf(false) }
    var showFileMenu by remember { mutableStateOf(false) }
    var searching by remember { mutableStateOf(false) }
    var localSearchText by remember { mutableStateOf(state.searchText) }
    val fileSelector = buildSulogFileSelector(state.files, state.selectedFilePath)

    LaunchedEffect(state.searchText) { localSearchText = state.searchText }
    CouiDialogFrame(
        visible = selectedEntry != null,
        onDismissRequest = { selectedEntry = null },
        title = selectedEntry?.let { sulogEntryTitle(it) },
    ) {
        selectedEntry?.let { entry ->
            SelectionContainer {
                BasicText(
                    text = sulogEntryDetailText(entry),
                    style = TextStyle(
                        color = palette.textOnSurface,
                        fontSize = CouiType.caption,
                        lineHeight = CouiType.captionLineHeight,
                    ),
                    modifier = Modifier
                        .heightIn(max = 380.dp)
                        .verticalScroll(rememberScrollState()),
                )
            }
            CouiDialogActions(
                confirmText = stringResource(android.R.string.ok),
                onConfirm = { selectedEntry = null },
            )
        }
    }
    val latestVisibleEntries = rememberUpdatedState(state.visibleEntries)
    ScrollToTopOnChange(listState, state.selectedFilters, state.selectedFilePath) { latestVisibleEntries.value }
    if (searching) {
        val latestSearchEntries = rememberUpdatedState(state.visibleEntries)
        ScrollToTopOnChange(searchListState, state.searchText) { latestSearchEntries.value }
    }

    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        CouiTopBar(
            title = stringResource(R.string.settings_sulog),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                CouiTopBarIcon(Icons.Rounded.Search, stringResource(R.string.sulog_filter_title)) {
                    searching = !searching
                }
                CouiTopBarIcon(Icons.Rounded.FilterList, stringResource(R.string.sulog_filter_title)) {
                    showFilterMenu = !showFilterMenu
                    showFileMenu = false
                }
                CouiTopBarIcon(Icons.Rounded.DeleteSweep, stringResource(R.string.sulog_clean_title), actions.onCleanFile)
                CouiTopBarIcon(Icons.Rounded.Refresh, stringResource(R.string.refresh_refresh), actions.onRefresh)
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
        CouiMenuPopup(expanded = showFilterMenu, onDismissRequest = { showFilterMenu = false }) {
            SulogEventFilter.entries.forEach { filter ->
                CouiMenuCheckRow(
                    label = sulogFilterLabel(filter),
                    selected = filter in state.selectedFilters,
                    onClick = { actions.onToggleFilter(filter) },
                )
            }
        }

        LazyColumn(
            state = if (searching) searchListState else listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.sm),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            if (!searching) {
                item(key = "status") { SulogStatusSectionCoui(state = state, actions = actions) }
                item(key = "files") {
                    SulogFileSelectorCoui(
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
                    SulogMessageCardCoui(
                        modifier = Modifier.fillParentMaxSize(),
                        title = stringResource(R.string.sulog_failed_to_load),
                        summary = state.errorMessage,
                    )
                }
            } else {
                itemsIndexed(state.visibleEntries, key = { index, entry -> "$index-${entry.key}" }) { _, entry ->
                    SulogEntryCardCoui(entry = entry, onClick = { selectedEntry = entry })
                }
            }
            item(key = "bottom") {
                Spacer(Modifier.height(CouiSpace.xl))
            }
        }
    }
}

@Composable
private fun CouiTopBarIcon(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    Box(
        modifier = Modifier
            .size(CouiSpace.touchTarget)
            .couiPressable(
                enabled = true,
                onClick = onClick,
                pressedColor = palette.cardPressed,
                focusColor = palette.focus,
                hoverColor = palette.hoverOverlay(),
                shapeRadius = CouiRadius.r8,
            ),
        contentAlignment = Alignment.Center,
    ) {
        CouiIcon(
            imageVector = icon,
            contentDescription = description,
            tint = palette.text,
            modifier = Modifier.size(CouiSpace.xl),
        )
    }
}

@Composable
private fun SulogSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CouiTextField(
            value = value,
            onValueChange = onValueChange,
            label = stringResource(R.string.sulog_filter_title),
            modifier = Modifier.weight(1f),
            singleLine = true,
        )
        if (value.isNotEmpty()) {
            CouiTopBarIcon(Icons.Rounded.Close, stringResource(R.string.sulog_clean_title), onClear)
        }
        CouiTopBarIcon(Icons.Rounded.Close, stringResource(R.string.safety_view_full_log), onClose)
    }
}

@Composable
private fun CouiMenuCheckRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .couiPressable(
                enabled = true,
                onClick = onClick,
                pressedColor = palette.cardPressed,
                focusColor = palette.focus,
                hoverColor = palette.hoverOverlay(),
                shapeRadius = CouiRadius.r4,
            )
            .padding(horizontal = CouiSpace.lg, vertical = CouiSpace.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CouiText(
            text = label,
            color = palette.text,
            fontSize = CouiType.body,
            modifier = Modifier.weight(1f),
            maxLines = 1,
        )
        if (selected) {
            CouiIcon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = palette.primary,
                modifier = Modifier.size(CouiSpace.xl),
            )
        }
    }
}

@Composable
private fun SulogStatusSectionCoui(state: SulogScreenState, actions: SulogActions) {
    when (state.sulogStatus) {
        "unsupported" -> SulogWarningCoui(stringResource(R.string.sulog_unsupported_title))
        "managed" -> SulogWarningCoui(stringResource(R.string.feature_status_managed_summary))
        "forced" -> SulogWarningCoui(stringResource(R.string.feature_status_forced_summary))
        "supported" if !state.isSulogEnabled -> SulogWarningCoui(
            text = stringResource(R.string.sulog_disabled_title),
            action = {
                CouiButton(
                    text = stringResource(R.string.sulog_enable_action),
                    onClick = actions.onEnableSulog,
                    style = CouiButtonStyle.Destructive,
                )
            },
        )

        else -> Unit
    }
}

@Composable
private fun SulogWarningCoui(
    text: String,
    action: (@Composable () -> Unit)? = null,
) {
    val palette = LocalCouiPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.dangerBg, RoundedCornerShape(CouiRadius.r12))
            .padding(CouiSpace.cardPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CouiText(
            text = text,
            color = palette.dangerText,
            fontSize = CouiType.body,
            lineHeight = CouiType.bodyLineHeight,
            modifier = Modifier.weight(1f),
            maxLines = 3,
        )
        if (action != null) {
            Spacer(Modifier.width(CouiSpace.sm))
            action()
        }
    }
}

@Composable
private fun SulogFileSelectorCoui(
    items: List<String>,
    selectedIndex: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val current = items.getOrNull(selectedIndex)
    CouiCard {
        CouiListItem(
            title = stringResource(R.string.sulog_log_files),
            value = if (items.isEmpty()) stringResource(R.string.safety_empty) else current.orEmpty(),
            onClick = if (items.isNotEmpty()) onToggle else null,
            showChevron = items.isNotEmpty(),
            enabled = items.isNotEmpty(),
            showDivider = expanded,
        )
        if (expanded) {
            items.forEachIndexed { index, label ->
                CouiRadioRow(
                    title = label,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                    modifier = Modifier.padding(horizontal = CouiSpace.sm),
                )
            }
        }
    }
}

@Composable
private fun SulogEntryCardCoui(
    entry: SulogEntry,
    onClick: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    CouiCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CouiText(
                text = sulogEntryTitle(entry),
                color = palette.textOnSurface,
                fontSize = CouiType.body,
                fontWeight = CouiType.medium,
                lineHeight = CouiType.bodyLineHeight,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            val status = sulogEntryStatus(entry)
            if (status != null) {
                Spacer(Modifier.width(CouiSpace.sm))
                CouiTag(text = status)
            }
        }
        sulogEntryDescription(entry)?.let { description ->
            Spacer(Modifier.height(CouiSpace.xs))
            CouiText(
                text = description,
                color = palette.textMutedOnSurface,
                fontSize = CouiType.caption,
                lineHeight = CouiType.captionLineHeight,
                maxLines = 2,
            )
        }
        entry.timestampText?.let { timestamp ->
            Spacer(Modifier.height(CouiSpace.xs))
            CouiText(
                text = timestamp,
                color = palette.textMutedOnSurface,
                fontSize = CouiType.caption,
                maxLines = 1,
            )
        }
        val tags = sulogEntrySummaryTags(entry)
        if (tags.isNotEmpty()) {
            Spacer(Modifier.height(CouiSpace.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
                val tones = listOf(CouiTone.Info, CouiTone.Warning, CouiTone.Success)
                tags.forEachIndexed { index, tag ->
                    CouiTag(text = tag, tone = tones[index % tones.size])
                }
            }
        }
    }
}

@Composable
private fun SulogMessageCardCoui(
    modifier: Modifier,
    title: String,
    summary: String? = null,
) {
    val palette = LocalCouiPalette.current
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CouiText(
                text = title,
                color = palette.textMuted,
                fontSize = CouiType.body,
                maxLines = 2,
            )
            if (summary != null) {
                Spacer(Modifier.height(CouiSpace.xs))
                CouiText(
                    text = summary,
                    color = palette.textMuted,
                    fontSize = CouiType.caption,
                    lineHeight = CouiType.captionLineHeight,
                    maxLines = 3,
                )
            }
        }
    }
}
