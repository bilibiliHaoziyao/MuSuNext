package org.musu.next.ui.component

import androidx.compose.runtime.Composable
import org.musu.next.Natives

/**
 * Root-only 内容的门控：只有真正拿到 manager 版本时才渲染 [content]。
 * 未安装态直接隐藏该 section，不渲染假状态、不伪造成功回执（AC-17）。
 * 调用方应只包裹需要 root 的 section，不要包裹整页导航或设置页。
 */
@Composable
fun KsuIsValid(
    content: @Composable () -> Unit
) {
    val isManager = Natives.isManager
    val ksuVersion = if (isManager) Natives.version else null

    if (ksuVersion != null) {
        content()
    }
}
