package org.musu.next.ui.screen.builtin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.outlined.Link
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.data.model.BuiltinComponent
import org.musu.next.data.model.BuiltinComponentId
import org.musu.next.data.model.BuiltinPhase
import org.musu.next.ui.component.WarningLevel
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeStatusTag
import org.musu.next.ui.component.life.LifeSwitch
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTone
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life Design variant of [BuiltinScreenMaterial]. Section order (switch → status → conflict →
 * detail), wording and actions are shared helpers; only the containers use Life tokens/components.
 */
@Composable
fun BuiltinScreenLife(
    component: BuiltinComponent,
    actions: BuiltinActions,
) {
    val title = builtinTitleText(component.id)
    val statusRows = if (component.phase == BuiltinPhase.Probing) {
        emptyList()
    } else {
        builtinStatusRows(component)
    }
    val detailRows = builtinDetailRows(component)
    val notice = builtinNotice(component)

    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = title,
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LifeSpace.gutter),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        ) {
            // A. The only switch of the page (icon + title + summary + switch).
            LifeListItem(
                title = title,
                subtitle = builtinSummaryText(component),
                icon = component.id.lifeIcon(),
                trailing = {
                    LifeSwitch(
                        checked = component.checked,
                        onCheckedChange = actions.onSetEnabled,
                        enabled = component.canToggle,
                    )
                },
            )
            if (component.phase == BuiltinPhase.BlockedByOther && !component.toggling) {
                LifeButton(
                    text = stringResource(R.string.builtin_conflict_force_enable),
                    onClick = actions.onForceEnable,
                    style = LifeButtonStyle.Secondary,
                )
            }

            // B. Status.
            SectionTitle(text = stringResource(R.string.builtin_section_status))
            if (component.phase == BuiltinPhase.Probing) {
                StatusSkeletonLife()
            } else {
                statusRows.forEach { row -> StatusRowLife(row, component) }
            }

            // C. Conflict, between status and detail, only when there is something to say.
            notice?.let { NoticeCardLife(it, actions) }

            // D. Details.
            SectionTitle(text = stringResource(R.string.builtin_section_detail))
            detailRows.forEach { row -> DetailRowLife(row, actions) }
            Spacer(Modifier.height(LifeSpace.xxl))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    LifeText(
        text = text,
        color = LocalLifePalette.current.textMuted,
        fontSize = LifeType.caption,
        fontWeight = LifeType.semiBold,
        modifier = Modifier.padding(top = LifeSpace.sm),
    )
}

@Composable
private fun StatusRowLife(
    row: BuiltinRow,
    component: BuiltinComponent,
) {
    val palette = LocalLifePalette.current
    val tagLabel = builtinTagLabelRes(component.phase)?.let { stringResource(it) }
    val value = row.value
    LifeListItem(
        title = row.title,
        subtitle = row.hint,
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value != null) {
                    LifeText(
                        text = value,
                        color = if (row.valueIsError) palette.danger else palette.textMuted,
                        fontSize = LifeType.meta,
                        maxLines = 1,
                    )
                }
                if (row.showTag && tagLabel != null) {
                    Spacer(Modifier.width(LifeSpace.sm))
                    LifeStatusTag(text = tagLabel, tone = builtinTagTone(component.phase))
                }
            }
        },
    )
}

@Composable
private fun DetailRowLife(
    row: BuiltinRow,
    actions: BuiltinActions,
) {
    val linkUrl = row.linkUrl
    LifeListItem(
        title = row.title,
        subtitle = row.hint,
        value = row.value,
        trailing = if (linkUrl != null) {
            {
                LifeButton(
                    text = stringResource(R.string.builtin_detail_upstream),
                    onClick = { actions.onOpenLink(linkUrl) },
                    style = LifeButtonStyle.Ghost,
                    icon = Icons.Outlined.Link,
                )
            }
        } else {
            null
        },
    )
}

@Composable
private fun NoticeCardLife(
    notice: BuiltinNotice,
    actions: BuiltinActions,
) {
    val palette = LocalLifePalette.current
    val (background, foreground) = when (notice.level) {
        WarningLevel.Error -> palette.dangerBg to palette.danger
        WarningLevel.Notice -> palette.infoBg to palette.info
    }
    val shape = RoundedCornerShape(LifeRadius.r12)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background, shape)
            .border(LifeSpace.hairline, palette.outline, shape)
            .padding(LifeSpace.cardPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LifeText(
            text = notice.message,
            color = foreground,
            fontSize = LifeType.body,
            modifier = Modifier.weight(1f),
            maxLines = 4,
        )
        val label = notice.actionLabel
        if (label != null) {
            Spacer(Modifier.width(LifeSpace.sm))
            LifeButton(
                text = label,
                onClick = { notice.action.dispatch(actions) },
                style = LifeButtonStyle.Ghost,
            )
        }
    }
}

/** Three static bars: the only loading state of the page, using Life outline tokens. */
@Composable
private fun StatusSkeletonLife() {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r12)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.surfaceAlt, shape)
            .border(LifeSpace.hairline, palette.outline, shape)
            .padding(LifeSpace.cardPadding),
        verticalArrangement = Arrangement.spacedBy(LifeSpace.sm),
    ) {
        listOf(0.5f, 0.35f, 0.7f).forEach { fraction ->
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(LifeSpace.lg)
                    .background(palette.outline, RoundedCornerShape(LifeRadius.r4)),
            )
        }
    }
}

private fun builtinTagTone(phase: BuiltinPhase): LifeTone = when (phase) {
    BuiltinPhase.Failed, BuiltinPhase.BlockedByOther -> LifeTone.Danger
    BuiltinPhase.PendingEnable, BuiltinPhase.PendingDisable -> LifeTone.Warning
    BuiltinPhase.Active -> LifeTone.Success
    else -> LifeTone.Neutral
}

private fun BuiltinComponentId.lifeIcon(): ImageVector = when (this) {
    BuiltinComponentId.Zygisk -> Icons.Filled.Memory
    BuiltinComponentId.Metamodule -> Icons.Filled.Layers
}
