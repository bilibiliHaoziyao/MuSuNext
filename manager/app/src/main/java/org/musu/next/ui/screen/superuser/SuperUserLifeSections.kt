package org.musu.next.ui.screen.superuser

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.data.model.AppInfo
import org.musu.next.ui.component.AppIconImage
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeTag
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTone
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.ownerNameForUid

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun LifeGroupItem(
    group: GroupedApps,
    selected: Boolean,
    onToggleExpand: () -> Unit,
    onClickPrimary: () -> Unit,
) {
    val palette = LocalLifePalette.current
    val multi = group.apps.size > 1
    val title = if (multi) ownerNameForUid(group.uid) else group.primary.label
    val summary = if (multi) {
        stringResource(R.string.group_contains_apps, group.apps.size)
    } else {
        group.primary.displayIdentifier
    }
    val tags = buildList {
        if (group.anyAllowSu) add(LifeTagData("ROOT", LifeTone.Danger, mono = true))
        if (group.shouldUmount) add(LifeTagData("UMOUNT", LifeTone.Warning, mono = true))
        if (group.anyCustom) add(LifeTagData("CUSTOM", LifeTone.Success, mono = true))
        val userId = group.uid / 100000
        if (userId != 0) add(LifeTagData("USER $userId", LifeTone.Neutral, mono = true))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClickPrimary,
                onLongClick = if (multi) onToggleExpand else null,
            )
            .padding(vertical = LifeSpace.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIconImage(
                packageInfo = group.primary.packageInfo,
                label = group.primary.label,
                modifier = Modifier.size(48.dp),
            )
            Spacer(Modifier.width(LifeSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                LifeText(
                    text = title,
                    color = palette.text,
                    fontSize = LifeType.body,
                    fontWeight = LifeType.semiBold,
                    lineHeight = LifeType.bodyLineHeight,
                    maxLines = 1,
                )
                LifeText(
                    text = summary,
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    fontFamily = LifeType.mono,
                    lineHeight = LifeType.captionLineHeight,
                    maxLines = 1,
                )
            }
            if (multi) {
                Spacer(Modifier.width(LifeSpace.sm))
                LifeIcon(
                    if (selected) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    null,
                    palette.textMuted,
                    Modifier.size(LifeSpace.xl),
                )
            }
        }
        if (tags.isNotEmpty()) {
            Spacer(Modifier.height(LifeSpace.xs))
            Row {
                tags.forEachIndexed { index, tag ->
                    if (index > 0) Spacer(Modifier.width(LifeSpace.sm))
                    LifeTag(text = tag.label, tone = tag.tone, mono = tag.mono)
                }
            }
        }
    }
}

@Composable
internal fun LifeSimpleAppItem(
    app: AppInfo,
    matched: Boolean = false,
    onNavigate: () -> Unit,
) {
    val palette = LocalLifePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onNavigate)
            .padding(horizontal = LifeSpace.md, vertical = LifeSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconImage(
            packageInfo = app.packageInfo,
            label = app.label,
            modifier = Modifier.size(40.dp),
        )
        Spacer(Modifier.width(LifeSpace.md))
        Column(modifier = Modifier.weight(1f)) {
            LifeText(
                text = app.label,
                color = if (matched) palette.primary else palette.text,
                fontSize = LifeType.caption,
                maxLines = 1,
            )
            LifeText(
                text = app.displayIdentifier,
                color = palette.textMuted,
                fontSize = LifeType.meta,
                fontFamily = LifeType.mono,
                maxLines = 1,
            )
        }
    }
}

private data class LifeTagData(
    val label: String,
    val tone: LifeTone,
    val mono: Boolean = false,
)
