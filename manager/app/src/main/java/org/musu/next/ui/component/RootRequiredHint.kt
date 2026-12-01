package org.musu.next.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon as MaterialIcon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text as MaterialText
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.musu.next.Natives
import org.musu.next.R
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.lifePressable
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.theme.LocalLifePalette
import top.yukonga.miuix.kmp.basic.Icon as MiuixIcon
import top.yukonga.miuix.kmp.basic.Text as MiuixText
import top.yukonga.miuix.kmp.basic.TextButton as MiuixTextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * KernelSU 是否可用。判据与 [KsuIsValid] 完全一致（同一处真相，不另造一套判断）：
 * 必须是以管理器身份运行、且拿得到内核版本号，才算「有可用的内核」。
 */
fun isKernelSuAvailable(): Boolean {
    val isManager = Natives.isManager
    val ksuVersion = if (isManager) Natives.version else null
    return ksuVersion != null
}

/**
 * 未安装内核时的**整页**提示（四套风格同构：图标 + 标题 + 说明 + 安装入口）。
 *
 * 0.0.14 放开了未安装态的滑动，未安装用户能进到每一个 root 依赖页。
 * 这些页面此前是白屏或更糟的**误导性空态**（「暂无模块」「暂无审计记录」暗示数据真的为空）。
 * 这里的契约是：不伪造任何既成事实，只说明「为什么这里是空的」并给出唯一出路。
 *
 * 与 [KsuIsValid] 的分工：那个只包 section（无 else 分支），整页门控用显式 `if` + 本组件。
 *
 * @param title 页面标题，会出现在顶栏（与页面原有标题一致，避免未安装态像换了一个页面）。
 * @param onInstallClick 安装入口，调用方传 `{ navigator.push(Route.Install) }`（与首页同一条路径）。
 * @param onBack 返回回调；push 进来的页面传 `navigator.pop()`，主 Pager 的 tab 页传 null（不显示返回箭头）。
 */
@Composable
fun RootRequiredHint(
    title: String,
    onInstallClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
) {
    when (LocalUiMode.current) {
        UiMode.Material -> RootRequiredHintMaterial(title, onInstallClick, onBack, modifier)
        UiMode.Miuix -> RootRequiredHintMiuix(title, onInstallClick, onBack, modifier)
        UiMode.Life -> RootRequiredHintLife(title, onInstallClick, onBack, modifier)
        UiMode.Coui -> RootRequiredHintCoui(title, onInstallClick, onBack, modifier)
    }
}

/* ---------------------------------------------------------------- Material */

@Composable
private fun RootRequiredHintMaterial(
    title: String,
    onInstallClick: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        TopAppBar(
            title = { MaterialText(text = title) },
            navigationIcon = {
                if (onBack != null) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center,
                    ) {
                        MaterialIcon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            // 纯图标按钮：没有可见文字，读屏只能靠这个名称。
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface,
                titleContentColor = MaterialTheme.colorScheme.onSurface,
            ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MaterialIcon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(40.dp),
                )
                MaterialText(
                    text = stringResource(R.string.root_required_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                MaterialText(
                    text = stringResource(R.string.root_required_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                Button(onClick = onInstallClick) {
                    MaterialText(text = stringResource(R.string.root_required_action))
                }
            }
        }
    }
}

/* ------------------------------------------------------------------ Miuix */

@Composable
private fun RootRequiredHintMiuix(
    title: String,
    onInstallClick: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MiuixTheme.colorScheme.surface)
                .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) {
                    MiuixIcon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        // 纯图标按钮：没有可见文字，读屏只能靠这个名称。
                        contentDescription = stringResource(R.string.action_back),
                        tint = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(4.dp))
            }
            MiuixText(
                text = title,
                color = MiuixTheme.colorScheme.onSurface,
                fontSize = 20.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MiuixIcon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.error,
                    modifier = Modifier.size(40.dp),
                )
                MiuixText(
                    text = stringResource(R.string.root_required_title),
                    color = MiuixTheme.colorScheme.onSurface,
                    fontSize = 17.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                    textAlign = TextAlign.Center,
                )
                MiuixText(
                    text = stringResource(R.string.root_required_desc),
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
                MiuixTextButton(
                    text = stringResource(R.string.root_required_action),
                    onClick = onInstallClick,
                )
            }
        }
    }
}

