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
 * Life Design 脚手架容器（spec §6.2 根 Scaffold 分支）。
 *
 * 纯 Foundation `Box`/`Column` 自绘，不引入 Miuix/Material3 Scaffold（D2 / K6）。
 * 容器色取 [LocalLifePalette] token；顶栏与底部栏为可选槽位，供 MainActivity 骨架
 * 与后续 19 个 Life 页复用。
 *
 * @param topBar 固定顶栏槽位（通常放 [org.musu.next.ui.component.life.LifeTopBar]）。
 * @param bottomBar 固定底部栏槽位。
 * @param containerColor 容器底色，默认 Life `background` token。
 */
@Composable
fun LifeScaffold(
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    containerColor: Color = LocalLifePalette.current.background,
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
