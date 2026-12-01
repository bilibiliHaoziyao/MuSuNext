package org.musu.next.ui.component.coui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 版日志输出区（供 Flash / ScriptRun / ExecuteModuleAction 复用）。
 * 与 [LifeLogOutput] 同构：自动滚到底、可选中；COUI 用系统 sans（DESIGN.md §4 无等宽族），
 * 行高按 caption 刻度，颜色走 LocalCouiPalette，零裸色。
 */
@Composable
fun CouiLogOutput(text: String, modifier: Modifier = Modifier) {
    val palette = LocalCouiPalette.current
    val scrollState = rememberScrollState()
    LaunchedEffect(text) { scrollState.animateScrollTo(scrollState.maxValue) }
    androidx.compose.foundation.text.selection.SelectionContainer {
        CouiText(
            text = text,
            color = palette.text,
            fontSize = CouiType.caption,
            lineHeight = CouiType.captionLineHeight,
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(CouiSpace.pageGutter),
            maxLines = Int.MAX_VALUE,
            overflow = TextOverflow.Clip,
        )
    }
}
