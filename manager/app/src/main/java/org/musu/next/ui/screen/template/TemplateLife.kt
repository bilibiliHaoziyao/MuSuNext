package org.musu.next.ui.screen.template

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.data.model.TemplateInfo
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeTag
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.screen.sulog.LifeMenuPanelLife
import org.musu.next.ui.screen.sulog.LifeMenuRowLife
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life Design variant of [AppProfileTemplateScreenMaterial]. */
@Composable
fun AppProfileTemplateScreenLife(
    state: TemplateUiState,
    actions: TemplateActions,
    snackBarHost: SnackbarHostState,
) {
    var showMenu by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(R.string.settings_profile_template),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                TopBarIcon(Icons.Filled.Refresh, stringResource(R.string.refresh_refresh)) { actions.onRefresh(true) }
                TopBarIcon(Icons.Filled.ContentCopy, stringResource(R.string.app_profile_import_export)) { showMenu = !showMenu }
            },
        )
        if (showMenu) {
            LifeMenuPanelLife(
                rows = listOf(
                    LifeMenuRowLife(stringResource(R.string.app_profile_import_from_clipboard), false, actions.onImport),
                    LifeMenuRowLife(stringResource(R.string.app_profile_export_to_clipboard), false, actions.onExport),
                ),
                onDismiss = { showMenu = false },
            )
        }
        Box(modifier = Modifier.fillMaxSize()) {
            TemplateBody(state, actions)
            LifeButton(
                text = stringResource(R.string.app_profile_template_create),
                onClick = actions.onCreateTemplate,
                icon = Icons.Filled.Add,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = LifeSpace.gutter)
                    .padding(bottom = LifeSpace.lg),
            )
        }
    }
}

@Composable
private fun TopBarIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, onClick: () -> Unit) {
    val palette = LocalLifePalette.current
    Box(
        modifier = Modifier
            .size(LifeSpace.touchTarget)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LifeIcon(icon, description, palette.text, Modifier.size(LifeSpace.xl))
    }
}

@Composable
private fun TemplateBody(state: TemplateUiState, actions: TemplateActions) {
    val palette = LocalLifePalette.current
    val listState = rememberLazyListState()
    when {
        state.templateList.isEmpty() && state.isRefreshing -> Box(
            modifier = Modifier.fillMaxSize().padding(LifeSpace.gutter),
            contentAlignment = Alignment.Center,
        ) {
            LifeText(text = stringResource(R.string.script_preparing), color = palette.textMuted, fontSize = LifeType.body, maxLines = 1)
        }

        state.templateList.isEmpty() && state.offline -> Box(
            modifier = Modifier.fillMaxSize().padding(LifeSpace.gutter),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LifeText(text = stringResource(R.string.network_offline), color = palette.textMuted, fontSize = LifeType.body, maxLines = 1)
                Spacer(Modifier.height(LifeSpace.sm))
                LifeButton(text = stringResource(R.string.network_retry), onClick = { actions.onRefresh(false) })
            }
        }

        else -> LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = LifeSpace.gutter,
                end = LifeSpace.gutter,
                top = LifeSpace.sm,
                bottom = LifeSpace.xxxl + LifeSpace.touchTarget,
            ),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.sm),
        ) {
            itemsIndexed(state.templateList) { _, template ->
                TemplateItem(template = template, onClick = { actions.onOpenTemplate(template) })
            }
        }
    }
}

@Composable
private fun TemplateItem(template: TemplateInfo, onClick: () -> Unit) {
    val palette = LocalLifePalette.current
    LifeCard(onClick = onClick) {
        LifeText(text = template.name, color = palette.text, fontSize = LifeType.title, fontWeight = LifeType.semiBold, lineHeight = LifeType.titleLineHeight, maxLines = 1)
        Spacer(Modifier.height(LifeSpace.xs))
        val idLine = "${template.id}${if (template.author.isEmpty()) "" else "@${template.author}"}"
        LifeText(text = idLine, color = palette.textMuted, fontSize = LifeType.caption, fontFamily = LifeType.mono, maxLines = 1)
        if (template.description.isNotEmpty()) {
            LifeText(text = template.description, color = palette.textMuted, fontSize = LifeType.caption, lineHeight = LifeType.captionLineHeight, maxLines = 3)
        }
        Spacer(Modifier.height(LifeSpace.sm))
        Row {
            LifeTag(text = "UID: ${template.uid}", mono = true)
            Spacer(Modifier.width(LifeSpace.sm))
            LifeTag(text = "GID: ${template.gid}", mono = true)
            Spacer(Modifier.width(LifeSpace.sm))
            LifeTag(text = template.context, mono = true)
            Spacer(Modifier.width(LifeSpace.sm))
            LifeTag(text = if (template.local) "local" else "remote")
        }
    }
}
