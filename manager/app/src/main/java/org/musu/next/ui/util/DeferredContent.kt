package org.musu.next.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos

/**
 * Returns true after the first two frames following composition have completed.
 *
 * COUI 2.x 移除了 Miuix 的 LocalNavTransitionScope；延迟两帧再挂载重型内容同样可以避免
 * 在页面入场首帧抢占动画帧预算，且对 NavDisplay 内外都安全。值一旦为 true 保持粘性。
 */
@Composable
fun rememberContentReady(): Boolean {
    val ready = remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        withFrameNanos { }
        ready.value = true
    }

    return ready.value
}
