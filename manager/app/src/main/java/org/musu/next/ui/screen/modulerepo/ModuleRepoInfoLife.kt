package org.musu.next.ui.screen.modulerepo
import androidx.compose.ui.unit.dp

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.screen.scriptrun.lastRunText
import java.text.NumberFormat

@Composable
internal fun detailStatusLife(state: ModuleRepoDetailUiState, onRetry: () -> Unit): Boolean {
    val palette = LocalLifePalette.current
    when {
        state.notInIndex -> {
            Box(modifier = Modifier.fillMaxSize().padding(LifeSpace.xxxl), contentAlignment = Alignment.Center) {
                LifeText(
                    text = stringResource(R.string.module_repo_not_in_index),
                    color = palette.textMuted,
                    fontSize = LifeType.body,
                    maxLines = 4,
                )
            }
        }

        state.detail == null && state.loaded && state.loadFailed -> {
            Box(modifier = Modifier.fillMaxSize().padding(LifeSpace.xxxl), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LifeText(
                        text = stringResource(R.string.module_repo_load_failed),
                        color = palette.textMuted,
                        fontSize = LifeType.body,
                    )
                    Spacer(Modifier.heightIn(min = LifeSpace.sm))
                    LifeButton(stringResource(R.string.network_retry), onRetry, style = LifeButtonStyle.Secondary)
                }
            }
        }

        state.detail == null -> {
            Box(modifier = Modifier.fillMaxSize().padding(LifeSpace.xxxl), contentAlignment = Alignment.Center) {
                LifeText(stringResource(R.string.snapshot_loading), palette.textMuted, LifeType.body)
            }
        }

        else -> return true
    }
    return false
}

@Composable
internal fun InfoPageLife(
    state: ModuleRepoDetailUiState,
    uriHandler: UriHandler,
) {
    val palette = LocalLifePalette.current
    val context = LocalContext.current
    val detail = state.detail
    val authors = detail?.module?.authorList?.map { AuthorArg(it.name, it.link) } ?: state.module.authorsList

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = LifeSpace.gutter,
            end = LifeSpace.gutter,
            top = LifeSpace.md,
            bottom = LifeSpace.xxl,
        ),
    ) {
        item {
            Column {
                if (state.notInIndex) {
                    LifeText(
                        text = stringResource(R.string.module_repo_not_in_index),
                        color = palette.danger,
                        fontSize = LifeType.body,
                        maxLines = 4,
                    )
                }
                if (state.isScript) {
                    LifeText(
                        text = lastRunText(context, state.lastRun),
                        color = palette.textMuted,
                        fontSize = LifeType.body,
                        maxLines = 3,
                    )
                }
                if (detail?.healthStale == true) {
                    LifeText(
                        text = stringResource(R.string.module_repo_health_stale),
                        color = palette.textMuted,
                        fontSize = LifeType.body,
                        maxLines = 3,
                    )
                }
                if (detail?.fromCache == true) {
                    LifeText(
                        text = stringResource(R.string.module_repo_using_cache),
                        color = palette.textMuted,
                        fontSize = LifeType.body,
                        maxLines = 3,
                    )
                }
            }
        }

        if (authors.isNotEmpty()) {
            item {
                InfoSectionLife(stringResource(R.string.module_author)) {
                    authors.forEach { author -> InfoLinkItemLife(author.name, null, author.link, uriHandler) }
                }
            }
        }

        if (detail != null) {
            item {
                InfoSectionLife(stringResource(R.string.module_repos_source_code)) {
                    InfoLinkItemLife(
                        headline = detail.sourceFullName,
                        supporting = stringResource(R.string.module_repo_source_commit, detail.sourceCommit.take(12)),
                        url = detail.sourceUrl,
                        uriHandler = uriHandler,
                    )
                }
            }
            item {
                InfoSectionLife(stringResource(R.string.tab_info)) {
                    val versionText = "${detail.module.latestVersion} (${detail.module.latestVersionCode})"
                    InfoLinkItemLife(stringResource(R.string.module_version), versionText, null, uriHandler)
                    detail.module.tags.takeIf { it.isNotEmpty() }?.let { tags ->
                        InfoLinkItemLife(stringResource(R.string.module_repo_tags), tags.joinToString(", "), null, uriHandler)
                    }
                    detail.module.stars?.let { stars ->
                        val s = listOfNotNull(
                            NumberFormat.getIntegerInstance().format(stars),
                            detail.module.starsRepository,
                        ).joinToString(" · ")
                        InfoLinkItemLife(stringResource(R.string.module_repo_stars), s, starsUrl(detail.module.starsRepository), uriHandler)
                    }
                    detail.license?.let { InfoLinkItemLife(stringResource(R.string.module_repo_license), it, null, uriHandler) }
                    detail.homepage?.let { InfoLinkItemLife(stringResource(R.string.module_repo_homepage), it, it, uriHandler) }
                    detail.support?.let { InfoLinkItemLife(stringResource(R.string.module_repo_support), it, it, uriHandler) }
                    InfoLinkItemLife(
                        stringResource(R.string.module_repo_integrity),
                        stringResource(R.string.module_repo_integrity_desc),
                        null,
                        uriHandler,
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoSectionLife(title: String, content: @Composable () -> Unit) {
    val palette = LocalLifePalette.current
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = LifeSpace.sm)) {
        LifeText(
            text = title,
            color = palette.textMuted,
            fontSize = LifeType.caption,
            fontWeight = LifeType.semiBold,
        )
        content()
    }
}

@Composable
internal fun InfoLinkItemLife(
    headline: String,
    supporting: String?,
    url: String?,
    uriHandler: UriHandler,
) {
    val palette = LocalLifePalette.current
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = LifeSpace.xs)) {
        LifeText(headline, palette.text, LifeType.caption, maxLines = 2)
        if (supporting != null) {
            LifeText(supporting, palette.textMuted, LifeType.caption, fontFamily = LifeType.mono, maxLines = 2)
        }
        val link = url?.takeIf { it.isNotEmpty() }
        if (link != null) {
            LifeButton(
                text = stringResource(R.string.module_repos_source_code),
                onClick = { uriHandler.openUri(link) },
                style = LifeButtonStyle.Ghost,
                icon = Icons.Outlined.Link,
                modifier = Modifier.heightIn(min = 32.dp),
            )
        }
    }
}
