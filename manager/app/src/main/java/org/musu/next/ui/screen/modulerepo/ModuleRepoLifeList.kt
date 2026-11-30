package org.musu.next.ui.screen.modulerepo
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.data.model.RepoModule
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeStatusTag
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTone
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.theme.LocalModuleDescriptionMaxLines

@Composable
internal fun RepoModuleListLife(
    modules: List<RepoModule>,
    installedVersions: Map<String, Int>,
    listState: LazyListState,
    modifier: Modifier = Modifier,
    stale: Boolean = false,
    onModuleClick: (RepoModule) -> Unit,
) {
    val palette = LocalLifePalette.current
    LazyColumn(
        modifier = modifier,
        state = listState,
        verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        contentPadding = PaddingValues(
            start = LifeSpace.gutter,
            end = LifeSpace.gutter,
            top = LifeSpace.sm,
            bottom = LifeSpace.xxl,
        ),
    ) {
        if (stale) {
            item(key = "__notice_stale", contentType = "notice") {
                LifeText(
                    text = stringResource(R.string.module_repo_using_cache),
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    maxLines = 2,
                )
            }
        }
        items(modules, key = { it.moduleId }, contentType = { "module" }) { module ->
            val moduleAuthor = stringResource(id = R.string.module_author)
            val installState = repoInstallStateOf(module, installedVersions)
            val maxLinesLimit = LocalModuleDescriptionMaxLines.current
            var summaryExpanded by rememberSaveable(module.moduleId) { mutableStateOf(false) }

            LifeCard(onClick = { onModuleClick(module) }) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (module.moduleName.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            RepoModuleIcon(module.iconUrl, Modifier.padding(end = LifeSpace.sm))
                            LifeText(
                                text = module.moduleName,
                                color = palette.text,
                                fontSize = LifeType.title,
                                fontWeight = LifeType.semiBold,
                                lineHeight = LifeType.titleLineHeight,
                                maxLines = 2,
                            )
                        }
                    }
                    Spacer(Modifier.height(LifeSpace.xs))
                    LifeText(
                        text = "ID: ${module.moduleId}",
                        color = palette.textMuted,
                        fontSize = LifeType.caption,
                        fontFamily = LifeType.mono,
                        maxLines = 1,
                    )
                    if (module.authors.isNotEmpty()) {
                        LifeText(
                            text = "$moduleAuthor: ${module.authors}",
                            color = palette.textMuted,
                            fontSize = LifeType.caption,
                            maxLines = 1,
                        )
                    }
                    if (module.summary.isNotEmpty()) {
                        Spacer(Modifier.height(LifeSpace.sm))
                        LifeText(
                            text = module.summary,
                            color = palette.textMuted,
                            fontSize = LifeType.body,
                            lineHeight = LifeType.bodyLineHeight,
                            maxLines = if (summaryExpanded) Int.MAX_VALUE else maxLinesLimit,
                            modifier = Modifier.clickable { summaryExpanded = !summaryExpanded },
                        )
                    }

                    RepoBadgesLife(module.metamodule, module.isScript, installState)
                    Spacer(Modifier.height(LifeSpace.sm))
                    Box(Modifier.fillMaxWidth().height(LifeSpace.hairline).background(palette.outline))
                    Spacer(Modifier.height(LifeSpace.sm))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm),
                    ) {
                        LifeText(
                            text = module.latestVersion,
                            color = palette.textMuted,
                            fontSize = LifeType.caption,
                            fontFamily = LifeType.mono,
                            maxLines = 1,
                        )
                        val stars = module.stars?.takeIf { it > 0 }
                        if (stars != null) {
                            LifeIcon(Icons.Rounded.Star, null, palette.textMuted, Modifier.size(16.dp))
                            LifeText(
                                text = formatStarCount(stars),
                                color = palette.textMuted,
                                fontSize = LifeType.caption,
                                fontFamily = LifeType.mono,
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        if (module.latestReleaseTime.isNotEmpty()) {
                            LifeText(
                                text = module.latestReleaseTime,
                                color = palette.textMuted,
                                fontSize = LifeType.caption,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RepoBadgesLife(
    metamodule: Boolean,
    isScript: Boolean,
    installState: RepoInstallState,
) {
    Spacer(Modifier.height(LifeSpace.sm))
    Row(horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm)) {
        if (metamodule) LifeStatusTag("META", tone = LifeTone.Info)
        if (isScript) LifeStatusTag(stringResource(R.string.module_repo_script_badge), tone = LifeTone.Warning)
        when (installState) {
            RepoInstallState.UPDATABLE -> LifeStatusTag(
                stringResource(R.string.module_repo_update_available),
                tone = LifeTone.Info,
            )
            RepoInstallState.INSTALLED -> LifeStatusTag(
                stringResource(R.string.module_repo_installed),
                tone = LifeTone.Success,
            )
            RepoInstallState.NONE -> Unit
        }
    }
}
