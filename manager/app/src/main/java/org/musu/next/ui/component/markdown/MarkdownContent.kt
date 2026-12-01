package org.musu.next.ui.component.markdown

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator

@Composable
fun MarkdownContent(
    content: String,
    isMarkdown: Boolean,
    restrictedBaseUrl: String? = null,
) {
    val uiMode = LocalUiMode.current
    var loaded by remember(content, isMarkdown) { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (loaded) 1f else 0f,
        animationSpec = tween(durationMillis = 300),
        label = "MarkdownContentAlpha",
    )
    val placeholderAlpha by animateFloatAsState(
        targetValue = if (loaded) 0f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "MarkdownContentPlaceholderAlpha",
    )
    val containerColor = when (uiMode) {
        UiMode.Material -> MaterialTheme.colorScheme.surfaceContainerHigh
        UiMode.Miuix -> null
        UiMode.Life -> null
        // COUI 走自绘 token，不借用 M3 tonal 容器（下方 loading 用 CouiIndeterminateBar）。
        UiMode.Coui -> null
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (uiMode == UiMode.Miuix) it.animateContentSize(animationSpec = tween(durationMillis = 300)) else it }
    ) {
        Box(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .graphicsLayer { this.alpha = alpha }
        ) {
            GithubMarkdown(
                content = content,
                isMarkdown = isMarkdown,
                onLoadingChange = { loaded = !it },
                containerColor = containerColor,
                restrictedBaseUrl = restrictedBaseUrl,
            )
        }
        if (placeholderAlpha > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 64.dp)
                    .graphicsLayer { this.alpha = placeholderAlpha },
                contentAlignment = Alignment.Center,
            ) {
                when (LocalUiMode.current) {
                    UiMode.Life -> Box(modifier = Modifier.width(120.dp)) {
                        org.musu.next.ui.component.life.LifeIndeterminateBar()
                    }

                    UiMode.Coui -> Box(modifier = Modifier.width(120.dp)) {
                        org.musu.next.ui.component.coui.CouiIndeterminateBar()
                    }

                    UiMode.Material -> LoadingIndicator()
                    UiMode.Miuix -> InfiniteProgressIndicator()
                }
            }
        }
    }
}
