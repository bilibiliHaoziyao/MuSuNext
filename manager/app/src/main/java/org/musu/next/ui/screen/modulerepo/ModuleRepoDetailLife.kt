package org.musu.next.ui.screen.modulerepo
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ChromeReaderMode
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import org.musu.next.R
import org.musu.next.ui.component.dialog.rememberConfirmDialog
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life Design variant of [ModuleRepoDetailScreenMaterial]. Detail tabs are Foundation
 * HorizontalPager + Life tab row; all state/actions copied verbatim.
 */
@Composable
fun ModuleRepoDetailScreenLife(
    state: ModuleRepoDetailUiState,
    actions: ModuleRepoDetailActions,
) {
    val palette = LocalLifePalette.current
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
        LifeTopBar(
            title = state.detail?.module?.moduleName ?: module.moduleName,
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                if (state.webUrl.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(LifeSpace.touchTarget)
                            .clickable { actions.onOpenWebUrl() },
                        contentAlignment = Alignment.Center,
                    ) {
                        LifeIcon(
                            Icons.AutoMirrored.Outlined.ChromeReaderMode,
                            null,
                            palette.text,
                            Modifier.size(24.dp),
                        )
                    }
                }
            },
        )

        LifeTabRow(
            tabs = tabs,
            selected = pagerState.currentPage,
            onSelect = { page -> scope.launch { pagerState.animateScrollToPage(page) } },
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().weight(1f),
        ) { page ->
            val uriHandler = object : UriHandler {
                override fun openUri(uri: String) = actions.onOpenUrl(uri)
            }
            when (page) {
                0 -> ReadmePageLife(state = state, onRetry = actions.onRetry, uriHandler = uriHandler)
                1 -> ReleasesPageLife(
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
                2 -> InfoPageLife(state = state, uriHandler = uriHandler)
            }
        }
    }
}

@Composable
private fun LifeTabRow(tabs: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val palette = LocalLifePalette.current
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = LifeSpace.gutter)) {
        tabs.forEachIndexed { index, label ->
            val isSelected = index == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(LifeSpace.touchTarget)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LifeText(
                        text = label,
                        color = if (isSelected) palette.primary else palette.textMuted,
                        fontSize = LifeType.caption,
                        fontWeight = if (isSelected) LifeType.semiBold else LifeType.regular,
                        maxLines = 1,
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(LifeSpace.focusRingWidth)
                            .background(if (isSelected) palette.primary else palette.background),
                    )
                }
            }
        }
    }
}
