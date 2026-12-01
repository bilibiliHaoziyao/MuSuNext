package org.musu.next.ui.component.coui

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
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI 单选行：左标题 + 可选副标题，右 20dp 圆点（选中 primary 实心）。 */
@Composable
fun CouiRadioRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    summary: String? = null,
) {
    val palette = LocalCouiPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = CouiSpace.touchTarget)
            .couiPressable(
                enabled = true,
                onClick = onClick,
                pressedColor = palette.cardPressed,
                focusColor = palette.focus,
                hoverColor = palette.hoverOverlay(),
                shapeRadius = CouiRadius.r4,
            )
            .padding(horizontal = CouiSpace.md, vertical = CouiSpace.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            CouiText(
                text = title,
                color = palette.text,
                fontSize = CouiType.content,
                fontWeight = if (selected) CouiType.medium else CouiType.regular,
                maxLines = 1,
            )
            if (summary != null) {
                Spacer(Modifier.height(CouiSpace.xs))
                CouiText(
                    text = summary,
                    color = palette.textMuted,
                    fontSize = CouiType.body,
                    maxLines = 2,
                )
            }
        }
        Spacer(Modifier.width(CouiSpace.md))
        Box(
            modifier = Modifier
                .size(20.dp)
                .border(
                    width = if (selected) 2.dp else CouiSpace.hairline,
                    color = if (selected) palette.primary else palette.dividerOnSurface,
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
 * COUI 泛型单选对话框：列表内点选即改选中态，确认后才回调。
 */
@Composable
fun <T> CouiSingleSelectDialog(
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
    CouiDialogFrame(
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
                CouiRadioRow(
                    title = itemTitle(item),
                    selected = item == current,
                    onClick = { current = item },
                )
            }
        }
        CouiDialogActions(
            confirmText = stringResource(R.string.confirm),
            onConfirm = { current?.let(onConfirm) },
            confirmEnabled = current != null,
            dismissText = stringResource(android.R.string.cancel),
            onDismiss = onDismiss,
        )
    }
}

/**
 * COUI 泛型多选对话框：每次点选立即回传新集合，底部按钮仅作关闭。
 */
@Composable
fun <T> CouiMultiSelectDialog(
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
    val palette = LocalCouiPalette.current
    CouiDialogFrame(
        visible = visible,
        onDismissRequest = onDismiss,
        title = title,
    ) {
        if (subtitle != null) {
            CouiText(
                text = subtitle,
                color = palette.textMuted,
                fontSize = CouiType.body,
                maxLines = 1,
            )
            Spacer(Modifier.height(CouiSpace.sm))
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            items.forEach { item ->
                val checked = item in selectedItems
                CouiCheckRow(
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
        CouiDialogActions(
            confirmText = stringResource(android.R.string.ok),
            onConfirm = onDismiss,
        )
    }
}

@Composable
private fun CouiCheckRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = CouiSpace.touchTarget)
            .couiPressable(
                enabled = true,
                onClick = onClick,
                pressedColor = palette.cardPressed,
                focusColor = palette.focus,
                hoverColor = palette.hoverOverlay(),
                shapeRadius = CouiRadius.r4,
            )
            .padding(horizontal = CouiSpace.md, vertical = CouiSpace.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            CouiText(
                text = title,
                color = palette.text,
                fontSize = CouiType.content,
                maxLines = 1,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(CouiSpace.xs))
                CouiText(
                    text = subtitle,
                    color = palette.textMuted,
                    fontSize = CouiType.body,
                    maxLines = 1,
                )
            }
        }
        Spacer(Modifier.width(CouiSpace.md))
        val shape = RoundedCornerShape(CouiRadius.r4)
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(
                    color = if (checked) palette.primary else Color.Transparent,
                    shape = shape,
                )
                .border(
                    width = CouiSpace.hairline,
                    color = if (checked) palette.primary else palette.dividerOnSurface,
                    shape = shape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (checked) {
                CouiIcon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = palette.onPrimary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
