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
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme

@Composable
internal fun DynamicManagersCoui(
    state: DynamicManagersUiState,
    actions: DynamicManagersActions,
) {
    val scrollBehavior = COUIScrollBehavior()

    Scaffold(
        topBar = {
            TopAppBar(
                color = colorScheme.backgroundWithCard,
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
                            imageVector = COUIIcons.Back,
                            contentDescription = null,
                            tint = colorScheme.labelPrimary,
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
                    item { CouiHint(stringResource(R.string.dynamic_managers_no_apps)) }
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
                                style = io.github.suqi8.coui.kmp.theme.COUITheme.textStyles.headlineS,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.dynamic_managers_summary),
                                style = io.github.suqi8.coui.kmp.theme.COUITheme.textStyles.bodyM,
                                color = colorScheme.labelSecondaryVariant,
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
                    item { CouiHint(stringResource(R.string.dynamic_managers_error, state.error)) }
                }
                if (state.busy) {
                    item { CouiHint(stringResource(R.string.dynamic_managers_busy)) }
                }
                if (state.entries.isEmpty() && !state.busy && state.loaded) {
                    item { CouiHint(stringResource(R.string.dynamic_managers_empty)) }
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
                                    io.github.suqi8.coui.kmp.basic.TextButton(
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
private fun CouiHint(text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = io.github.suqi8.coui.kmp.theme.COUITheme.textStyles.bodyM,
            color = colorScheme.labelSecondaryVariant,
        )
    }
}
