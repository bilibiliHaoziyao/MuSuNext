package org.musu.next.ui.screen.sulog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeTag
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTone
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

@Composable
internal fun SulogStatusSectionLife(state: SulogScreenState, actions: SulogActions) {
    when (state.sulogStatus) {
        "unsupported" -> SulogWarningCard(stringResource(R.string.sulog_unsupported_title))
        "managed" -> SulogWarningCard(stringResource(R.string.feature_status_managed_summary))
        "forced" -> SulogWarningCard(stringResource(R.string.feature_status_forced_summary))
        "supported" if !state.isSulogEnabled -> SulogWarningCard(
            text = stringResource(R.string.sulog_disabled_title),
            action = {
                LifeButton(
                    text = stringResource(R.string.sulog_enable_action),
                    onClick = actions.onEnableSulog,
                    style = LifeButtonStyle.Destructive,
                )
            },
        )

        else -> Unit
    }
}

@Composable
private fun SulogWarningCard(
    text: String,
    action: (@Composable () -> Unit)? = null,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r12)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.dangerBg, shape)
            .border(LifeSpace.hairline, palette.outline, shape)
            .padding(LifeSpace.cardPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LifeText(
            text = text,
            color = palette.danger,
            fontSize = LifeType.body,
            lineHeight = LifeType.bodyLineHeight,
            modifier = Modifier.weight(1f),
            maxLines = 3,
        )
        if (action != null) {
            Spacer(Modifier.width(LifeSpace.sm))
            action()
        }
    }
}

@Composable
internal fun SulogFileSelectorLife(
    items: List<String>,
    selectedIndex: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val current = items.getOrNull(selectedIndex)
    LifeListItem(
        title = stringResource(R.string.sulog_log_files),
        value = if (items.isEmpty()) stringResource(R.string.safety_empty) else current.orEmpty(),
        onClick = if (items.isNotEmpty()) onToggle else null,
        showChevron = items.isNotEmpty(),
        enabled = items.isNotEmpty(),
    )
    if (expanded) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.xs)
                .background(LocalLifePalette.current.surfaceAlt, RoundedCornerShape(LifeRadius.r12)),
        ) {
            items.forEachIndexed { index, label ->
                LifeMenuOptionLife(label, index == selectedIndex) { onSelect(index) }
            }
        }
    }
}

@Composable
internal fun SulogEntryCardLife(
    entry: org.musu.next.ui.util.SulogEntry,
    onClick: () -> Unit,
) {
    val palette = LocalLifePalette.current
    LifeCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeText(
                text = sulogEntryTitle(entry),
                color = palette.text,
                fontSize = LifeType.body,
                fontWeight = LifeType.semiBold,
                lineHeight = LifeType.bodyLineHeight,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            val status = sulogEntryStatus(entry)
            if (status != null) {
                Spacer(Modifier.width(LifeSpace.sm))
                LifeTag(text = status, mono = true)
            }
        }
        sulogEntryDescription(entry)?.let { description ->
            Spacer(Modifier.height(LifeSpace.xs))
            LifeText(
                text = description,
                color = palette.textMuted,
                fontSize = LifeType.caption,
                lineHeight = LifeType.captionLineHeight,
                maxLines = 2,
            )
        }
        entry.timestampText?.let { timestamp ->
            Spacer(Modifier.height(LifeSpace.xs))
            LifeText(
                text = timestamp,
                color = palette.textMuted,
                fontSize = LifeType.meta,
                fontFamily = LifeType.mono,
                maxLines = 1,
            )
        }
        val tags = sulogEntrySummaryTags(entry)
        if (tags.isNotEmpty()) {
            Spacer(Modifier.height(LifeSpace.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm)) {
                val tones = listOf(LifeTone.Info, LifeTone.Warning, LifeTone.Success)
                tags.forEachIndexed { index, tag ->
                    LifeTag(text = tag, tone = tones[index % tones.size])
                }
            }
        }
    }
}

@Composable
internal fun SulogMessageCardLife(
    modifier: Modifier,
    title: String,
    summary: String? = null,
) {
    val palette = LocalLifePalette.current
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LifeText(text = title, color = palette.textMuted, fontSize = LifeType.body, maxLines = 2)
            if (summary != null) {
                Spacer(Modifier.height(LifeSpace.xs))
                LifeText(
                    text = summary,
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    lineHeight = LifeType.captionLineHeight,
                    maxLines = 3,
                )
            }
        }
    }
}

