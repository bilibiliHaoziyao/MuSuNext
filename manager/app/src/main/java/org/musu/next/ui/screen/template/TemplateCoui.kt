package org.musu.next.ui.screen.template

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.data.model.TemplateInfo
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiLoadingIndicator
import org.musu.next.ui.component.coui.CouiMenuPopup
import org.musu.next.ui.component.coui.CouiMenuItem
import org.musu.next.ui.component.coui.CouiTag
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI variant of [AppProfileTemplateScreenMaterial]. State/actions are identical to the Life variant. */
@Composable
fun AppProfileTemplateScreenCoui(
    state: TemplateUiState,
    actions: TemplateActions,
    snackBarHost: SnackbarHostState,
) {
    val palette = LocalCouiPalette.current
    var showMenu by remember { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        CouiTopBar(
            title = stringResource(R.string.settings_profile_template),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                CouiTopBarIcon(Icons.Filled.Refresh, stringResource(R.string.refresh_refresh)) {
                    actions.onRefresh(true)
                }
                CouiTopBarIcon(Icons.Filled.ContentCopy, stringResource(R.string.app_profile_import_export)) {
                    showMenu = !showMenu
                }
            },
        )
        CouiMenuPopup(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            CouiMenuItem(
                text = stringResource(R.string.app_profile_import_from_clipboard),
                onClick = { actions.onImport(); showMenu = false },
            )
            CouiMenuItem(
                text = stringResource(R.string.app_profile_export_to_clipboard),
                onClick = { actions.onExport(); showMenu = false },
            )
        }
        Box(modifier = Modifier.fillMaxSize()) {
            TemplateBody(state = state, actions = actions)
            CouiButton(
                text = stringResource(R.string.app_profile_template_create),
                onClick = actions.onCreateTemplate,
                icon = Icons.Filled.Add,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = CouiSpace.pageGutter)
                    .padding(bottom = CouiSpace.lg),
            )
        }
    }
}

@Composable
private fun CouiTopBarIcon(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    Box(
        modifier = Modifier
            .size(CouiSpace.touchTarget)
            .couiPressable(
                enabled = true,
                onClick = onClick,
                pressedColor = palette.cardPressed,
                focusColor = palette.focus,
                hoverColor = palette.hoverOverlay(),
                shapeRadius = CouiRadius.r8,
            ),
        contentAlignment = Alignment.Center,
    ) {
        CouiIcon(
            imageVector = icon,
            contentDescription = description,
            tint = palette.text,
            modifier = Modifier.size(CouiSpace.xl),
        )
    }
}

@Composable
private fun TemplateBody(state: TemplateUiState, actions: TemplateActions) {
    val palette = LocalCouiPalette.current
    val listState = rememberLazyListState()
    when {
        state.templateList.isEmpty() && state.isRefreshing -> Box(
            modifier = Modifier.fillMaxSize().padding(CouiSpace.pageGutter),
            contentAlignment = Alignment.Center,
        ) {
            CouiLoadingIndicator(label = stringResource(R.string.script_preparing))
        }

        state.templateList.isEmpty() && state.offline -> Box(
            modifier = Modifier.fillMaxSize().padding(CouiSpace.pageGutter),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CouiText(
                    text = stringResource(R.string.network_offline),
                    color = palette.textMuted,
                    fontSize = CouiType.body,
                    maxLines = 1,
                )
                Spacer(Modifier.height(CouiSpace.sm))
                CouiButton(
                    text = stringResource(R.string.network_retry),
                    onClick = { actions.onRefresh(false) },
                )
            }
        }

        else -> LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = CouiSpace.pageGutter,
                end = CouiSpace.pageGutter,
                top = CouiSpace.sm,
                bottom = CouiSpace.touchTarget + CouiSpace.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            itemsIndexed(state.templateList) { _, template ->
                TemplateItem(template = template, onClick = { actions.onOpenTemplate(template) })
            }
        }
    }
}

@Composable
private fun TemplateItem(template: TemplateInfo, onClick: () -> Unit) {
    val palette = LocalCouiPalette.current
    CouiCard(onClick = onClick) {
        CouiText(
            text = template.name,
            color = palette.textOnSurface,
            fontSize = CouiType.title,
            fontWeight = CouiType.medium,
            lineHeight = CouiType.titleLineHeight,
            maxLines = 1,
        )
        Spacer(Modifier.height(CouiSpace.xs))
        val idLine = "${template.id}${if (template.author.isEmpty()) "" else "@${template.author}"}"
        CouiText(
            text = idLine,
            color = palette.textMutedOnSurface,
            fontSize = CouiType.caption,
            maxLines = 1,
        )
        if (template.description.isNotEmpty()) {
            Spacer(Modifier.height(CouiSpace.xs))
            CouiText(
                text = template.description,
                color = palette.textMutedOnSurface,
                fontSize = CouiType.caption,
                lineHeight = CouiType.captionLineHeight,
                maxLines = 3,
            )
        }
        Spacer(Modifier.height(CouiSpace.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(CouiSpace.sm)) {
            CouiTag(text = "UID: ${template.uid}")
            CouiTag(text = "GID: ${template.gid}")
            CouiTag(text = template.context)
            CouiTag(text = if (template.local) "local" else "remote")
        }
    }
}
