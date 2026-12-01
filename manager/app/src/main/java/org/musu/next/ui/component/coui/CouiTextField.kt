package org.musu.next.ui.component.coui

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
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 输入框：surface 底 + R12 + 1dp dividerOnSurface；正文 content 16sp，光标 primary。
 * 用 BasicTextField 自绘（不引 Material3 OutlinedTextField / Miuix TextField）。
 * 每个输入框由调用方提供 label（可访问名称），placeholder 不替代标签。
 */
@Composable
fun CouiTextField(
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
    val palette = LocalCouiPalette.current
    val shape = RoundedCornerShape(CouiRadius.r12)
    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            CouiText(
                text = label,
                color = palette.textMuted,
                fontSize = CouiType.body,
                maxLines = 1,
            )
            Spacer(Modifier.height(CouiSpace.sm))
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
                color = if (enabled) palette.textOnSurface else palette.textTertiary,
                fontSize = CouiType.content,
            ),
            cursorBrush = SolidColor(palette.primary),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.surface, shape)
                        .border(CouiSpace.hairline, palette.dividerOnSurface, shape)
                        .padding(horizontal = CouiSpace.md, vertical = CouiSpace.md),
                ) {
                    if (value.isEmpty() && placeholder != null) {
                        CouiText(
                            text = placeholder,
                            color = palette.textTertiary,
                            fontSize = CouiType.content,
                            maxLines = 2,
                        )
                    }
                    innerTextField()
                }
            },
        )
    }
}
