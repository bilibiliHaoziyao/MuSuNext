package org.musu.next.ui.component.coui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 状态标签：语义四件套（info/warning/danger/success）+ 中性，颜色之外带文字标签。
 * R8、高 20dp、水平内距 8dp；层级靠语义 tint 底 + 深一档文字，不用彩色容器。
 */
@Composable
fun CouiStatusTag(
    text: String,
    modifier: Modifier = Modifier,
    tone: CouiTone = CouiTone.Neutral,
    icon: ImageVector? = null,
) {
    CouiTag(text = text, modifier = modifier, tone = tone, icon = icon, neutral = false)
}

/**
 * 共享 StatusTag 的 COUI 承接件：形状 R8 + caption 文字，底色/文字色沿用调用方传入的语义色
 * （各页面语义映射各自维护），保证 COUI 下不会退回 Miuix 6dp 圆或 Material3 药丸外观。
 */
@Composable
fun CouiStatusTagShared(
    label: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    contentColor: Color,
) {
    val palette = LocalCouiPalette.current
    val shape = RoundedCornerShape(CouiRadius.r8)
    Box(
        modifier = modifier
            .height(20.dp)
            .background(backgroundColor, shape)
            .padding(horizontal = CouiSpace.sm),
        contentAlignment = Alignment.CenterStart,
    ) {
        CouiText(
            text = label,
            color = contentColor,
            fontSize = CouiType.caption,
            fontWeight = CouiType.regular,
            maxLines = 1,
        )
    }
}
