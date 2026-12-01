package org.musu.next.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * COUI 脚手架容器（spec §6.10 Scaffold，19 页共享同一骨架）。
 *
 * 纯 Foundation Box/Column 自绘，不引入 Miuix/Material3 Scaffold。容器色取 [LocalCouiPalette]
 * 的 background token；顶栏与底栏为可选槽位，供 MainActivity 骨架与后续 19 个 COUI 页复用。
 */
@Composable
fun CouiScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    containerColor: Color = LocalCouiPalette.current.background,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(containerColor),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxWidth()) { topBar() }
            Box(modifier = Modifier.weight(1f)) { content() }
            Box(modifier = Modifier.fillMaxWidth()) { bottomBar() }
        }
    }
}
