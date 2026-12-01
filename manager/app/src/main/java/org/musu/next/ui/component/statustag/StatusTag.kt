package org.musu.next.ui.component.statustag

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.component.coui.CouiStatusTagShared
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

@Composable
fun StatusTag(
    label: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    contentColor: Color
) {
    when (LocalUiMode.current) {
        UiMode.Life -> StatusTagLife(label, modifier, backgroundColor, contentColor)
        UiMode.Coui -> CouiStatusTagShared(label, modifier, backgroundColor, contentColor)
        UiMode.Miuix -> StatusTagMiuix(label, modifier, backgroundColor, contentColor)
        UiMode.Material -> StatusTagMaterial(label, modifier, backgroundColor, contentColor)
    }
}

/**
 * Life 版状态标签：R4、高 20dp、水平内距 8dp、1dp outline 描边、文字 meta 12sp。
 *
 * 底色与文字色仍由调用方传入（各页面的语义色映射各自维护），这里只统一**形状与排版**，
 * 保证 Life 下不会退回 Miuix 胶囊或 Material3 药丸外观。
 */
@Composable
private fun StatusTagLife(
    label: String,
    modifier: Modifier,
    backgroundColor: Color,
    contentColor: Color,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r4)
    Row(
        modifier = modifier
            .height(20.dp)
            .background(backgroundColor, shape)
            .border(LifeSpace.hairline, palette.outline, shape)
            .padding(horizontal = LifeSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LifeText(
            text = label,
            color = contentColor,
            fontSize = LifeType.meta,
            maxLines = 1,
        )
    }
}
