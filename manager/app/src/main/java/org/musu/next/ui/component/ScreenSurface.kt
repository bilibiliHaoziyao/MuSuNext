package org.musu.next.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.theme.LocalLifePalette

/**
 * 导航 entry 的不透明底色，包在每个 [top.yukonga.miuix.kmp.nav.core.NavDisplay] entry 外层。
 *
 * 为什么需要：Material / Miuix 变体各自用 `ExpressiveScaffold` / `Scaffold` 铺底，
 * 而 Life / COUI 变体是自绘 `Column`，根容器没有背景色。push 到二级页面时，
 * 上层页面透明就会把下层的设置页直接透出来（看起来像两个页面叠在一起）。
 * 在这一层统一兜底，19 页全部受益，将来新增页面也不会再漏。
 *
 * Material / Miuix 直接透传内容：它们自己的 Scaffold 已经铺底，
 * 这里再加一层反而会和各自的容器色冲突（转场圆角边缘跳色）。
 */
@Composable
fun ScreenSurface(content: @Composable () -> Unit) {
    when (LocalUiMode.current) {
        UiMode.Material, UiMode.Miuix -> content()

        UiMode.Life -> {
            val color = LocalLifePalette.current.background
            Box(modifier = Modifier.fillMaxSize().background(color)) { content() }
        }

        UiMode.Coui -> {
            val color = LocalCouiPalette.current.background
            Box(modifier = Modifier.fillMaxSize().background(color)) { content() }
        }
    }
}
