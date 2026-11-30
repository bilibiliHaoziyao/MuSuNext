package org.musu.next.ui.screen.safety

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.History
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeStatusTag
import org.musu.next.ui.component.life.LifeTag
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTone
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.viewmodel.SulogUiState

@Composable
internal fun SafetySectionTitle(text: String) {
    LifeText(
        text = text,
        color = LocalLifePalette.current.primary,
        fontSize = LifeType.caption,
        fontWeight = LifeType.semiBold,
        lineHeight = LifeType.captionLineHeight,
    )
}

@Composable
internal fun AuditStateCardLife(
    uiState: SulogUiState,
    actions: SafetyActions,
) {
    val palette = LocalLifePalette.current
    val stateLabel = stringResource(
        if (uiState.isSulogEnabled) R.string.safety_audit_enabled else R.string.safety_audit_disabled,
    )
    LifeCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeIcon(
                Icons.Rounded.HealthAndSafety,
                null,
                palette.primary,
                Modifier.size(LifeSpace.xxxl),
            )
            Spacer(Modifier.width(LifeSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                LifeText(
                    text = stateLabel,
                    color = palette.text,
                    fontSize = LifeType.title,
                    fontWeight = LifeType.semiBold,
                    lineHeight = LifeType.titleLineHeight,
                )
                LifeText(
                    text = stringResource(R.string.safety_audit_title),
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    lineHeight = LifeType.captionLineHeight,
                )
            }
            LifeStatusTag(
                text = stateLabel,
                tone = if (uiState.isSulogEnabled) LifeTone.Success else LifeTone.Danger,
            )
        }
        Spacer(Modifier.height(LifeSpace.sm))
        LifeText(
            text = stringResource(R.string.safety_audit_summary),
            color = palette.textMuted,
            fontSize = LifeType.caption,
            lineHeight = LifeType.captionLineHeight,
            maxLines = 3,
        )
        if (!uiState.isSulogEnabled) {
            Spacer(Modifier.height(LifeSpace.md))
            LifeButton(
                text = stringResource(R.string.safety_audit_enable),
                onClick = actions.onEnableSulog,
                style = LifeButtonStyle.Secondary,
            )
        }
    }
}

@Composable
internal fun AuditAppCardLife(stat: AuditAppStat) {
    val palette = LocalLifePalette.current
    LifeCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeIcon(Icons.Rounded.History, null, palette.primary, Modifier.size(LifeSpace.xl))
            Spacer(Modifier.width(LifeSpace.md))
            LifeText(
                text = stat.name,
                color = palette.text,
                fontSize = LifeType.title,
                fontWeight = LifeType.semiBold,
                lineHeight = LifeType.titleLineHeight,
                modifier = Modifier.weight(1f),
            )
            LifeTag(text = "${stat.total}", mono = true)
        }
        Spacer(Modifier.height(LifeSpace.xs))
        LifeText(
            text = auditTypeSummary(stat),
            color = palette.textMuted,
            fontSize = LifeType.caption,
            lineHeight = LifeType.captionLineHeight,
            maxLines = 2,
        )
        Row {
            if (stat.rootExecve > 0) {
                LifeTag(
                    text = "${stringResource(R.string.sulog_filter_root_execve)} ${stat.rootExecve}",
                    tone = LifeTone.Info,
                )
                Spacer(Modifier.width(LifeSpace.sm))
            }
            if (stat.sucompat > 0) {
                LifeTag(
                    text = "${stringResource(R.string.sulog_filter_sucompat)} ${stat.sucompat}",
                    tone = LifeTone.Warning,
                )
                Spacer(Modifier.width(LifeSpace.sm))
            }
            if (stat.ioctlGrantRoot > 0) {
                LifeTag(
                    text = "${stringResource(R.string.sulog_filter_ioctl_grant_root)} ${stat.ioctlGrantRoot}",
                    tone = LifeTone.Danger,
                )
            }
        }
    }
}
