package org.musu.next.ui.screen.module

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.data.model.Module
import org.musu.next.data.model.ModuleUpdateInfo
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeStatusTag
import org.musu.next.ui.component.life.LifeSwitch
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTone
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.theme.LocalModuleDescriptionMaxLines

@Composable
fun SortMenuLife(
    sortActionFirst: Boolean,
    sortEnabledFirst: Boolean,
    onToggleSortActionFirst: () -> Unit,
    onToggleSortEnabledFirst: () -> Unit,
) {
    val palette = LocalLifePalette.current
    var expanded by remember { mutableStateOf(false) }
    Box {
        Box(
            modifier = Modifier
                .size(LifeSpace.touchTarget)
                .clickable { expanded = true },
            contentAlignment = Alignment.Center,
        ) {
            LifeIcon(Icons.Filled.MoreVert, null, palette.text, Modifier.size(24.dp))
        }
        if (expanded) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = LifeSpace.touchTarget)
                    .background(palette.surface, RoundedCornerShape(LifeRadius.r12))
                    .border(LifeSpace.hairline, palette.outline, RoundedCornerShape(LifeRadius.r12))
                    .padding(LifeSpace.sm)
                    .clickable { expanded = false },
            ) {
                Column {
                    SortToggleLife(stringResource(R.string.module_sort_action_first), sortActionFirst) {
                        onToggleSortActionFirst()
                    }
                    SortToggleLife(stringResource(R.string.module_sort_enabled_first), sortEnabledFirst) {
                        onToggleSortEnabledFirst()
                    }
                }
            }
        }
    }
}

@Composable
private fun SortToggleLife(label: String, checked: Boolean, onClick: () -> Unit) {
    val palette = LocalLifePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = LifeSpace.touchTarget)
            .clickable(onClick = onClick)
            .padding(horizontal = LifeSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (checked) LifeIcon(Icons.Filled.Check, null, palette.primary, Modifier.size(20.dp))
        else Spacer(Modifier.size(20.dp))
        Spacer(Modifier.width(LifeSpace.sm))
        LifeText(label, palette.text, LifeType.caption, maxLines = 1)
    }
}

@Composable
fun LifeSearchField(text: String, onTextChange: (String) -> Unit, onClear: () -> Unit) {
    val palette = LocalLifePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.sm)
            .background(palette.surfaceAlt, RoundedCornerShape(LifeRadius.r8))
            .padding(horizontal = LifeSpace.md, vertical = LifeSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            singleLine = true,
            textStyle = TextStyle(color = palette.text, fontSize = LifeType.body, fontFamily = LifeType.mono),
            cursorBrush = SolidColor(palette.primary),
            modifier = Modifier
                .weight(1f)
                .heightIn(min = LifeSpace.lg),
        )
        if (text.isNotEmpty()) {
            Box(
                modifier = Modifier.size(LifeSpace.touchTarget).clickable { onClear() },
                contentAlignment = Alignment.Center,
            ) {
                LifeIcon(Icons.Outlined.Delete, null, palette.textMuted, Modifier.size(20.dp))
            }
        }
    }
}

@Composable
fun ModuleListLife(
    bottomInnerPadding: Dp,
    listState: LazyListState,
    displayModules: List<Module>,
    updateInfoMap: Map<String, ModuleUpdateInfo>,
    actions: ModuleActions,
    onModuleAddShortcut: (Module, ShortcutType) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        contentPadding = PaddingValues(
            start = LifeSpace.gutter,
            end = LifeSpace.gutter,
            top = LifeSpace.sm,
            bottom = bottomInnerPadding + LifeSpace.xxxl + LifeSpace.xxxl,
        ),
    ) {
        items(displayModules, key = { it.id }, contentType = { "module" }) { module ->
            val moduleUpdateInfo = updateInfoMap[module.id] ?: ModuleUpdateInfo.Empty
            ModuleItemLife(
                module = module,
                updateInfo = moduleUpdateInfo,
                actions = actions,
                onModuleAddShortcut = { type -> onModuleAddShortcut(module, type) },
            )
        }
    }
}

@Composable
private fun ModuleItemLife(
    module: Module,
    updateInfo: ModuleUpdateInfo,
    actions: ModuleActions,
    onModuleAddShortcut: (ShortcutType) -> Unit,
) {
    val updateUrl = updateInfo.downloadUrl
    val palette = LocalLifePalette.current
    val maxLinesLimit = LocalModuleDescriptionMaxLines.current
    var expanded by rememberSaveable(module.id) { mutableStateOf(false) }
    var descriptionCanExpand by rememberSaveable(module.id) { mutableStateOf(true) }
    val canOpenWebUi = module.hasWebUi && !module.remove && module.enabled
    val blockedReason = module.blockedReason()

    LifeCard(onClick = {
        if (canOpenWebUi) actions.onOpenWebUi(module)
        else if (module.description.isNotBlank()) {
            if (descriptionCanExpand) expanded = !expanded
        }
    }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                LifeText(
                    text = module.name,
                    color = if (module.remove) palette.textMuted else palette.text,
                    fontSize = LifeType.title,
                    fontWeight = LifeType.semiBold,
                    lineHeight = LifeType.titleLineHeight,
                    maxLines = 1,
                )
                Spacer(Modifier.height(LifeSpace.xs))
                LifeText(
                    text = "${stringResource(R.string.module_version)}: ${module.version}",
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    fontFamily = LifeType.mono,
                    maxLines = 1,
                )
                LifeText(
                    text = "${stringResource(R.string.module_author)}: ${module.author}",
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    maxLines = 1,
                )
                if (blockedReason != null) {
                    LifeText(blockedReason, palette.textMuted, LifeType.caption, maxLines = 2)
                }
            }
            Spacer(Modifier.width(LifeSpace.sm))
            LifeSwitch(
                checked = module.enabled,
                onCheckedChange = { actions.onToggleModule(module) },
                enabled = !module.update && blockedReason == null,
            )
        }

        if (module.description.isNotBlank()) {
            Spacer(Modifier.height(LifeSpace.sm))
            LifeText(
                text = module.description,
                color = palette.textMuted,
                fontSize = LifeType.body,
                lineHeight = LifeType.bodyLineHeight,
                maxLines = if (expanded) Int.MAX_VALUE else maxLinesLimit,
            )
        }

        val preinitWarning = module.preinitWarning()
        if (module.metamodule || preinitWarning != null) {
            Spacer(Modifier.height(LifeSpace.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm)) {
                if (module.metamodule) LifeStatusTag("META", tone = LifeTone.Info)
                if (preinitWarning != null) LifeStatusTag(stringResource(preinitWarning), tone = LifeTone.Warning)
            }
        }

        Spacer(Modifier.height(LifeSpace.sm))
        Box(Modifier.fillMaxWidth().height(LifeSpace.hairline).background(palette.outline))
        Spacer(Modifier.height(LifeSpace.sm))

        ModuleActionsLife(module, updateInfo, actions, onModuleAddShortcut)
    }
}

