package org.musu.next.ui.screen.modulerepo

import android.content.Context
import android.net.Uri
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ChromeReaderMode
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.musu.next.R
import org.musu.next.data.model.RepoModule
import org.musu.next.data.model.RepoRelease
import org.musu.next.ui.component.ScrollToTopOnChange
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiMenuPopup
import org.musu.next.ui.component.coui.CouiMenuItem
import org.musu.next.ui.component.coui.CouiTag
import org.musu.next.ui.component.coui.CouiTextField
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTone
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.component.dialog.ConfirmDialogHandle
import org.musu.next.ui.component.dialog.rememberConfirmDialog
import org.musu.next.ui.component.markdown.GithubMarkdown
import org.musu.next.ui.screen.scriptrun.lastRunText
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.theme.LocalModuleDescriptionMaxLines
import org.musu.next.ui.util.isDownloadAvailable
import org.musu.next.ui.util.rememberContentReady
import java.text.NumberFormat

/** COUI variant of [ModuleRepoScreenLife]. 状态 / actions 逐字一致。 */
@Composable
fun ModuleRepoScreenCoui(
    state: ModuleRepoUiState,
    actions: ModuleRepoActions,
) {
    val palette = LocalCouiPalette.current
    val listState = rememberLazyListState()
    val searchListState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
            title = stringResource(R.string.module_repos),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = { CouiRepoSortMenu(state.sortOrder, actions.onSetSortOrder) },
        )
        CouiTextField(
            value = state.searchStatus.searchText,
            onValueChange = actions.onSearchTextChange,
            modifier = Modifier.padding(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.sm),
            singleLine = true,
        )

        Box(modifier = Modifier.fillMaxSize().weight(1f)) {
            val isLoading = state.modules.isEmpty()
            val hadDataOnEntry = remember { state.modules.isNotEmpty() }
            val contentReady = hadDataOnEntry || rememberContentReady()

            if (!contentReady || isLoading) {
                Box(modifier = Modifier.fillMaxSize().padding(CouiSpace.xl), contentAlignment = Alignment.Center) {
                    val emptyMessage = state.emptyStateMessage
                    if (emptyMessage != null) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CouiText(stringResource(emptyMessage), palette.textMuted, CouiType.body, maxLines = 6)
                            Spacer(Modifier.heightIn(min = CouiSpace.md))
                            CouiButton(stringResource(R.string.network_retry), actions.onRefresh, style = CouiButtonStyle.Secondary)
                        }
                    } else {
                        CouiText(stringResource(R.string.snapshot_loading), palette.textMuted, CouiType.body)
                    }
                }
            }

            if (!isLoading && contentReady) {
                val isSearching = state.searchStatus.searchText.isNotBlank()
                val latestModules = rememberUpdatedState(if (isSearching) state.searchResults else state.modules)
                val latestRefreshing = rememberUpdatedState(state.isRefreshing)
                ScrollToTopOnChange(
                    if (isSearching) searchListState else listState,
                    state.sortOrder,
                    refreshTick.intValue,
                    isBusy = { latestRefreshing.value },
                ) { latestModules.value }
                CouiRepoModuleList(
                    modules = if (isSearching) state.searchResults else state.modules,
                    installedVersions = state.installedVersions,
                    listState = if (isSearching) searchListState else listState,
                    stale = state.stale,
                    modifier = Modifier.fillMaxSize(),
                    onModuleClick = actions.onOpenRepoDetail,
                )
            }
        }
    }
}

@Composable
private fun CouiRepoSortMenu(sortOrder: RepoSort, onSetSortOrder: (RepoSort) -> Unit) {
    val palette = LocalCouiPalette.current
    var expanded by remember { mutableStateOf(false) }
    val options = listOf(
        RepoSort.UPDATED to R.string.module_repos_sort_updated,
        RepoSort.NAME to R.string.module_repos_sort_name,
        RepoSort.STARS to R.string.module_repos_sort_stars,
    )
    Box {
        Box(
            modifier = Modifier
                .size(CouiSpace.touchTarget)
                .couiPressable(true, { expanded = true }, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r8, showFocusRing = false),
            contentAlignment = Alignment.Center,
        ) {
            CouiIcon(Icons.Filled.MoreVert, null, palette.text, Modifier.size(24.dp))
        }
        CouiMenuPopup(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (order, resId) ->
                CouiMenuItem(
                    text = stringResource(resId),
                    onClick = { onSetSortOrder(order); expanded = false },
                )
            }
        }
    }
}

