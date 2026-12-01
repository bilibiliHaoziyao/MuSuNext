package org.musu.next.ui.screen.scriptrun

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.data.script.PreparedScript
import org.musu.next.data.script.ScriptParam
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiSingleSelectDialog
import org.musu.next.ui.component.coui.CouiSwitch
import org.musu.next.ui.component.coui.CouiTextField
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI variant of [ScriptRunScreenLife]. Parameter form / source live here. */
@Composable
internal fun ScriptRunScreenCoui(state: ScriptRunUiState, actions: ScriptRunActions) {
    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
            title = stringResource(R.string.script_run_title),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        when {
            state.phase == ScriptRunPhase.FAILED -> CouiFailedView(state, actions)
            state.prepared == null -> CouiPreparingView()
            else -> CouiReadyView(state, state.prepared, actions)
        }
    }
}

@Composable
private fun CouiFailedView(state: ScriptRunUiState, actions: ScriptRunActions) {
    val palette = LocalCouiPalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(CouiSpace.pageGutter),
    ) {
        CouiCard {
            CouiText(
                text = stringResource(R.string.script_error_title),
                color = palette.errorText,
                fontSize = CouiType.title,
                fontWeight = CouiType.medium,
                lineHeight = CouiType.titleLineHeight,
                maxLines = 1,
            )
            Spacer(Modifier.height(CouiSpace.sm))
            CouiText(
                text = state.error.orEmpty(),
                color = palette.textMuted,
                fontSize = CouiType.body,
                lineHeight = CouiType.bodyLineHeight,
                maxLines = 8,
            )
        }
        if (state.offerInstall) {
            Spacer(Modifier.height(CouiSpace.itemGap))
            CouiInstallAnywayCard(actions)
        }
    }
}

@Composable
private fun CouiPreparingView() {
    val palette = LocalCouiPalette.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CouiText(
            text = stringResource(R.string.script_preparing),
            color = palette.textMuted,
            fontSize = CouiType.body,
            lineHeight = CouiType.bodyLineHeight,
            maxLines = 1,
        )
    }
}

