package org.musu.next.ui.component.life

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 输入框：surfaceAlt 底 + R8 + 1dp outline，正文 body 16sp，光标 primary。
 *
 * 用 `BasicTextField` 自绘（不引 Material3 `OutlinedTextField` / Miuix `TextField`）。
 * 支持多行：`singleLine = false` 时配合 `minLines` / `maxLines`。
 */
@Composable
fun LifeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    label: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r8)
    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            LifeText(
                text = label,
                color = palette.textMuted,
                fontSize = LifeType.caption,
                maxLines = 1,
            )
            Spacer(Modifier.height(LifeSpace.sm))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            textStyle = TextStyle(
                color = if (enabled) palette.text else palette.textMuted,
                fontSize = LifeType.body,
            ),
            cursorBrush = SolidColor(palette.primary),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surfaceAlt, shape)
                        .border(LifeSpace.hairline, palette.outline, shape)
                        .padding(horizontal = LifeSpace.md, vertical = LifeSpace.md),
                ) {
                    if (value.isEmpty() && placeholder != null) {
                        LifeText(
                            text = placeholder,
                            color = palette.textMuted,
                            fontSize = LifeType.body,
                            maxLines = 2,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}