@Composable
private fun CouiRepoModuleList(
    modules: List<RepoModule>,
    installedVersions: Map<String, Int>,
    listState: androidx.compose.foundation.lazy.LazyListState,
    modifier: Modifier = Modifier,
    stale: Boolean = false,
    onModuleClick: (RepoModule) -> Unit,
) {
    val palette = LocalCouiPalette.current
    LazyColumn(
        modifier = modifier,
        state = listState,
        verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        contentPadding = PaddingValues(
            start = CouiSpace.pageGutter,
            end = CouiSpace.pageGutter,
            top = CouiSpace.sm,
            bottom = CouiSpace.xl,
        ),
    ) {
        if (stale) {
            item(key = "__notice_stale") {
                CouiText(stringResource(R.string.module_repo_using_cache), palette.textMuted, CouiType.caption, maxLines = 2)
            }
        }
        items(modules, key = { it.moduleId }) { module ->
            CouiRepoModuleCard(
                module = module,
                installState = repoInstallStateOf(module, installedVersions),
                onClick = { onModuleClick(module) },
            )
        }
    }
}

@Composable
private fun CouiRepoModuleCard(module: RepoModule, installState: RepoInstallState, onClick: () -> Unit) {
    val palette = LocalCouiPalette.current
    val maxLinesLimit = LocalModuleDescriptionMaxLines.current
    var summaryExpanded by androidx.compose.runtime.saveable.rememberSaveable(module.moduleId) { mutableStateOf(false) }
    CouiCard(onClick = onClick) {
        if (module.moduleName.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RepoModuleIcon(module.iconUrl, Modifier.padding(end = CouiSpace.sm))
                CouiText(module.moduleName, palette.text, CouiType.title, fontWeight = CouiType.medium, lineHeight = CouiType.titleLineHeight, maxLines = 2)
            }
        }
        Spacer(Modifier.height(CouiSpace.xs))
        CouiText("ID: ${module.moduleId}", palette.textMuted, CouiType.caption, maxLines = 1)
        if (module.authors.isNotEmpty()) {
            CouiText("${stringResource(R.string.module_author)}: ${module.authors}", palette.textMuted, CouiType.caption, maxLines = 1)
        }
        if (module.summary.isNotEmpty()) {
            Spacer(Modifier.height(CouiSpace.sm))
            CouiText(
                module.summary,
                palette.textMuted,
                CouiType.body,
                lineHeight = CouiType.bodyLineHeight,
                maxLines = if (summaryExpanded) Int.MAX_VALUE else maxLinesLimit,
                modifier = Modifier.clickable { summaryExpanded = !summaryExpanded },
            )
        }
        CouiRepoBadges(module.metamodule, module.isScript, installState)
        Spacer(Modifier.height(CouiSpace.sm))
        Box(Modifier.fillMaxWidth().height(CouiSpace.hairline).background(palette.dividerOnSurface))
        Spacer(Modifier.height(CouiSpace.sm))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
            CouiText(module.latestVersion, palette.textMuted, CouiType.caption, maxLines = 1)
            module.stars?.takeIf { it > 0 }?.let { stars ->
                CouiIcon(Icons.Filled.Star, null, palette.textMuted, Modifier.size(16.dp))
                CouiText(formatStarCount(stars), palette.textMuted, CouiType.caption)
            }
            Spacer(Modifier.weight(1f))
            if (module.latestReleaseTime.isNotEmpty()) {
                CouiText(module.latestReleaseTime, palette.textMuted, CouiType.caption, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CouiRepoBadges(metamodule: Boolean, isScript: Boolean, installState: RepoInstallState) {
    Spacer(Modifier.height(CouiSpace.sm))
    Row(horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
        if (metamodule) CouiTag("META", tone = CouiTone.Info)
        if (isScript) CouiTag(stringResource(R.string.module_repo_script_badge), tone = CouiTone.Warning)
        when (installState) {
            RepoInstallState.UPDATABLE -> CouiTag(stringResource(R.string.module_repo_update_available), tone = CouiTone.Info)
            RepoInstallState.INSTALLED -> CouiTag(stringResource(R.string.module_repo_installed), tone = CouiTone.Success)
            RepoInstallState.NONE -> Unit
        }
    }
}

/** COUI variant of [ModuleRepoDetailScreenLife]. */
@Composable
fun ModuleRepoDetailScreenCoui(
    state: ModuleRepoDetailUiState,
    actions: ModuleRepoDetailActions,
) {
    val palette = LocalCouiPalette.current
    val module = state.module
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val confirmTitle = stringResource(if (state.isScript) R.string.script_run_title else R.string.module_install)
    var pendingDownload by remember { mutableStateOf<(() -> Unit)?>(null) }
    val confirmDialog = rememberConfirmDialog(onConfirm = { pendingDownload?.invoke() })

    val tabs = listOf(
        stringResource(R.string.tab_readme),
        stringResource(R.string.tab_releases),
        stringResource(R.string.tab_info),
    )
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })

    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
            title = state.detail?.module?.moduleName ?: module.moduleName,
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                if (state.webUrl.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(CouiSpace.touchTarget)
                            .couiPressable(true, actions.onOpenWebUrl, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r8, showFocusRing = false),
                        contentAlignment = Alignment.Center,
                    ) {
                        CouiIcon(Icons.AutoMirrored.Outlined.ChromeReaderMode, null, palette.text, Modifier.size(24.dp))
                    }
                }
            },
        )
        CouiRepoTabRow(tabs = tabs, selected = pagerState.currentPage, onSelect = { page -> scope.launch { pagerState.animateScrollToPage(page) } })
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize().weight(1f)) { page ->
            val uriHandler = object : UriHandler {
                override fun openUri(uri: String) = actions.onOpenUrl(uri)
            }
            when (page) {
                0 -> CouiReadmePage(state, actions.onRetry, uriHandler)
                1 -> CouiReleasesPage(
                    state = state,
                    onRetry = actions.onRetry,
                    confirmTitle = confirmTitle,
                    confirmDialog = confirmDialog,
                    scope = scope,
                    onInstallModule = actions.onInstallModule,
                    context = context,
                    setPendingDownload = { pendingDownload = it },
                    uriHandler = uriHandler,
                )
                2 -> CouiInfoPage(state, uriHandler)
            }
        }
    }
}

