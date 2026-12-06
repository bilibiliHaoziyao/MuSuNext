package org.musu.next.ui.screen.dynamicmanagers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeSwitch
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

@Composable
internal fun DynamicManagersLife(
    state: DynamicManagersUiState,
    actions: DynamicManagersActions,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(
                if (state.picking) R.string.dynamic_managers_pick_app
                else R.string.dynamic_managers_title
            ),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            onNavigationClick = { if (state.picking) actions.onCancelPicking() else actions.onBack() },
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = LifeSpace.gutter,
                end = LifeSpace.gutter,
                top = LifeSpace.md,
                bottom = LifeSpace.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        ) {
            if (state.picking) {
                if (state.apps.isEmpty()) {
                    item { LifeHint(stringResource(R.string.dynamic_managers_no_apps)) }
                }
                items(state.apps, key = { it.packageName }) { app ->
                    LifeCard {
                        LifeListItem(
                            title = app.label,
                            subtitle = app.packageName,
                            onClick = { if (!state.busy) actions.onPick(app) },
                            showDivider = false,
                        )
                    }
                }
            } else {
                item {
                    LifeCard {
                        Column(modifier = Modifier.padding(LifeSpace.md)) {
                            LifeText(
                                text = stringResource(R.string.dynamic_managers_summary),
                                color = LocalLifePalette.current.textMuted,
                                fontSize = LifeType.body,
                                lineHeight = LifeType.bodyLineHeight,
                                maxLines = 6,
                            )
                        }
                    }
                }
                item {
                    LifeCard {
                        LifeSwitch(
                            checked = state.enabled,
                            onCheckedChange = { if (!state.toggling) actions.onSetEnabled(it) },
                            label = stringResource(R.string.dynamic_managers_enabled),
                        )
                    }
                }
                if (state.error != null) {
                    item { LifeHint(stringResource(R.string.dynamic_managers_error, state.error)) }
                }
                if (state.busy) {
                    item { LifeHint(stringResource(R.string.dynamic_managers_busy)) }
                }
                if (state.entries.isEmpty() && !state.busy && state.loaded) {
                    item { LifeHint(stringResource(R.string.dynamic_managers_empty)) }
                } else if (state.entries.isNotEmpty()) {
                    items(state.entries, key = { it.packageName }) { entry ->
                        LifeCard {
                            LifeListItem(
                                title = entry.packageName,
                                subtitle = stringResource(
                                    R.string.dynamic_managers_cert_prefix,
                                    entry.certSize,
                                    entry.hash.take(12),
                                ),
                                trailing = {
                                    LifeButton(
                                        text = stringResource(R.string.dynamic_managers_remove),
                                        onClick = { if (!state.busy) actions.onRemove(entry.packageName) },
                                    )
                                },
                                showDivider = false,
                            )
                        }
                    }
                }
                item {
                    LifeButton(
                        text = stringResource(R.string.dynamic_managers_add),
                        onClick = actions.onStartPicking,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun LifeHint(text: String) {
    Spacer(Modifier.height(0.dp))
    LifeCard {
        Column(modifier = Modifier.padding(LifeSpace.md)) {
            LifeText(
                text = text,
                color = LocalLifePalette.current.textMuted,
                fontSize = LifeType.body,
                maxLines = 4,
            )
        }
    }
}
