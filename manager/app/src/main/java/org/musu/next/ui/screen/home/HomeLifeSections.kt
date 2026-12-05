package org.musu.next.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Tag
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.WarningLevel
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Warning card with semantic tint; onClick mirrors the Material TonalCard behaviour. */
@Composable
internal fun WarningCardLife(
    message: String,
    level: WarningLevel = WarningLevel.Error,
    onClick: (() -> Unit)? = null,
) {
    val palette = LocalLifePalette.current
    val (container, content) = when (level) {
        WarningLevel.Error -> palette.dangerBg to palette.danger
        WarningLevel.Notice -> palette.infoBg to palette.info
    }
    val shape = RoundedCornerShape(LifeRadius.r12)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(container, shape)
            .border(LifeSpace.hairline, palette.outline, shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = LifeSpace.cardPadding, vertical = LifeSpace.md),
    ) {
        LifeText(
            text = message,
            color = content,
            fontSize = LifeType.body,
            lineHeight = LifeType.bodyLineHeight,
        )
    }
}

@Composable
internal fun LifeSupportLinks(onOpenUrl: (String) -> Unit) {
    val learnMoreUrl = stringResource(R.string.home_learn_kernelsu_url)
    LifeCard {
        LifeListItem(
            title = stringResource(R.string.home_learn_kernelsu),
            subtitle = stringResource(R.string.home_click_to_learn_kernelsu),
            icon = Icons.AutoMirrored.Filled.MenuBook,
            onClick = { onOpenUrl(learnMoreUrl) },
            showChevron = true,
            showDivider = false,
        )
    }
}

@Composable
internal fun LifeInfoCard(systemInfo: SystemInfo) {
    val selinuxDisplay = when (systemInfo.selinuxStatus) {
        "Enforcing" -> stringResource(R.string.selinux_status_enforcing)
        "Permissive" -> stringResource(R.string.selinux_status_permissive)
        "Disabled" -> stringResource(R.string.selinux_status_disabled)
        else -> stringResource(R.string.selinux_status_unknown)
    }
    val seccompDisplay = when (systemInfo.seccompStatus) {
        -1 -> stringResource(R.string.seccomp_status_not_supported)
        0 -> stringResource(R.string.seccomp_status_disabled)
        1 -> stringResource(R.string.seccomp_status_strict)
        2 -> stringResource(R.string.seccomp_status_filter)
        else -> stringResource(R.string.seccomp_status_unknown)
    }

    Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(LifeSpace.md)) {
        InfoGroup(
            rows = listOf(
                InfoRow(Icons.Filled.Tag, stringResource(R.string.home_manager_version), systemInfo.managerVersion),
                InfoRow(Icons.Filled.DeveloperBoard, stringResource(R.string.home_kernel), systemInfo.kernelVersion),
                InfoRow(Icons.Filled.Smartphone, stringResource(R.string.home_device_model), systemInfo.deviceModel),
                InfoRow(Icons.Filled.Fingerprint, stringResource(R.string.home_fingerprint), systemInfo.fingerprint),
            ),
        )
        InfoGroup(
            rows = listOf(
                InfoRow(Icons.Filled.Security, stringResource(R.string.home_selinux_status), selinuxDisplay),
                InfoRow(Icons.Filled.FilterList, stringResource(R.string.home_seccomp_status), seccompDisplay),
            ),
        )
    }
}

private data class InfoRow(val icon: androidx.compose.ui.graphics.vector.ImageVector, val label: String, val content: String)

@Composable
private fun InfoGroup(rows: List<InfoRow>) {
    LifeCard {
        rows.forEachIndexed { index, row ->
            InfoItem(icon = row.icon, label = row.label, content = row.content, showDivider = index != rows.lastIndex)
        }
    }
}

@Composable
private fun InfoItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    content: String,
    showDivider: Boolean,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(vertical = LifeSpace.sm)) {
            LifeIcon(icon, null, LocalLifePalette.current.textMuted, Modifier.size(20.dp))
            Spacer(Modifier.width(LifeSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                LifeText(text = label, color = LocalLifePalette.current.text, fontSize = LifeType.body)
                LifeText(
                    text = content,
                    color = LocalLifePalette.current.textMuted,
                    fontSize = LifeType.caption,
                    lineHeight = LifeType.captionLineHeight,
                    maxLines = 2,
                )
            }
        }
        if (showDivider) {
            Box(Modifier.fillMaxWidth().height(LifeSpace.hairline).background(LocalLifePalette.current.outline))
        }
    }
}
