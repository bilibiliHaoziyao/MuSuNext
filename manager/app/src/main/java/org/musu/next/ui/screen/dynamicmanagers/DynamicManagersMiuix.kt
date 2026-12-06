package org.musu.next.ui.screen.dynamicmanagers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Back
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme.colorScheme

@Composable
internal fun DynamicManagersMiuix(
    state: DynamicManagersUiState,
    actions: DynamicManagersActions,
) {
    val scrollBehavior = MiuixScrollBehavior()

    Scaffold(
        topBar = {
            TopAppBar(
                color = colorScheme.surface,
                title = stringResource(
                    if (state.picking) R.string.dynamic_managers_pick_app
                    else R.string.dynamic_managers_title
                ),
                navigationIcon = {
                    IconButton(
                        onClick = { if (state.picking) actions.onCancelPicking() else actions.onBack() }
                    ) {
                        val layoutDirection = LocalLayoutDirection.current
                        Icon(
                            modifier = Modifier.graphicsLayer {
                                if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                            },
                            imageVector = MiuixIcons.Back,
                            contentDescription = null,
                            tint = colorScheme.onBackground,
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = padding.calculateTopPadding(),
                bottom = 32.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.picking) {
                if (state.apps.isEmpty()) {
                    item { MiuixHint(stringResource(R.string.dynamic_managers_no_apps)) }
                }
                items(state.apps, key = { it.packageName }) { app ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        BasicComponent(
                            title = app.label,
                            summary = app.packageName,
                            onClick = { if (!state.busy) actions.onPick(app) },
                        )
                    }
                }
            } else {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.dynamic_managers_title),
                                style = top.yukonga.miuix.kmp.theme.MiuixTheme.textStyles.title4,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.dynamic_managers_summary),
                                style = top.yukonga.miuix.kmp.theme.MiuixTheme.textStyles.body2,
                                color = colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        SwitchPreference(
                            title = stringResource(R.string.dynamic_managers_enabled),
                            checked = state.enabled,
                            onCheckedChange = { if (!state.toggling) actions.onSetEnabled(it) },
                        )
                    }
                }
                if (state.error != null) {
                    item { MiuixHint(stringResource(R.string.dynamic_managers_error, state.error)) }
                }
                if (state.busy) {
                    item { MiuixHint(stringResource(R.string.dynamic_managers_busy)) }
                }
                if (state.entries.isEmpty() && !state.busy && state.loaded) {
                    item { MiuixHint(stringResource(R.string.dynamic_managers_empty)) }
                } else if (state.entries.isNotEmpty()) {
                    items(state.entries, key = { it.packageName }) { entry ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                BasicComponent(
                                    title = entry.packageName,
                                    summary = stringResource(
                                        R.string.dynamic_managers_cert_prefix,
                                        entry.certSize,
                                        entry.hash.take(12),
                                    ),
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 12.dp, bottom = 8.dp),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    top.yukonga.miuix.kmp.basic.TextButton(
                                        text = stringResource(R.string.dynamic_managers_remove),
                                        onClick = { if (!state.busy) actions.onRemove(entry.packageName) },
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        BasicComponent(
                            title = stringResource(R.string.dynamic_managers_add),
                            onClick = actions.onStartPicking,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MiuixHint(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = top.yukonga.miuix.kmp.theme.MiuixTheme.textStyles.body2,
            color = colorScheme.onSurfaceVariantSummary,
        )
    }
}