@Composable
private fun CouiRepoTabRow(tabs: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val palette = LocalCouiPalette.current
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = CouiSpace.pageGutter)) {
        tabs.forEachIndexed { index, label ->
            val isSelected = index == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(CouiSpace.touchTarget)
                    .couiPressable(true, { onSelect(index) }, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r4, showFocusRing = false),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CouiText(
                        text = label,
                        color = if (isSelected) palette.primary else palette.textMuted,
                        fontSize = CouiType.body,
                        fontWeight = if (isSelected) CouiType.medium else CouiType.regular,
                        maxLines = 1,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(CouiSpace.indicatorHeight)
                            .background(if (isSelected) palette.primary else palette.background),
                    )
                }
            }
        }
    }
}

@Composable
private fun CouiDetailStatus(state: ModuleRepoDetailUiState, onRetry: () -> Unit): Boolean {
    val palette = LocalCouiPalette.current
    when {
        state.notInIndex -> {
            Box(Modifier.fillMaxSize().padding(CouiSpace.xl), contentAlignment = Alignment.Center) {
                CouiText(stringResource(R.string.module_repo_not_in_index), palette.textMuted, CouiType.body, maxLines = 4)
            }
        }
        state.detail == null && state.loaded && state.loadFailed -> {
            Box(Modifier.fillMaxSize().padding(CouiSpace.xl), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CouiText(stringResource(R.string.module_repo_load_failed), palette.textMuted, CouiType.body)
                    Spacer(Modifier.heightIn(min = CouiSpace.sm))
                    CouiButton(stringResource(R.string.network_retry), onRetry, style = CouiButtonStyle.Secondary)
                }
            }
        }
        state.detail == null -> {
            Box(Modifier.fillMaxSize().padding(CouiSpace.xl), contentAlignment = Alignment.Center) {
                CouiText(stringResource(R.string.snapshot_loading), palette.textMuted, CouiType.body)
            }
        }
        else -> return true
    }
    return false
}

