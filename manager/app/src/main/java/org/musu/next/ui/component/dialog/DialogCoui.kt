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
import org.musu.next.ui.component.coui.CouiDialogActions
import org.musu.next.ui.component.coui.CouiDialogFrame
import org.musu.next.ui.component.coui.CouiIndeterminateBar
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.markdown.MarkdownContent
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 版加载框（对应 LoadingDialogLife / LoadingDialogMaterial / LoadingDialogMiuix）。
 * 不可关闭（返回键与点击外部均不生效），surface 卡 R24 + 不确定进度条，语义一致。
 */
@Composable
fun LoadingDialogCoui(showDialog: MutableState<Boolean>) {
    val palette = LocalCouiPalette.current
    CouiDialogFrame(
        visible = showDialog.value,
        onDismissRequest = { },
        dismissOnBackPress = false,
        dismissOnClickOutside = false,
    ) {
        CouiText(
            text = stringResource(R.string.processing),
            color = palette.text,
            fontSize = CouiType.content,
            maxLines = 1,
        )
        Spacer(Modifier.height(CouiSpace.lg))
        CouiIndeterminateBar()
    }
}

/**
 * COUI 版确认框（对应 ConfirmDialogLife）。
 * 内容区支持 md / HTML / 受限 registry 内容（沿用 MarkdownContent，与另三套同一条渲染链）；
 * 内容超过 420dp 时内部滚动，按钮区固定可见。
 */
@Composable
fun ConfirmDialogCoui(
    visuals: ConfirmDialogVisuals,
    confirm: () -> Unit,
    dismiss: () -> Unit,
    showDialog: MutableState<Boolean>,
) {
    val palette = LocalCouiPalette.current
    CouiDialogFrame(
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
                    visuals.isRestricted || visuals.isHtml -> MarkdownContent(
                        content = content,
                        isMarkdown = !visuals.isHtml,
                        restrictedBaseUrl = RegistryUrls.DEFAULT_BASE_URL,
                    )

                    visuals.isMarkdown -> MarkdownContent(content = content, isMarkdown = true)

                    else -> CouiText(
                        text = content,
                        color = palette.text,
                        fontSize = CouiType.body,
                        lineHeight = CouiType.bodyLineHeight,
                        maxLines = Int.MAX_VALUE,
                    )
                }
            }
        }
        CouiDialogActions(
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