@Composable
private fun CouiReadyView(state: ScriptRunUiState, prepared: PreparedScript, actions: ScriptRunActions) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = CouiSpace.pageGutter, vertical = CouiSpace.md),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(CouiSpace.itemGap),
    ) {
        CouiScriptInfo(state, prepared)
        if (state.offerInstall) CouiInstallAnywayCard(actions)
        CouiParamsForm(state, prepared, actions)
        CouiSourceSection(prepared)
        CouiButton(
            text = stringResource(R.string.script_run),
            onClick = actions.onRun,
            enabled = state.canRun,
            icon = Icons.Filled.PlayArrow,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun CouiInstallAnywayCard(actions: ScriptRunActions) {
    val palette = LocalCouiPalette.current
    CouiCard {
        CouiText(
            text = stringResource(R.string.script_local_notice),
            color = palette.textMuted,
            fontSize = CouiType.body,
            lineHeight = CouiType.bodyLineHeight,
            maxLines = 4,
        )
        Spacer(Modifier.height(CouiSpace.sm))
        CouiButton(
            text = stringResource(R.string.script_install_anyway),
            onClick = actions.onInstallAsModule,
            style = CouiButtonStyle.Secondary,
        )
    }
}

@Composable
private fun CouiScriptInfo(state: ScriptRunUiState, prepared: PreparedScript) {
    val context = LocalContext.current
    val palette = LocalCouiPalette.current
    val manifest = prepared.manifest
    CouiCard {
        CouiText(manifest.name, palette.text, CouiType.title, fontWeight = CouiType.medium, lineHeight = CouiType.titleLineHeight, maxLines = 1)
        Spacer(Modifier.height(CouiSpace.xs))
        CouiText(scriptSubtitle(manifest.id, manifest.version, manifest.versionCode), palette.textMuted, CouiType.caption, maxLines = 1)
        if (manifest.author.isNotBlank()) {
            CouiText("${stringResource(R.string.module_author)}: ${manifest.author}", palette.textMuted, CouiType.caption, maxLines = 1)
        }
        if (manifest.description.isNotBlank()) {
            Spacer(Modifier.height(CouiSpace.xs))
            CouiText(manifest.description, palette.textMuted, CouiType.body, lineHeight = CouiType.bodyLineHeight, maxLines = 3)
        }
        Spacer(Modifier.height(CouiSpace.sm))
        CouiText(stringResource(R.string.script_notice), palette.text, CouiType.body, maxLines = 2)
        CouiText(lastRunText(context, state.lastRun), palette.textMuted, CouiType.caption, maxLines = 1)
    }
}

@Composable
private fun CouiParamsForm(state: ScriptRunUiState, prepared: PreparedScript, actions: ScriptRunActions) {
    val params = prepared.params.params
    if (params.isEmpty()) return
    CouiCard {
        params.forEachIndexed { index, param ->
            val value = state.values[param.key] ?: param.defaultValue
            val error = state.errors[param.key]
            val showDivider = index != params.lastIndex
            when (param) {
                is ScriptParam.Bool -> CouiListItem(
                    title = param.label,
                    subtitle = param.description,
                    trailing = { CouiSwitch(checked = value == "true", onCheckedChange = { actions.onValueChange(param.key, it.toString()) }) },
                    showDivider = showDivider,
                )
                is ScriptParam.Choice -> {
                    CouiChoiceParam(
                        label = param.label,
                        subtitle = param.description,
                        options = param.options.map { it.label ?: it.value },
                        values = param.options.map { it.value },
                        selectedValue = value,
                        onSelect = { actions.onValueChange(param.key, it) },
                        showDivider = showDivider,
                    )
                }
                is ScriptParam.Text, is ScriptParam.Integer -> CouiTextField(
                    value = value,
                    onValueChange = { actions.onValueChange(param.key, it) },
                    label = param.label,
                    placeholder = param.description,
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = if (param is ScriptParam.Integer) integerKeyboardType(param) else KeyboardType.Unspecified,
                    ),
                )
            }
        }
    }
}

@Composable
private fun CouiChoiceParam(
    label: String,
    subtitle: String?,
    options: List<String>,
    values: List<String>,
    selectedValue: String,
    onSelect: (String) -> Unit,
    showDivider: Boolean,
) {
    var showDialog by remember { mutableStateOf(false) }
    val selectedIndex = values.indexOfFirst { it == selectedValue }.coerceAtLeast(0)
    if (showDialog) {
        CouiSingleSelectDialog(
            visible = true,
            title = label,
            items = options.indices.toList(),
            selectedItem = selectedIndex,
            itemTitle = { options[it] },
            onConfirm = { onSelect(values[it]); showDialog = false },
            onDismiss = { showDialog = false },
        )
    }
    CouiListItem(
        title = label,
        subtitle = subtitle,
        value = options.getOrNull(selectedIndex),
        onClick = { showDialog = true },
        showChevron = true,
        showDivider = showDivider,
    )
}

@Composable
private fun CouiSourceSection(prepared: PreparedScript) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val palette = LocalCouiPalette.current
    CouiCard {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .couiPressable(true, { expanded = !expanded }, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r4),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CouiSpace.listItemHorizontal, vertical = CouiSpace.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CouiText(stringResource(R.string.script_source), palette.text, CouiType.body, modifier = Modifier.weight(1f), maxLines = 1)
                if (prepared.actionSourceTruncated) {
                    CouiText(stringResource(R.string.script_source_truncated), palette.textMuted, CouiType.caption, maxLines = 1)
                }
                CouiIcon(
                    Icons.Filled.ExpandMore,
                    stringResource(R.string.expand),
                    palette.textMuted,
                    Modifier
                        .size(24.dp)
                        .rotate(if (expanded) 180f else 0f),
                )
            }
        }
        if (expanded) {
            CouiText(
                text = prepared.actionSource,
                color = palette.text,
                fontSize = CouiType.caption,
                lineHeight = CouiType.captionLineHeight,
                maxLines = 20,
            )
        }
    }
}
