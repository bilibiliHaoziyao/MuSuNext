package org.musu.next.ui.component.dialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.data.registry.RegistryUrls
import org.musu.next.ui.component.life.LifeDialogActions
import org.musu.next.ui.component.life.LifeDialogFrame
import org.musu.next.ui.component.life.LifeIndeterminateBar
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.markdown.MarkdownContent
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 版加载框（对应 [LoadingDialogMaterial] / [LoadingDialogMiuix]）。
 *
 * 不可关闭（返回键与点击外部均不生效），surface 卡 + 不确定进度条，语义与另两套一致。
 */
@Composable
fun LoadingDialogLife(showDialog: MutableState<Boolean>) {
    val palette = LocalLifePalette.current
    LifeDialogFrame(
        visible = showDialog.value,
        onDismissRequest = { },
        dismissOnBackPress = false,
        dismissOnClickOutside = false,
    ) {
        LifeText(
            text = stringResource(R.string.processing),
            color = palette.text,
            fontSize = LifeType.body,
            maxLines = 1,
        )
        Spacer(Modifier.height(LifeSpace.lg))
        LifeIndeterminateBar()
    }
}

/**
 * Life 版确认框（对应 [ConfirmDialogMaterial] / [ConfirmDialogMiuix]）。
 *
 * 内容区支持 md / HTML / 受限 registry 内容（沿用 [MarkdownContent]，与另两套完全同一条渲染链）；
 * 内容超过 420dp 时内部滚动，按钮区固定可见。
 */
@Composable
fun ConfirmDialogLife(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
) {
    val palette = LocalLifePalette.current
    LifeDialogFrame(
        visible = showDialog.value,
        onDismissRequest = {
            dismiss()
            showDialog.value = false
        },
        title = visuals.title,
    ) {
        visuals.content?.let { content ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                when {
                    // Registry content (and any HTML, which only comes from the registry) is rendered locked down.
                    visuals.isRestricted || visuals.isHtml -> MarkdownContent(
                        content = content,
                        isMarkdown = !visuals.isHtml,
                        restrictedBaseUrl = RegistryUrls.DEFAULT_BASE_URL,
                    )

                    visuals.isMarkdown -> MarkdownContent(content = content, isMarkdown = true)

                    else -> LifeText(
                        text = content,
                        color = palette.text,
                        fontSize = LifeType.caption,
                        lineHeight = LifeType.captionLineHeight,
                        maxLines = Int.MAX_VALUE,
                    )
                }
            }
        }
        LifeDialogActions(
            confirmText = visuals.confirm ?: stringResource(android.R.string.ok),
            onConfirm = {
                confirm()
                showDialog.value = false
            },
            dismissText = visuals.dismiss ?: stringResource(android.R.string.cancel),
            onDismiss = {
                dismiss()
                showDialog.value = false
            },
        )
    }
}
