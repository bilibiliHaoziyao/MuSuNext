package org.musu.next.ui.component.coui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 不确定进度条：bar 轨道 + accent 短条线性巡游，1200ms 循环。
 * 只做位移（无旋转/无回弹），符合 DESIGN.md §7 的克制原则。
 */
@Composable
fun CouiIndeterminateBar(modifier: Modifier = Modifier) {
    val palette = LocalCouiPalette.current
    val transition = rememberInfiniteTransition(label = "couiIndeterminate")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMillis = 1200, easing = LinearEasing)),
        label = "couiIndeterminateProgress",
    )
    val shape = RoundedCornerShape(CouiRadius.r4)
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
            .background(palette.bar, shape),
    ) {
        val segment = maxWidth * 0.34f
        Box(
            modifier = Modifier
                .offset(x = (maxWidth - segment) * progress)
                .width(segment)
                .fillMaxHeight()
                .background(palette.accent, shape),
        )
    }
}

/** 居中加载指示：120dp 进度条 + 可选说明文字，用于整页/全屏加载态。 */
@Composable
fun CouiLoadingIndicator(
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    val palette = LocalCouiPalette.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(modifier = Modifier.width(120.dp)) {
            CouiIndeterminateBar()
        }
        if (label != null) {
            Spacer(Modifier.height(CouiSpace.md))
            CouiText(
                text = label,
                color = palette.textMuted,
                fontSize = CouiType.body,
                maxLines = 2,
            )
        }
    }
}
