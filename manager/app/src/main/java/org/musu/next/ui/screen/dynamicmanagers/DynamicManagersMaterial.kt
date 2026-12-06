package org.musu.next.ui.screen.dynamicmanagers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.material.ExpressiveScaffold
import org.musu.next.ui.component.material.SegmentedColumn
import org.musu.next.ui.component.material.SegmentedListItem
import org.musu.next.ui.component.material.TonalCard
import org.musu.next.ui.component.material.TopBarBackButton
import org.musu.next.ui.component.material.expressiveTopAppBarColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DynamicManagersMaterial(
    state: DynamicManagersUiState,
    actions: DynamicManagersActions,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    ExpressiveScaffold(
        topBar = {
            LargeFlexibleTopAppBar(
                title = {
                    Text(
                        text = stringResource(
                            if (state.picking) R.string.dynamic_managers_pick_app
                            else R.string.dynamic_managers_title
                        )
                    )
                },
                navigationIcon = {
                    TopBarBackButton(
                        onClick = { if (state.picking) actions.onCancelPicking() else actions.onBack() }
                    )
                },
                colors = expressiveTopAppBarColors(),
                windowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                scrollBehavior = scrollBehavior,
            )
        },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = padding.calculateTopPadding() + 12.dp,
                bottom = 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.picking) {
                item {
                    if (state.apps.isEmpty()) {
                        EmptyHint(stringResource(R.string.dynamic_managers_no_apps))
                    }
                }
                items(state.apps, key = { it.packageName }) { app ->
                    SegmentedColumn(modifier = Modifier.fillMaxWidth()) {
                        item {
                            SegmentedListItem(
                                onClick = { if (!state.busy) actions.onPick(app) },
                                headlineContent = { Text(app.label) },
                                supportingContent = { Text(app.packageName) },
                            )
                        }
                    }
                }
            } else {
                item {
                    TonalCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.dynamic_managers_title),
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.dynamic_managers_summary),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                item {
                    SegmentedColumn(modifier = Modifier.fillMaxWidth()) {
                        item {
                            SegmentedListItem(
                                headlineContent = { Text(stringResource(R.string.dynamic_managers_enabled)) },
                                trailingContent = {
                                    Switch(
                                        checked = state.enabled,
                                        onCheckedChange = { if (!state.toggling) actions.onSetEnabled(it) },
                                    )
                                },
                            )
                        }
                    }
                }
                if (state.error != null) {
                    item { ErrorHint(stringResource(R.string.dynamic_managers_error, state.error)) }
                }
                if (state.busy) {
                    item { EmptyHint(stringResource(R.string.dynamic_managers_busy)) }
                }
                if (state.entries.isEmpty() && !state.busy && state.loaded) {
                    item { EmptyHint(stringResource(R.string.dynamic_managers_empty)) }
                } else if (state.entries.isNotEmpty()) {
                    item {
                        SegmentedColumn(modifier = Modifier.fillMaxWidth()) {
                            for (entry in state.entries) {
                                item(key = entry.packageName) {
                                    SegmentedListItem(
                                        headlineContent = {
                                            Text(
                                                text = entry.packageName,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        supportingContent = {
                                            Text(
                                                text = stringResource(
                                                    R.string.dynamic_managers_cert_prefix,
                                                    entry.certSize,
                                                    entry.hash.take(12),
                                                ),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        trailingContent = {
                                            IconButton(
                                                onClick = { if (!state.busy) actions.onRemove(entry.packageName) },
                                            ) {
                                                Icon(Icons.Rounded.Delete, contentDescription = stringResource(R.string.dynamic_managers_remove))
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Button(
                        onClick = actions.onStartPicking,
                        enabled = !state.busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(8.dp))
                        Text(stringResource(R.string.dynamic_managers_add))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHint(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ErrorHint(text: String) {
    TonalCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
    }
}
