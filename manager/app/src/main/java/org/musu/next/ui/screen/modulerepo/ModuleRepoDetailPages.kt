package org.musu.next.ui.screen.modulerepo
import androidx.compose.ui.unit.dp

import android.content.Context
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.musu.next.R
import org.musu.next.data.model.RepoRelease
import org.musu.next.ui.component.dialog.ConfirmDialogHandle
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.isDownloadAvailable
import org.musu.next.ui.util.rememberContentReady

@Composable
internal fun ReadmePageLife(
    state: ModuleRepoDetailUiState,
    onRetry: () -> Unit,
    uriHandler: UriHandler,
) {
    val palette = LocalLifePalette.current
    val detail = state.detail
    val isReady = rememberContentReady()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = LifeSpace.gutter,
            end = LifeSpace.gutter,
            top = LifeSpace.md,
            bottom = LifeSpace.xxl,
        ),
    ) {
        if (detail?.fromCache == true) {
            item(key = "__notice_cached") {
                LifeText(
                    text = stringResource(R.string.module_repo_using_cache),
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    maxLines = 2,
                )
            }
        }
        item {
            if (!detailStatusLife(state, onRetry) || detail == null) return@item
            val readmeHtml = detail.readmeHtml
            if (readmeHtml != null) {
                if (isReady) {
                    org.musu.next.ui.component.markdown.GithubMarkdown(
                        content = readmeHtml,
                        containerColor = palette.surface,
                        restrictedBaseUrl = detail.readmeBaseUrl,
                    )
                }
            } else if (detail.readmeFailed) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LifeText(
                        text = stringResource(R.string.module_repo_readme_failed),
                        color = palette.textMuted,
                        fontSize = LifeType.body,
                    )
                    Spacer(Modifier.height(LifeSpace.sm))
                    LifeButton(stringResource(R.string.network_retry), onRetry, style = LifeButtonStyle.Secondary)
                }
            } else {
                LifeText(
                    text = stringResource(R.string.module_repo_no_readme),
                    color = palette.textMuted,
                    fontSize = LifeType.body,
                )
            }
        }
    }
}

@Composable
internal fun ReleasesPageLife(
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
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = LifeSpace.gutter,
            end = LifeSpace.gutter,
            top = LifeSpace.md,
            bottom = LifeSpace.xxl,
        ),
        verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
    ) {
        if (detail == null) {
            item { detailStatusLife(state, onRetry) }
            return@LazyColumn
        }
        if (detail.fromCache) {
            item(key = "__notice_cached") {
                LifeText(
                    stringResource(R.string.module_repo_using_cache),
                    LocalLifePalette.current.textMuted,
                    LifeType.caption,
                    maxLines = 2,
                )
            }
        }
        items(detail.releases, key = { "release_${it.tag}" }) { rel ->
            ReleaseCardLife(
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
private fun ReleaseCardLife(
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
    val palette = LocalLifePalette.current
    val handle = rememberReleaseDownload(release)
    val onClickDownload = {
        val startText = context.getString(R.string.module_start_downloading, release.zipName)
        setPendingDownload { scope.startReleaseDownload(context, release, handle) }
        confirmDialog.showConfirm(title = confirmTitle, content = startText)
    }

    LifeCard {
        LifeText(
            text = release.name,
            color = palette.text,
            fontSize = LifeType.title,
            fontWeight = LifeType.semiBold,
            lineHeight = LifeType.titleLineHeight,
            maxLines = 2,
        )
        Spacer(Modifier.height(LifeSpace.xs))
        LifeText(
            text = if (release.name == release.tag) release.version else "${release.tag} · ${release.version}",
            color = palette.textMuted,
            fontSize = LifeType.caption,
            fontFamily = LifeType.mono,
        )
        if (release.publishedAt.isNotBlank()) {
            LifeText(release.publishedAt, palette.textMuted, LifeType.caption, fontFamily = LifeType.mono)
        }
        Spacer(Modifier.height(LifeSpace.sm))
        LifeText(
            text = formatFileSize(release.zipSize),
            color = palette.textMuted,
            fontSize = LifeType.caption,
            fontFamily = LifeType.mono,
        )
        LifeText(
            text = "SHA-256: ${shortHash(release.sha256)}",
            color = palette.textMuted,
            fontSize = LifeType.caption,
            fontFamily = LifeType.mono,
            maxLines = 1,
        )
        if (release.immutable) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LifeIcon(Icons.Outlined.Verified, null, palette.success, Modifier.size(14.dp))
                LifeText(
                    stringResource(R.string.module_repo_immutable_release),
                    palette.success,
                    LifeType.caption,
                    modifier = Modifier.padding(start = LifeSpace.xs),
                )
            }
        }
        Spacer(Modifier.height(LifeSpace.md))

        if (state.canInstall) {
            val downloadedUri = handle.downloadedUri
            if (downloadedUri != null) {
                LifeButton(
                    text = stringResource(if (state.isScript) R.string.script_run else R.string.install),
                    onClick = {
                        scope.launch {
                            if (isDownloadAvailable(downloadedUri)) onInstallModule(downloadedUri)
                            else handle.setDownloaded(null)
                        }
                    },
                    style = LifeButtonStyle.Primary,
                    icon = if (state.isScript) Icons.Outlined.PlayArrow else Icons.Outlined.InstallMobile,
                )
            } else {
                LifeButton(
                    text = stringResource(R.string.download),
                    onClick = onClickDownload,
                    enabled = !handle.isDownloading,
                    loading = handle.isDownloading,
                    style = LifeButtonStyle.Secondary,
                )
            }
        }
        Spacer(Modifier.height(LifeSpace.sm))
        InfoLinkItemLife(
            headline = stringResource(R.string.module_repo_release_page),
            supporting = release.tagCommit.take(12),
            url = release.releaseUrl,
            uriHandler = uriHandler,
        )
        release.attestationUrl?.let { url ->
            InfoLinkItemLife(stringResource(R.string.module_repo_attestation), null, url, uriHandler)
        }
    }
}

