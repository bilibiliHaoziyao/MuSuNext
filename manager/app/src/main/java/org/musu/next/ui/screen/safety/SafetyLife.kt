package org.musu.next.ui.screen.safety

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import org.musu.next.R
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.viewmodel.SulogUiState

/** Life Design variant of [SafetyEntryMaterial]; state text and actions are copied verbatim. */
@Composable
fun SafetyEntryLife(
    auditStatus: String,
    envStatus: String,
    actions: SafetyEntryActions,
    bottomInnerPadding: Dp,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(title = stringResource(R.string.safety))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = LifeSpace.gutter,
                vertical = LifeSpace.sm,
            ),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        ) {
            item(key = "intro") {
                LifeText(
                    text = stringResource(R.string.safety_entry_desc),
                    color = LocalLifePalette.current.textMuted,
                    fontSize = LifeType.body,
                    lineHeight = LifeType.bodyLineHeight,
                    maxLines = 5,
                )
            }
            item(key = "audit") {
                SafetyEntryCardLife(
                    icon = Icons.Rounded.History,
                    title = stringResource(R.string.safety_entry_audit_title),
                    summary = stringResource(R.string.safety_entry_audit_summary),
                    status = auditStatus,
                    onClick = actions.onOpenAudit,
                )
            }
            item(key = "envcheck") {
                SafetyEntryCardLife(
                    icon = Icons.Rounded.VisibilityOff,
                    title = stringResource(R.string.safety_entry_env_title),
                    summary = stringResource(R.string.safety_entry_env_summary),
                    status = envStatus,
                    onClick = actions.onOpenEnvCheck,
                )
            }
            item(key = "bottom") {
                Spacer(Modifier.height(bottomInnerPadding + LifeSpace.lg))
            }
        }
    }
}

@Composable
private fun SafetyEntryCardLife(
    icon: ImageVector,
    title: String,
    summary: String,
    status: String,
    onClick: () -> Unit,
) {
    val palette = LocalLifePalette.current
    LifeCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeIcon(icon, null, palette.primary, Modifier.size(LifeSpace.xxxl))
            Spacer(Modifier.size(LifeSpace.lg))
            Column(modifier = Modifier.weight(1f)) {
                LifeText(
                    text = title,
                    color = palette.text,
                    fontSize = LifeType.title,
                    fontWeight = LifeType.semiBold,
                    lineHeight = LifeType.titleLineHeight,
                )
                LifeText(
                    text = summary,
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    lineHeight = LifeType.captionLineHeight,
                    maxLines = 2,
                )
                Spacer(Modifier.height(LifeSpace.sm))
                LifeText(
                    text = status,
                    color = palette.primary,
                    fontSize = LifeType.meta,
                    lineHeight = LifeType.metaLineHeight,
                    maxLines = 2,
                )
            }
            Spacer(Modifier.width(LifeSpace.sm))
            LifeIcon(
                Icons.AutoMirrored.Rounded.ArrowForward,
                null,
                palette.textMuted,
                Modifier.size(LifeSpace.xl),
            )
        }
    }
}

/** Life Design variant of [SafetyAuditMaterial]; aggregation helper and actions are shared. */
@Composable
fun SafetyAuditLife(
    uiState: SulogUiState,
    actions: SafetyActions,
) {
    val listState = rememberLazyListState()
    val stats = remember(uiState.entries) { aggregateAuditStats(uiState.entries) }
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(R.string.safety_audit_title),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                Box(
                    modifier = Modifier
                        .size(LifeSpace.touchTarget)
                        .clickable { actions.onRefresh() },
                    contentAlignment = Alignment.Center,
                ) {
                    LifeIcon(
                        Icons.Rounded.Refresh,
                        stringResource(R.string.refresh_refresh),
                        LocalLifePalette.current.text,
                        Modifier.size(LifeSpace.xl),
                    )
                }
            },
        )
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                horizontal = LifeSpace.gutter,
                vertical = LifeSpace.sm,
            ),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        ) {
            item(key = "audit_state") {
                AuditStateCardLife(uiState = uiState, actions = actions)
            }
            if (stats.isEmpty()) {
                if (!uiState.isLoading) {
                    item(key = "empty") {
                        LifeCard {
                            LifeText(
                                text = stringResource(R.string.safety_empty),
                                color = LocalLifePalette.current.textMuted,
                                fontSize = LifeType.body,
                                lineHeight = LifeType.bodyLineHeight,
                                maxLines = 3,
                            )
                        }
                    }
                }
            } else {
                item(key = "by_app_title") {
                    SafetySectionTitle(text = stringResource(R.string.safety_by_app))
                }
                items(stats, key = { it.name }) { stat ->
                    AuditAppCardLife(stat = stat)
                }
            }
            item(key = "full_log") {
                LifeListItem(
                    title = stringResource(R.string.safety_view_full_log),
                    icon = Icons.Rounded.HealthAndSafety,
                    onClick = actions.onOpenFullLog,
                    showChevron = true,
                )
            }
            item(key = "bottom") {
                Spacer(Modifier.height(LifeSpace.xxl))
            }
        }
    }
}
