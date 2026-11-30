package org.musu.next.ui.component.life

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.getBugreportFile
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private tailrec fun Context.findHostActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

/**
 * Life 版「发送日志」底部浮层（对应 Material3 `ModalBottomSheet` 版本）。
 *
 * 保存到文件 / 分享两个动作的实现、生命周期作用域、加载框与 snackbar 语义全部照抄
 * [org.musu.next.ui.component.material.SendLogBottomSheet]；仅把 Material3 底栏换成
 * Foundation 自绘的底部卡片，让 Life 风格下不再出现 Material3 外观。
 */
@Composable
fun LifeSendLogSheet(
    onDismiss: () -> Unit,
    snackbarHostState: SnackbarHostState,
) {
    val context = LocalContext.current
    val activity = context.findHostActivity()
    val logSaved = stringResource(R.string.log_saved)
    val sendLog = stringResource(R.string.send_log)
    val loadingDialog = rememberLoadingDialog()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val palette = LocalLifePalette.current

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

    val sheetShape = RoundedCornerShape(topStart = LifeRadius.r16, topEnd = LifeRadius.r16)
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
                    .border(LifeSpace.hairline, palette.outline, sheetShape)
                    .navigationBarsPadding()
                    .padding(top = LifeSpace.lg, bottom = LifeSpace.xxl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                LifeText(
                    text = sendLog,
                    color = palette.text,
                    fontSize = LifeType.title,
                    fontWeight = LifeType.semiBold,
                    maxLines = 1,
                )
                Spacer(Modifier.height(LifeSpace.xl))
                Row(verticalAlignment = Alignment.Top) {
                    SheetAction(
                        icon = Icons.Filled.Save,
                        label = stringResource(id = R.string.save_log),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH_mm")
                            val current = LocalDateTime.now().format(formatter)
                            exportBugreportLauncher.launch("MuSuNext_bugreport_${current}.tar.gz")
                        },
                    )
                    Spacer(Modifier.width(LifeSpace.xxxl))
                    SheetAction(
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

                                context.startActivity(
                                    Intent.createChooser(
                                        shareIntent, sendLog
                                    )
                                )
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r12)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(palette.surfaceAlt, shape)
                .border(LifeSpace.hairline, palette.outline, shape)
                .lifePressable(enabled = true, onClick = onClick, pressedColor = palette.background),
            contentAlignment = Alignment.Center,
        ) {
            LifeIcon(
                imageVector = icon,
                contentDescription = null,
                tint = palette.accent,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(LifeSpace.sm))
        LifeText(
            text = label,
            color = palette.textMuted,
            fontSize = LifeType.meta,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}
