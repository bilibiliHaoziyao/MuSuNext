package org.musu.next.ui.component.life

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 对话框容器（DESIGN.md §6.8）：surface 底、R16、1dp outline 描边、内距 24dp。
 *
 * 用 Foundation `androidx.compose.ui.window.Dialog` 自绘，**不引入** Material3 `AlertDialog`
 * 或 Miuix `WindowDialog`（D2 独立边界）。标题 title 20sp/600，正文由调用方以 Life 组件填充。
 *
 * @param visible 是否显示；false 时不进入 Dialog 组合，避免残留遮罩。
 * @param onDismissRequest 返回键 / 点击外部 / 关闭回调，语义与 Material 分支一致。
 * @param title 标题，为 null 时无标题区。
 * @param dismissOnBackPress 是否允许返回键关闭（加载框传 false）。
 * @param dismissOnClickOutside 是否允许点击外部关闭（加载框传 false）。
 */
@Composable
fun LifeDialogFrame(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String? = null,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    if (!visible) return
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r16)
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
                .border(LifeSpace.hairline, palette.outline, shape)
                .padding(LifeSpace.xl),
        ) {
            if (title != null && title.isNotEmpty()) {
                LifeText(
                    text = title,
                    color = palette.text,
                    fontSize = LifeType.title,
                    fontWeight = LifeType.semiBold,
                    lineHeight = LifeType.titleLineHeight,
                    maxLines = 3,
                )
                Spacer(Modifier.height(LifeSpace.lg))
            }
            content()
        }
    }
}

/**
 * Life 对话框底部按钮区：右对齐、次要左主按钮右，间距 8dp。
 *
 * @param dismissText 取消按钮文案；为 null 时只显示确认按钮（如纯提示框）。
 * @param onDismiss 取消回调。
 * @param confirmDestructive 确认按钮用 danger 填充（删除/卸载类不可逆操作）。
 */
@Composable
fun LifeDialogActions(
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
            .padding(top = LifeSpace.xl),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dismissText != null && onDismiss != null) {
            LifeButton(
                text = dismissText,
                onClick = onDismiss,
                style = LifeButtonStyle.Secondary,
            )
            Spacer(Modifier.width(LifeSpace.sm))
        }
        LifeButton(
            text = confirmText,
            onClick = onConfirm,
            enabled = confirmEnabled,
            style = if (confirmDestructive) LifeButtonStyle.Destructive else LifeButtonStyle.Primary,
        )
    }
}