@Composable
private fun CouiReadmePage(state: ModuleRepoDetailUiState, onRetry: () -> Unit, uriHandler: UriHandler) {
    val detail = state.detail
    val palette = LocalCouiPalette.current
    val isReady = rememberContentReady()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = CouiSpace.pageGutter, end = CouiSpace.pageGutter, top = CouiSpace.md, bottom = CouiSpace.xl),
    ) {
        if (detail?.fromCache == true) {
            item(key = "__notice_cached") {
                CouiText(stringResource(R.string.module_repo_using_cache), palette.textMuted, CouiType.caption, maxLines = 2)
            }
        }
        item {
            if (!CouiDetailStatus(state, onRetry) || detail == null) return@item
            val readmeHtml = detail.readmeHtml
            if (readmeHtml != null) {
                if (isReady) {
                    GithubMarkdown(content = readmeHtml, containerColor = palette.surface, restrictedBaseUrl = detail.readmeBaseUrl)
                }
            } else if (detail.readmeFailed) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CouiText(stringResource(R.string.module_repo_readme_failed), palette.textMuted, CouiType.body)
                    Spacer(Modifier.height(CouiSpace.sm))
                    CouiButton(stringResource(R.string.network_retry), onRetry, style = CouiButtonStyle.Secondary)
                }
            } else {
                CouiText(stringResource(R.string.module_repo_no_readme), palette.textMuted, CouiType.body)
            }
        }
    }
}

@Composable
private fun CouiReleasesPage(
    state: ModuleRepoDetailUiState,
    onRetry: () -> Unit,
    confirmTitle: String,
    confirmDialog: ConfirmDialogHandle,
    scope: CoroutineScope,
    onInstallModule: (Uri) -> Unit,
    context: Context,
    setPendingDownload: ((() -> Unit)) -> Unit,
    uriHandler: UriHandler,
) {
    val detail = state.detail
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = CouiSpace.pageGutter, end = CouiSpace.pageGutter, top = CouiSpace.md, bottom = CouiSpace.xl),
        verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
    ) {
        if (detail == null) {
            item { CouiDetailStatus(state, onRetry) }
            return@LazyColumn
        }
        if (detail.fromCache) {
            item(key = "__notice_cached") {
                CouiText(stringResource(R.string.module_repo_using_cache), LocalCouiPalette.current.textMuted, CouiType.caption, maxLines = 2)
            }
        }
        items(detail.releases, key = { "release_${it.tag}" }) { rel ->
            CouiReleaseCard(
                release = rel,
                state = state,
                confirmTitle = confirmTitle,
                confirmDialog = confirmDialog,
                scope = scope,
                onInstallModule = onInstallModule,
                context = context,
                setPendingDownload = setPendingDownload,
                uriHandler = uriHandler,
            )
        }
    }
}

@Composable
private fun CouiReleaseCard(
    release: RepoRelease,
    state: ModuleRepoDetailUiState,
    confirmTitle: String,
    confirmDialog: ConfirmDialogHandle,
    scope: CoroutineScope,
    onInstallModule: (Uri) -> Unit,
    context: Context,
    setPendingDownload: ((() -> Unit)) -> Unit,
    uriHandler: UriHandler,
) {
    val palette = LocalCouiPalette.current
    val handle = rememberReleaseDownload(release)
    val onClickDownload = {
        val startText = context.getString(R.string.module_start_downloading, release.zipName)
        setPendingDownload { scope.startReleaseDownload(context, release, handle) }
        confirmDialog.showConfirm(title = confirmTitle, content = startText)
    }
    CouiCard {
        CouiText(release.name, palette.text, CouiType.title, fontWeight = CouiType.medium, lineHeight = CouiType.titleLineHeight, maxLines = 2)
        Spacer(Modifier.height(CouiSpace.xs))
        CouiText(if (release.name == release.tag) release.version else "${release.tag} · ${release.version}", palette.textMuted, CouiType.caption)
        if (release.publishedAt.isNotBlank()) CouiText(release.publishedAt, palette.textMuted, CouiType.caption)
        Spacer(Modifier.height(CouiSpace.sm))
        CouiText(formatFileSize(release.zipSize), palette.textMuted, CouiType.caption)
        CouiText("SHA-256: ${shortHash(release.sha256)}", palette.textMuted, CouiType.caption, maxLines = 1)
        if (release.immutable) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CouiIcon(Icons.Outlined.Verified, null, palette.successText, Modifier.size(14.dp))
                CouiText(stringResource(R.string.module_repo_immutable_release), palette.successText, CouiType.caption)
            }
        }
        Spacer(Modifier.height(CouiSpace.md))
        if (state.canInstall) {
            val downloadedUri = handle.downloadedUri
            if (downloadedUri != null) {
                CouiButton(
                    text = stringResource(if (state.isScript) R.string.script_run else R.string.install),
                    onClick = {
                        scope.launch {
                            if (isDownloadAvailable(downloadedUri)) onInstallModule(downloadedUri)
                            else handle.setDownloaded(null)
                        }
                    },
                    style = CouiButtonStyle.Primary,
                    icon = if (state.isScript) Icons.Outlined.PlayArrow else Icons.Outlined.InstallMobile,
                )
            } else {
                CouiButton(
                    text = stringResource(R.string.download),
                    onClick = onClickDownload,
                    enabled = !handle.isDownloading,
                    loading = handle.isDownloading,
                    style = CouiButtonStyle.Secondary,
                )
            }
        }
        Spacer(Modifier.height(CouiSpace.sm))
        CouiInfoLink(stringResource(R.string.module_repo_release_page), release.tagCommit.take(12), release.releaseUrl, uriHandler)
        release.attestationUrl?.let { url -> CouiInfoLink(stringResource(R.string.module_repo_attestation), null, url, uriHandler) }
    }
}

