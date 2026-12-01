package org.musu.next.ui.component.coui

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.musu.next.BuildConfig
import org.musu.next.R
import org.musu.next.ui.component.dialog.rememberLoadingDialog
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.util.getBugreportFile
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private tailrec fun Context.findCouiHostActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findCouiHostActivity()
    else -> null
}

/**
 * COUI 版「发送日志」底部浮层（对应 Material3 `ModalBottomSheet` / LifeSendLogSheet）。
 * 保存到文件 / 分享两个动作的实现、生命周期作用域、加载框与 snackbar 语义与另两套一致；
 * 仅把底栏换成 Foundation 自绘、COUI token 着色的底部卡片（顶部 R24），不出现 Material3 外观。
 */
@Composable
fun CouiSendLogSheet(
    onDismiss: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val context = LocalContext.current
    val activity = context.findCouiHostActivity()
    val logSaved = stringResource(R.string.log_saved)
    val sendLog = stringResource(R.string.send_log)
    val loadingDialog = rememberLoadingDialog()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val palette = LocalCouiPalette.current

    val exportBugreportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/gzip")
    ) { uri: Uri? ->
        if (uri == null) {
            onDismiss()
            return@rememberLauncherForActivityResult
        }
        val lifecycleScope = activity?.lifecycleScope ?: scope
        lifecycleScope.launch {
            loadingDialog.show()
            try {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { output ->
                        getBugreportFile(context).inputStream().use {
                            it.copyTo(output)
                        }
                    }
                }
            } finally {
                loadingDialog.hide()
            }
            onDismiss()
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(logSaved)
        }
    }

    val sheetShape = RoundedCornerShape(topStart = CouiRadius.r24, topEnd = CouiRadius.r24)
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface, sheetShape)
                    .navigationBarsPadding()
                    .padding(top = CouiSpace.lg, bottom = CouiSpace.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                CouiText(
                    text = sendLog,
                    color = palette.text,
                    fontSize = CouiType.title,
                    fontWeight = CouiType.medium,
                    maxLines = 1,
                )
                Spacer(Modifier.height(CouiSpace.xl))
                Row(verticalAlignment = Alignment.Top) {
                    CouiSheetAction(
                        icon = Icons.Filled.Save,
                        label = stringResource(id = R.string.save_log),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH_mm")
                            val current = LocalDateTime.now().format(formatter)
                            exportBugreportLauncher.launch("MuSuNext_bugreport_${current}.tar.gz")
                        },
                    )
                    Spacer(Modifier.width(CouiSpace.xl))
                    CouiSheetAction(
                        icon = Icons.Filled.Share,
                        label = sendLog,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            scope.launch {
                                val bugreport = loadingDialog.withLoading {
                                    withContext(Dispatchers.IO) {
                                        getBugreportFile(context)
                                    }
                                }
                                val uri: Uri = FileProvider.getUriForFile(
                                    context, "${BuildConfig.APPLICATION_ID}.fileprovider", bugreport
                                )
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    setDataAndType(uri, "application/gzip")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, sendLog))
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CouiSheetAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    val shape = RoundedCornerShape(CouiRadius.r12)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(palette.bar, shape)
                .couiPressable(
                    enabled = true,
                    onClick = onClick,
                    pressedColor = palette.cardPressed,
                    focusColor = palette.focus,
                    hoverColor = palette.hoverOverlay(),
                    shapeRadius = CouiRadius.r12,
                    showFocusRing = false,
                ),
            contentAlignment = Alignment.Center,
        ) {
            CouiIcon(icon, null, palette.accent, Modifier.size(24.dp))
        }
        Spacer(Modifier.height(CouiSpace.sm))
        CouiText(
            text = label,
            color = palette.textMuted,
            fontSize = CouiType.body,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}
