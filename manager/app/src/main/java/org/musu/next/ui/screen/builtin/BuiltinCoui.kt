package org.musu.next.ui.screen.builtin

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiDialogActions
import org.musu.next.ui.component.coui.CouiDialogFrame
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiStatusTag
import org.musu.next.ui.component.coui.CouiSwitch
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.CouiTone
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI variant of [BuiltinScreenMaterial]. Section order, wording and actions are shared. */
@Composable
fun BuiltinScreenCoui(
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

    Column(modifier = Modifier.fillMaxSize().background(LocalCouiPalette.current.background)) {
        CouiTopBar(
            title = title,
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CouiSpace.pageGutter),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.md),
        ) {
            CouiListItem(
                title = title,
                subtitle = builtinSummaryText(component),
                icon = component.id.couiIcon(),
                trailing = {
                    CouiSwitch(
                        checked = component.checked,
                        onCheckedChange = actions.onSetEnabled,
                        enabled = component.canToggle,
                    )
                },
                showDivider = true,
            )
            if (component.phase == BuiltinPhase.BlockedByOther && !component.toggling) {
                CouiButton(
                    text = stringResource(R.string.builtin_conflict_force_enable),
                    onClick = actions.onForceEnable,
                    style = CouiButtonStyle.Secondary,
                )
            }

            SectionTitle(text = stringResource(R.string.builtin_section_status))
            if (component.phase == BuiltinPhase.Probing) {
                StatusSkeletonCoui()
            } else {
                statusRows.forEach { row -> StatusRowCoui(row, component) }
            }

            notice?.let { NoticeCardCoui(it, actions) }

            SectionTitle(text = stringResource(R.string.builtin_section_detail))
            detailRows.forEach { row -> DetailRowCoui(row, actions) }
            Spacer(Modifier.height(CouiSpace.xl))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    CouiText(
        text = text,
        color = LocalCouiPalette.current.textMuted,
        fontSize = CouiType.body,
        fontWeight = CouiType.medium,
        modifier = Modifier.padding(top = CouiSpace.sm),
        maxLines = 1,
    )
}

@Composable
private fun StatusRowCoui(
    row: BuiltinRow,
    component: BuiltinComponent,
) {
    val palette = LocalCouiPalette.current
    val tagLabel = builtinTagLabelRes(component.phase)?.let { stringResource(it) }
    val value = row.value
    CouiListItem(
        title = row.title,
        subtitle = row.hint,
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (value != null) {
                    CouiText(
                        text = value,
                        color = if (row.valueIsError) palette.errorText else palette.textMutedOnSurface,
                        fontSize = CouiType.caption,
                        maxLines = 1,
                    )
                }
                if (row.showTag && tagLabel != null) {
                    Spacer(Modifier.width(CouiSpace.sm))
                    CouiStatusTag(text = tagLabel, tone = builtinTagTone(component.phase))
                }
            }
        },
        showDivider = true,
    )
}

@Composable
private fun DetailRowCoui(
    row: BuiltinRow,
    actions: BuiltinActions,
) {
    val linkUrl = row.linkUrl
    CouiListItem(
        title = row.title,
        subtitle = row.hint,
        value = row.value,
        trailing = if (linkUrl != null) {
            {
                CouiButton(
                    text = stringResource(R.string.builtin_detail_upstream),
                    onClick = { actions.onOpenLink(linkUrl) },
                    style = CouiButtonStyle.Ghost,
                    icon = Icons.Outlined.Link,
                )
            }
        } else {
            null
        },
        showDivider = true,
    )
}

@Composable
private fun NoticeCardCoui(
    notice: BuiltinNotice,
    actions: BuiltinActions,
) {
    val palette = LocalCouiPalette.current
    val (background, foreground) = when (notice.level) {
        WarningLevel.Error -> palette.dangerBg to palette.dangerText
        WarningLevel.Notice -> palette.infoBg to palette.infoText
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(CouiRadius.r12))
            .padding(CouiSpace.cardPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CouiText(
            text = notice.message,
            color = foreground,
            fontSize = CouiType.body,
            lineHeight = CouiType.bodyLineHeight,
            modifier = Modifier.weight(1f),
            maxLines = 4,
        )
        val label = notice.actionLabel
        if (label != null) {
            Spacer(Modifier.width(CouiSpace.sm))
            CouiButton(
                text = label,
                onClick = { notice.action.dispatch(actions) },
                style = CouiButtonStyle.Ghost,
            )
        }
    }
}

@Composable
private fun StatusSkeletonCoui() {
    val palette = LocalCouiPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.bar, RoundedCornerShape(CouiRadius.r12))
            .padding(CouiSpace.cardPadding),
        verticalArrangement = Arrangement.spacedBy(CouiSpace.sm),
    ) {
        listOf(0.5f, 0.35f, 0.7f).forEach { fraction ->
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(CouiSpace.lg)
                    .background(palette.dividerOnSurface, RoundedCornerShape(CouiRadius.r4)),
            )
        }
    }
}

@Composable
fun BuiltinForceDialogCoui(
    component: BuiltinComponent,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val owner = listOfNotNull(
        component.conflictName?.takeIf { it.isNotBlank() },
        component.conflictVersion?.takeIf { it.isNotBlank() },
    ).joinToString(" ").ifBlank { stringResource(R.string.builtin_value_missing) }
    CouiDialogFrame(
        visible = true,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.builtin_force_dialog_title),
    ) {
        CouiText(
            text = stringResource(R.string.builtin_force_dialog_message, owner),
            color = LocalCouiPalette.current.textMutedOnSurface,
            fontSize = CouiType.body,
            lineHeight = CouiType.bodyLineHeight,
            maxLines = 6,
        )
        CouiDialogActions(
            confirmText = stringResource(R.string.builtin_force_dialog_confirm),
            onConfirm = onConfirm,
            confirmDestructive = true,
            dismissText = stringResource(R.string.builtin_force_dialog_cancel),
            onDismiss = onDismiss,
        )
    }
}

private fun builtinTagTone(phase: BuiltinPhase): CouiTone = when (phase) {
    BuiltinPhase.Failed, BuiltinPhase.BlockedByOther -> CouiTone.Danger
    BuiltinPhase.PendingEnable, BuiltinPhase.PendingDisable -> CouiTone.Warning
    BuiltinPhase.Active -> CouiTone.Success
    else -> CouiTone.Neutral
}

private fun BuiltinComponentId.couiIcon(): ImageVector = when (this) {
    BuiltinComponentId.Zygisk -> Icons.Filled.Memory
    BuiltinComponentId.Metamodule -> Icons.Filled.Layers
}