/* ------------------------------------------------------------------- Life */

@Composable
private fun RootRequiredHintLife(
    title: String,
    onInstallClick: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLifePalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
                .heightIn(min = 56.dp)
                .padding(horizontal = LifeSpace.gutter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .size(LifeSpace.touchTarget)
                        .lifePressable(
                            enabled = true,
                            onClick = onBack,
                            pressedColor = palette.surfaceAlt,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    LifeIcon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        // 纯图标按钮：没有可见文字，读屏只能靠这个名称。
                        contentDescription = stringResource(R.string.action_back),
                        tint = palette.text,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(LifeSpace.xs))
            }
            LifeText(
                text = title,
                color = palette.text,
                fontSize = LifeType.title,
                fontWeight = LifeType.semiBold,
                lineHeight = LifeType.titleLineHeight,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(LifeSpace.xl),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LifeIcon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = palette.danger,
                    modifier = Modifier.size(40.dp),
                )
                Spacer(Modifier.height(LifeSpace.md))
                LifeText(
                    text = stringResource(R.string.root_required_title),
                    color = palette.text,
                    fontSize = LifeType.body,
                    fontWeight = LifeType.semiBold,
                    lineHeight = LifeType.bodyLineHeight,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
                Spacer(Modifier.height(LifeSpace.sm))
                LifeText(
                    text = stringResource(R.string.root_required_desc),
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    lineHeight = LifeType.captionLineHeight,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                )
                Spacer(Modifier.height(LifeSpace.lg))
                LifeButton(
                    text = stringResource(R.string.root_required_action),
                    onClick = onInstallClick,
                    style = LifeButtonStyle.Primary,
                )
            }
        }
    }
}

/* ------------------------------------------------------------------- COUI */

@Composable
private fun RootRequiredHintCoui(
    title: String,
    onInstallClick: () -> Unit,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCouiPalette.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .windowInsetsPadding(WindowInsets.statusBars.only(WindowInsetsSides.Top))
                .heightIn(min = 56.dp)
                .padding(horizontal = CouiSpace.pageGutter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .size(CouiSpace.touchTarget)
                        .couiPressable(
                            true,
                            onBack,
                            palette.cardPressed,
                            palette.focus,
                            palette.hoverOverlay(),
                            CouiRadius.r8,
                            showFocusRing = false,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    CouiIcon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        // 纯图标按钮：没有可见文字，读屏只能靠这个名称。
                        contentDescription = stringResource(R.string.action_back),
                        tint = palette.text,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.width(CouiSpace.xs))
            }
            CouiText(
                text = title,
                color = palette.text,
                fontSize = CouiType.title,
                fontWeight = CouiType.medium,
                lineHeight = CouiType.titleLineHeight,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(CouiSpace.xl),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CouiIcon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = palette.error,
                    modifier = Modifier.size(40.dp),
                )
                Spacer(Modifier.height(CouiSpace.md))
                CouiText(
                    text = stringResource(R.string.root_required_title),
                    color = palette.text,
                    fontSize = CouiType.content,
                    fontWeight = CouiType.medium,
                    lineHeight = CouiType.contentLineHeight,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )
                Spacer(Modifier.height(CouiSpace.sm))
                CouiText(
                    text = stringResource(R.string.root_required_desc),
                    color = palette.textMuted,
                    fontSize = CouiType.body,
                    lineHeight = CouiType.bodyLineHeight,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                )
                Spacer(Modifier.height(CouiSpace.lg))
                CouiButton(
                    text = stringResource(R.string.root_required_action),
                    onClick = onInstallClick,
                    style = CouiButtonStyle.Primary,
                )
            }
        }
    }
}