@Composable
private fun CouiInfoPage(state: ModuleRepoDetailUiState, uriHandler: UriHandler) {
    val palette = LocalCouiPalette.current
    val context = LocalContext.current
    val detail = state.detail
    val authors = detail?.module?.authorList?.map { AuthorArg(it.name, it.link) } ?: state.module.authorsList
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = CouiSpace.pageGutter, end = CouiSpace.pageGutter, top = CouiSpace.md, bottom = CouiSpace.xl),
        verticalArrangement = Arrangement.spacedBy(CouiSpace.md),
    ) {
        item {
            CouiCard {
                if (state.notInIndex) CouiText(stringResource(R.string.module_repo_not_in_index), palette.errorText, CouiType.body, maxLines = 4)
                if (state.isScript) CouiText(lastRunText(context, state.lastRun), palette.textMuted, CouiType.body, maxLines = 3)
                if (detail?.healthStale == true) CouiText(stringResource(R.string.module_repo_health_stale), palette.textMuted, CouiType.body, maxLines = 3)
                if (detail?.fromCache == true) CouiText(stringResource(R.string.module_repo_using_cache), palette.textMuted, CouiType.body, maxLines = 3)
            }
        }
        if (authors.isNotEmpty()) {
            item {
                CouiCard {
                    authors.forEach { CouiInfoLink(it.name, null, it.link, uriHandler) }
                }
            }
        }
        if (detail != null) {
            item {
                CouiCard {
                    CouiInfoLink(detail.sourceFullName, stringResource(R.string.module_repo_source_commit, detail.sourceCommit.take(12)), detail.sourceUrl, uriHandler)
                }
            }
            item {
                CouiCard {
                    CouiInfoLink(stringResource(R.string.module_version), "${detail.module.latestVersion} (${detail.module.latestVersionCode})", null, uriHandler)
                    detail.module.tags.takeIf { it.isNotEmpty() }?.let { tags ->
                        CouiInfoLink(stringResource(R.string.module_repo_tags), tags.joinToString(", "), null, uriHandler)
                    }
                    detail.module.stars?.let { stars ->
                        val s = listOfNotNull(NumberFormat.getIntegerInstance().format(stars), detail.module.starsRepository).joinToString(" · ")
                        CouiInfoLink(stringResource(R.string.module_repo_stars), s, starsUrl(detail.module.starsRepository), uriHandler)
                    }
                    detail.license?.let { CouiInfoLink(stringResource(R.string.module_repo_license), it, null, uriHandler) }
                    detail.homepage?.let { CouiInfoLink(stringResource(R.string.module_repo_homepage), it, it, uriHandler) }
                    detail.support?.let { CouiInfoLink(stringResource(R.string.module_repo_support), it, it, uriHandler) }
                    CouiInfoLink(stringResource(R.string.module_repo_integrity), stringResource(R.string.module_repo_integrity_desc), null, uriHandler)
                }
            }
        }
    }
}

@Composable
private fun CouiInfoLink(headline: String, supporting: String?, url: String?, uriHandler: UriHandler) {
    val palette = LocalCouiPalette.current
    val link = url?.takeIf { it.isNotEmpty() }
    CouiListItem(
        title = headline,
        subtitle = supporting,
        onClick = if (link != null) ({ uriHandler.openUri(link) }) else null,
        trailing = if (link != null) {
            { CouiIcon(Icons.Outlined.Link, null, palette.accent, Modifier.size(20.dp)) }
        } else null,
        showDivider = false,
    )
}
