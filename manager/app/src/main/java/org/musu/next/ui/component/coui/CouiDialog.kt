package org.musu.next.ui.component.coui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 对话框容器（DESIGN.md §6.9）：R24（与 Card 同身份）、surface 底、内距 24dp、无描边无阴影。
 * 用 Foundation `androidx.compose.ui.window.Dialog` 自绘，不引入 Material3 AlertDialog / Miuix WindowDialog。
 * 标题 title 20sp/500，正文由调用方以 COUI 组件填充。
 *
 * @param visible 是否显示；false 时不进入组合，避免残留遮罩。
 */
@Composable
fun CouiDialogFrame(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    val palette = LocalCouiPalette.current
    val shape = RoundedCornerShape(CouiRadius.r24)
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface, shape)
                .padding(CouiSpace.xl),
        ) {
            if (title != null && title.isNotEmpty()) {
                CouiText(
                    text = title,
                    color = palette.text,
                    fontSize = CouiType.title,
                    fontWeight = CouiType.medium,
                    lineHeight = CouiType.titleLineHeight,
                    maxLines = 3,
                )
                Spacer(Modifier.height(CouiSpace.lg))
            }
            content()
        }
    }
}

/**
 * COUI 对话框底部按钮区：右对齐、次要左主按钮右，间距 8dp；按钮 R20 主档。
 */
@Composable
fun CouiDialogActions(
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    confirmEnabled: Boolean = true,
    confirmDestructive: Boolean = false,
    dismissText: String? = null,
    onDismiss: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = CouiSpace.xl),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dismissText != null && onDismiss != null) {
            CouiButton(
                text = dismissText,
                onClick = onDismiss,
                style = CouiButtonStyle.Secondary,
            )
            Spacer(Modifier.width(CouiSpace.sm))
        }
        CouiButton(
            text = confirmText,
            onClick = onConfirm,
            enabled = confirmEnabled,
            style = if (confirmDestructive) CouiButtonStyle.Destructive else CouiButtonStyle.Primary,
        )
    }
}
