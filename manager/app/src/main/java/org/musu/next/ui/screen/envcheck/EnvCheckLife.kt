package org.musu.next.ui.screen.envcheck

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeStatusTag
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTone
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life Design variant of [EnvCheckScreenMaterial]; state/actions are copied verbatim. */
@Composable
fun EnvCheckScreenLife(
    state: EnvCheckUiState,
    actions: EnvCheckActions,
) {
    val palette = LocalLifePalette.current
    val viewLabel = state.result?.takeIf { it.ok }?.let { envCheckViewLabel(it) }

    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(R.string.envcheck_title),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = LifeSpace.gutter,
                end = LifeSpace.gutter,
                top = LifeSpace.md,
                bottom = LifeSpace.xxl,
            ),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        ) {
            item(key = "intro") {
                LifeCard {
                    LifeText(
                        text = stringResource(R.string.envcheck_intro),
                        color = palette.textMuted,
                        fontSize = LifeType.body,
                        lineHeight = LifeType.bodyLineHeight,
                        maxLines = 12,
                    )
                    Spacer(Modifier.height(LifeSpace.lg))
                    LifeButton(
                        text = stringResource(
                            if (state.isChecking) R.string.envcheck_checking
                            else R.string.envcheck_start,
                        ),
                        onClick = actions.onCheck,
                        enabled = !state.isChecking,
                        icon = Icons.Filled.Refresh,
                    )
                }
            }

            state.errorMessage?.let { message ->
                item(key = "shell_error") {
                    LifeCard {
                        LifeText(
                            text = stringResource(R.string.envcheck_error_detail, message),
                            color = palette.danger,
                            fontSize = LifeType.body,
                            lineHeight = LifeType.bodyLineHeight,
                            maxLines = 12,
                        )
                    }
                }
            }

            val result = state.result
            if (result != null && !result.ok) {
                // Honest partial answer: never render this as "all safe".
                item(key = "backend_error") {
                    LifeCard {
                        LifeText(
                            text = stringResource(R.string.envcheck_error_title),
                            color = palette.danger,
                            fontSize = LifeType.title,
                            fontWeight = LifeType.semiBold,
                            lineHeight = LifeType.titleLineHeight,
                            maxLines = 2,
                        )
                        Spacer(Modifier.height(LifeSpace.sm))
                        LifeText(
                            text = stringResource(
                                R.string.envcheck_error_detail,
                                result.error ?: stringResource(R.string.envcheck_error_unknown),
                            ),
                            color = palette.text,
                            fontSize = LifeType.body,
                            lineHeight = LifeType.bodyLineHeight,
                            maxLines = 12,
                        )
                    }
                }
                if (result.partialItems.isNotEmpty()) {
                    item(key = "partial_title") {
                        LifeText(
                            text = stringResource(R.string.envcheck_partial_title),
                            color = palette.primary,
                            fontSize = LifeType.caption,
                            fontWeight = LifeType.semiBold,
                        )
                    }
                    items(result.partialItems, key = { "partial_${it.id}" }) { item ->
                        EnvCheckItemCardLife(item)
                    }
                }
            } else if (result != null) {
                if (viewLabel != null) {
                    item(key = "view") {
                        LifeText(
                            text = viewLabel,
                            color = palette.textMuted,
                            fontSize = LifeType.caption,
                            fontFamily = LifeType.mono,
                            maxLines = 2,
                        )
                    }
                }

                if (result.items.isEmpty()) {
                    item(key = "empty_items") {
                        LifeCard {
                            LifeText(
                                text = stringResource(R.string.envcheck_empty),
                                color = palette.textMuted,
                                fontSize = LifeType.body,
                            )
                        }
                    }
                } else {
                    items(result.items, key = { it.id }) { item ->
                        EnvCheckItemCardLife(item)
                    }
                }

                item(key = "summary") {
                    LifeCard {
                        LifeText(
                            text = stringResource(R.string.envcheck_exposed_count, result.effectiveExposedCount),
                            color = if (result.effectiveExposedCount > 0) palette.danger else palette.primary,
                            fontSize = LifeType.title,
                            fontWeight = LifeType.semiBold,
                            lineHeight = LifeType.titleLineHeight,
                            fontFamily = LifeType.mono,
                            maxLines = 1,
                        )
                        result.checkedAt?.let { checkedAt ->
                            Spacer(Modifier.height(LifeSpace.sm))
                            LifeText(
                                text = stringResource(R.string.envcheck_checked_at, checkedAt),
                                color = palette.textMuted,
                                fontSize = LifeType.caption,
                                fontFamily = LifeType.mono,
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
private fun EnvCheckItemCardLife(item: EnvCheckItem) {
    val palette = LocalLifePalette.current
    val (color, tone) = when (item.exposed) {
        true -> palette.danger to LifeTone.Danger
        false -> palette.success to LifeTone.Success
        null -> palette.textMuted to LifeTone.Neutral
    }
    val icon = when (item.exposed) {
        true -> Icons.Filled.Warning
        false -> Icons.Filled.CheckCircle
        null -> Icons.AutoMirrored.Filled.HelpOutline
    }

    LifeCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LifeIcon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(LifeSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                LifeText(
                    text = item.label,
                    color = palette.text,
                    fontSize = LifeType.title,
                    fontWeight = LifeType.semiBold,
                    lineHeight = LifeType.titleLineHeight,
                    maxLines = 2,
                )
                if (item.detail != null) {
                    Spacer(Modifier.height(LifeSpace.xs))
                    LifeText(
                        text = item.detail,
                        color = palette.textMuted,
                        fontSize = LifeType.caption,
                        lineHeight = LifeType.captionLineHeight,
                        maxLines = 6,
                    )
                }
            }
            Spacer(Modifier.width(LifeSpace.sm))
            LifeStatusTag(text = envCheckStatusLabel(item.exposed), tone = tone, icon = icon)
        }
    }
}
