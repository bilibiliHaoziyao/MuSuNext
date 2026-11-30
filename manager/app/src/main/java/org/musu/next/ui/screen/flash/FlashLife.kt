package org.musu.next.ui.screen.flash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import org.musu.next.R
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.screen.executemoduleaction.LifeLogOutput
import org.musu.next.ui.screen.executemoduleaction.LifeTopBarIconButton
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life Design variant of [FlashScreenMaterial]. Reuses the shared log output area. */
@Composable
fun FlashScreenLife(
    state: FlashUiState,
    actions: FlashScreenActions,
    snackBarHost: SnackbarHostState,
) {
    if (state.showJailbreakWarning) {
        JailbreakWarningDialogLife(
            onConfirm = actions.onConfirmJailbreakWarning,
            onDismiss = actions.onDismissJailbreakWarning,
        )
    }
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(
                when (state.flashingStatus) {
                    FlashingStatus.FLASHING -> R.string.flashing
                    FlashingStatus.SUCCESS -> R.string.flash_success
                    FlashingStatus.FAILED -> R.string.flash_failed
                }
            ),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                LifeTopBarIconButton(Icons.Filled.Save, stringResource(R.string.save_log), actions.onSaveLog)
            },
        )
        Column(modifier = Modifier.fillMaxSize()) {
            LifeLogOutput(text = state.text, modifier = Modifier.weight(1f))
            if (state.flashingStatus == FlashingStatus.SUCCESS) {
                val isReboot = state.showRebootAction
                LifeButton(
                    text = stringResource(if (isReboot) state.rebootLabelRes else R.string.close),
                    onClick = { if (!state.actionInProgress) if (isReboot) actions.onReboot() else actions.onClose() },
                    icon = if (isReboot) Icons.Filled.Refresh else null,
                    enabled = !state.actionInProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = LifeSpace.gutter)
                        .padding(bottom = LifeSpace.lg),
                )
            }
        }
    }
}

private const val JAILBREAK_COUNTDOWN = 10

@Composable
private fun JailbreakWarningDialogLife(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val palette = LocalLifePalette.current
    var countdown by remember { mutableIntStateOf(JAILBREAK_COUNTDOWN) }
    LaunchedEffect(Unit) {
        while (countdown > 0) {
            delay(1000)
            countdown--
        }
    }
    Dialog(onDismissRequest = onDismiss) {
        LifeCard(modifier = Modifier.widthIn(max = LifeSpace.xxxxl * 6)) {
            LifeText(
                text = stringResource(android.R.string.dialog_alert_title),
                color = palette.text,
                fontSize = LifeType.title,
                fontWeight = LifeType.semiBold,
                lineHeight = LifeType.titleLineHeight,
                maxLines = 1,
            )
            Spacer(Modifier.height(LifeSpace.md))
            LifeText(
                text = stringResource(R.string.jailbreak_flash_warning),
                color = palette.textMuted,
                fontSize = LifeType.body,
                lineHeight = LifeType.bodyLineHeight,
                maxLines = 6,
            )
            Spacer(Modifier.height(LifeSpace.lg))
            Box(modifier = Modifier.fillMaxWidth()) {
                LifeButton(
                    text = stringResource(android.R.string.cancel),
                    onClick = onDismiss,
                    style = org.musu.next.ui.component.life.LifeButtonStyle.Secondary,
                    modifier = Modifier.fillMaxWidth(0.45f),
                )
                LifeButton(
                    text = if (countdown > 0) {
                        stringResource(R.string.jailbreak_flash_warning_countdown, countdown)
                    } else {
                        stringResource(R.string.install_next)
                    },
                    onClick = onConfirm,
                    enabled = countdown == 0,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(0.45f),
                )
            }
        }
    }
}
