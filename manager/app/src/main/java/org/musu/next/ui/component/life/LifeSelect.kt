package org.musu.next.ui.component.life

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life 单选行：左标题 + 可选副标题，右 20dp 圆点（选中 primary 实心）。 */
@Composable
fun LifeRadioRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
) {
    val palette = LocalLifePalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .lifePressable(enabled = true, onClick = onClick, pressedColor = palette.surfaceAlt)
            .padding(horizontal = LifeSpace.md, vertical = LifeSpace.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            LifeText(
                text = title,
                color = palette.text,
                fontSize = LifeType.body,
                fontWeight = if (selected) LifeType.semiBold else LifeType.regular,
                maxLines = 1,
            )
            if (summary != null) {
                Spacer(Modifier.height(LifeSpace.xs))
                LifeText(
                    text = summary,
                    color = palette.textMuted,
                    fontSize = LifeType.meta,
                    maxLines = 2,
                )
            }
        }
        Spacer(Modifier.width(LifeSpace.md))
        Box(
            modifier = Modifier
                .size(20.dp)
                .border(
                    width = if (selected) 2.dp else LifeSpace.hairline,
                    color = if (selected) palette.primary else palette.outline,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(palette.primary, CircleShape),
                )
            }
        }
    }
}

/**
 * Life 泛型单选对话框：列表内点选即改选中态，确认后才回调（与 Material `SingleSelectDialog` 语义一致）。
 *
 * @param selectedItem 初始选中项；调用方需保证 [items] 非空。
 */
@Composable
fun <T> LifeSingleSelectDialog(
    visible: Boolean,
    title: String,
    items: List<T>,
    selectedItem: T?,
    itemTitle: (T) -> String,
    onConfirm: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    var current by remember(selectedItem) { mutableStateOf(selectedItem) }
    LifeDialogFrame(
        visible = visible,
        onDismissRequest = onDismiss,
        title = title,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            items.forEach { item ->
                LifeRadioRow(
                    title = itemTitle(item),
                    selected = item == current,
                    onClick = { current = item },
                )
            }
        }
        LifeDialogActions(
            confirmText = stringResource(R.string.confirm),
            onConfirm = { current?.let(onConfirm) },
            confirmEnabled = current != null,
            dismissText = stringResource(android.R.string.cancel),
            onDismiss = onDismiss,
        )
    }
}

/**
 * Life 泛型多选对话框：每次点选立即回传新集合（与 Material `MultiSelectDialog` 语义一致），
 * 底部按钮仅作关闭。
 *
 * @param maxSelection 选中上限；已达上限时新选项不生效（与另两套一致）。
 */
@Composable
fun <T> LifeMultiSelectDialog(
    visible: Boolean,
    title: String,
    items: List<T>,
    selectedItems: Set<T>,
    itemTitle: (T) -> String,
    onSelectionChange: (Set<T>) -> Unit,
    onDismiss: () -> Unit,
    subtitle: String? = null,
    itemSubtitle: ((T) -> String?)? = null,
    maxSelection: Int = Int.MAX_VALUE,
) {
    if (!visible) return
    val palette = LocalLifePalette.current
    LifeDialogFrame(
        visible = visible,
        onDismissRequest = onDismiss,
        title = title,
    ) {
        if (subtitle != null) {
            LifeText(
                text = subtitle,
                color = palette.textMuted,
                fontSize = LifeType.meta,
                maxLines = 1,
            )
            Spacer(Modifier.height(LifeSpace.sm))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            items.forEach { item ->
                val checked = item in selectedItems
                LifeCheckRow(
                    title = itemTitle(item),
                    subtitle = itemSubtitle?.invoke(item),
                    checked = checked,
                    onClick = {
                        val next = if (checked) {
                            selectedItems - item
                        } else {
                            if (selectedItems.size >= maxSelection) selectedItems else selectedItems + item
                        }
                        onSelectionChange(next)
                    },
                )
            }
        }
        LifeDialogActions(
            confirmText = stringResource(android.R.string.ok),
            onConfirm = onDismiss,
        )
    }
}

@Composable
private fun LifeCheckRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalLifePalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .lifePressable(enabled = true, onClick = onClick, pressedColor = palette.surfaceAlt)
            .padding(horizontal = LifeSpace.md, vertical = LifeSpace.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            LifeText(
                text = title,
                color = palette.text,
                fontSize = LifeType.body,
                maxLines = 1,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(LifeSpace.xs))
                LifeText(
                    text = subtitle,
                    color = palette.textMuted,
                    fontSize = LifeType.meta,
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.width(LifeSpace.md))
        val shape = RoundedCornerShape(LifeRadius.r4)
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(
                    color = if (checked) palette.primary else Color.Transparent,
                    shape = shape,
                )
                .border(
                    width = LifeSpace.hairline,
                    color = if (checked) palette.primary else palette.outline,
                    shape = shape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                LifeIcon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = palette.onPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
