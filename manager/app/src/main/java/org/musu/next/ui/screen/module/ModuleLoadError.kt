package org.musu.next.ui.screen.module

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card as MaterialCard
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.musu.next.R
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.theme.LocalLifePalette
import top.yukonga.miuix.kmp.basic.Card as MiuixCard
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 模块列表**读取失败**的整页提示（四套风格一致的一份）。
 *
 * 与「暂无模块」严格区分：`repo.getModules()` 抛异常时列表也是空的，但那不代表用户没装模块。
 * 把异常吞成 `emptyList()` 会让装了 KernelSU 但 ksud 异常的设备显示「没有安装模块」，
 * 用户会以为自己模块全丢了。这里给图标 + 文案 + 具体原因 + 重试。
 *
 * @param message 失败原因（异常 message）；为空时只显示通用标题。
 * @param onRetry 重试入口，复用页面已有的刷新动作（`ModuleActions.onRefresh`）。
 */
@Composable
fun ModuleLoadErrorState(
    message: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> ModuleLoadErrorMaterial(message, onRetry, modifier)
        UiMode.Miuix -> ModuleLoadErrorMiuix(message, onRetry, modifier)
        UiMode.Life -> ModuleLoadErrorLife(message, onRetry, modifier)
        UiMode.Coui -> ModuleLoadErrorCoui(message, onRetry, modifier)
    }
}

@Composable
private fun errorDetail(message: String?): String? =
    message?.takeIf { it.isNotBlank() }?.let { stringResource(R.string.module_load_failed_detail, it) }

@Composable
private fun ModuleLoadErrorMaterial(message: String?, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val detail = errorDetail(message)
    MaterialCard(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MaterialIcon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(32.dp),
            )
            MaterialText(
                text = stringResource(R.string.module_load_failed),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            if (detail != null) {
                MaterialText(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Button(onClick = onRetry) {
                MaterialText(text = stringResource(R.string.network_retry))
            }
        }
    }
}

@Composable
private fun ModuleLoadErrorMiuix(message: String?, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val detail = errorDetail(message)
    MiuixCard(
        modifier = modifier.fillMaxWidth(),
        insideMargin = PaddingValues(24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MiuixIcon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = MiuixTheme.colorScheme.error,
                modifier = Modifier.size(32.dp),
            )
            MiuixText(
                text = stringResource(R.string.module_load_failed),
                color = MiuixTheme.colorScheme.onSurface,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                fontSize = 17.sp,
                textAlign = TextAlign.Center,
            )
            if (detail != null) {
                MiuixText(
                    text = detail,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
            }
            MiuixTextButton(
                text = stringResource(R.string.network_retry),
                onClick = onRetry,
            )
        }
    }
}

@Composable
private fun ModuleLoadErrorLife(message: String?, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalLifePalette.current
    val detail = errorDetail(message)
    LifeCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LifeIcon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = palette.danger,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.height(LifeSpace.md))
            LifeText(
                text = stringResource(R.string.module_load_failed),
                color = palette.text,
                fontSize = LifeType.body,
                lineHeight = LifeType.bodyLineHeight,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            if (detail != null) {
                Spacer(Modifier.height(LifeSpace.sm))
                LifeText(
                    text = detail,
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    lineHeight = LifeType.captionLineHeight,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                )
            }
            Spacer(Modifier.height(LifeSpace.md))
            LifeButton(
                text = stringResource(R.string.network_retry),
                onClick = onRetry,
                style = LifeButtonStyle.Secondary,
            )
        }
    }
}

@Composable
private fun ModuleLoadErrorCoui(message: String?, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalCouiPalette.current
    val detail = errorDetail(message)
    CouiCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CouiIcon(
                imageVector = Icons.Outlined.ErrorOutline,
                contentDescription = null,
                tint = palette.error,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.height(CouiSpace.md))
            CouiText(
                text = stringResource(R.string.module_load_failed),
                color = palette.text,
                fontSize = CouiType.content,
                fontWeight = CouiType.medium,
                lineHeight = CouiType.contentLineHeight,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
            if (detail != null) {
                Spacer(Modifier.height(CouiSpace.sm))
                CouiText(
                    text = detail,
                    color = palette.textMuted,
                    fontSize = CouiType.body,
                    lineHeight = CouiType.bodyLineHeight,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                )
            }
            Spacer(Modifier.height(CouiSpace.md))
            CouiButton(
                text = stringResource(R.string.network_retry),
                onClick = onRetry,
                style = CouiButtonStyle.Secondary,
            )
        }
    }
}
