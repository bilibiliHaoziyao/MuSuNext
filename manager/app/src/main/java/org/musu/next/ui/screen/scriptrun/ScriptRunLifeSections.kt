package org.musu.next.ui.screen.scriptrun

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import org.musu.next.R
import org.musu.next.data.script.PreparedScript
import org.musu.next.data.script.ScriptParam
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeSwitch
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.ShellHighlightColors
import org.musu.next.ui.util.rememberShellHighlight

@Composable
internal fun ParamsFormLife(state: ScriptRunUiState, prepared: PreparedScript, actions: ScriptRunActions) {
    val params = prepared.params.params
    if (params.isEmpty()) return
    Column(modifier = Modifier.fillMaxWidth()) {
        LifeText(
            text = stringResource(R.string.script_params),
            color = LocalLifePalette.current.textMuted,
            fontSize = LifeType.caption,
            fontWeight = LifeType.semiBold,
            maxLines = 1,
        )
        Spacer(Modifier.height(LifeSpace.sm))
        params.forEach { param ->
            val value = state.values[param.key] ?: param.defaultValue
            val error = state.errors[param.key]
            when (param) {
                is ScriptParam.Bool -> LifeListItem(
                    title = param.label,
                    subtitle = param.description,
                    showChevron = false,
                    trailing = { LifeSwitch(checked = value == "true", onCheckedChange = { actions.onValueChange(param.key, it.toString()) }) },
                )

                is ScriptParam.Choice -> LifeDropdownItem(
                    title = param.label,
                    subtitle = param.description,
                    items = param.options.map { it.label ?: it.value },
                    selectedIndex = param.options.indexOfFirst { it.value == value }.coerceAtLeast(0),
                    onSelect = { index -> actions.onValueChange(param.key, param.options[index].value) },
                )

                is ScriptParam.Text, is ScriptParam.Integer -> LifeParamField(
                    label = param.label,
                    value = value,
                    description = param.description,
                    errorText = error?.let { paramErrorText(param, it) },
                    keyboardType = if (param is ScriptParam.Integer) integerKeyboardType(param) else KeyboardType.Unspecified,
                    onValueChange = { actions.onValueChange(param.key, it) },
                )
            }
        }
    }
}

@Composable
private fun LifeParamField(
    label: String,
    value: String,
    description: String?,
    errorText: String?,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r8)
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = LifeSpace.xs)) {
        LifeText(
            text = label,
            color = palette.text,
            fontSize = LifeType.caption,
            fontWeight = LifeType.semiBold,
            maxLines = 1,
        )
        Spacer(Modifier.height(LifeSpace.xs))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            textStyle = TextStyle(
                color = palette.text,
                fontSize = LifeType.body,
                fontFamily = LifeType.mono,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = LifeSpace.touchTarget)
                .background(palette.surface, shape)
                .border(LifeSpace.hairline, if (errorText != null) palette.danger else palette.outline, shape)
                .padding(LifeSpace.md),
        )
        val hint = errorText ?: description
        if (!hint.isNullOrEmpty()) {
            Spacer(Modifier.height(LifeSpace.xs))
            LifeText(
                text = hint,
                color = if (errorText != null) palette.danger else palette.textMuted,
                fontSize = LifeType.meta,
                lineHeight = LifeType.metaLineHeight,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun LifeDropdownItem(
    title: String,
    subtitle: String?,
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val palette = LocalLifePalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                LifeText(text = title, color = palette.text, fontSize = LifeType.body, maxLines = 1)
                if (!subtitle.isNullOrEmpty()) {
                    LifeText(text = subtitle, color = palette.textMuted, fontSize = LifeType.caption, maxLines = 2)
                }
            }
            Spacer(Modifier.width(LifeSpace.sm))
            items.getOrNull(selectedIndex)?.let {
                LifeText(text = it, color = palette.textMuted, fontSize = LifeType.caption, fontFamily = LifeType.mono, maxLines = 1)
            }
            LifeIcon(Icons.Filled.ExpandMore, null, palette.textMuted, Modifier.size(LifeSpace.xl))
        }
        if (expanded) {
            items.forEachIndexed { index, label ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (index == selectedIndex) palette.surfaceAlt else Color.Transparent)
                        .clickable { onSelect(index); expanded = false }
                        .padding(horizontal = LifeSpace.xxl, vertical = LifeSpace.sm),
                ) {
                    LifeText(text = label, color = if (index == selectedIndex) palette.primary else palette.text, fontSize = LifeType.caption, maxLines = 1)
                }
            }
        }
    }
}

@Composable
internal fun SourceSectionLife(prepared: PreparedScript) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val palette = LocalLifePalette.current
    val rotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "SourceExpand")
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LifeText(
                text = stringResource(R.string.script_source),
                color = palette.text,
                fontSize = LifeType.body,
                modifier = Modifier.weight(1f),
                maxLines = 1,
            )
            if (prepared.actionSourceTruncated) {
                LifeText(text = stringResource(R.string.script_source_truncated), color = palette.textMuted, fontSize = LifeType.meta, maxLines = 1)
            }
            LifeIcon(Icons.Filled.ExpandMore, stringResource(R.string.expand), palette.textMuted, Modifier.size(LifeSpace.xl).rotate(rotation))
        }
        if (expanded) {
            val source = rememberShellHighlight(
                prepared.actionSource,
                ShellHighlightColors.forBackground(palette.surfaceAlt),
            )
            SelectionContainer {
                BasicText(
                    text = source,
                    style = TextStyle(
                        color = palette.text,
                        fontSize = LifeType.meta,
                        fontFamily = LifeType.mono,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .background(palette.surfaceAlt)
                        .padding(LifeSpace.md),
                    maxLines = 1,
                )
            }
        }
    }
}
