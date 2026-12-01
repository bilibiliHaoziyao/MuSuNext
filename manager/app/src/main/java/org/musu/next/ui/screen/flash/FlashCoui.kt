package org.musu.next.ui.screen.flash

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiDialogActions
import org.musu.next.ui.component.coui.CouiDialogFrame
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiLogOutput
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI variant of [FlashScreenLife]. */
@Composable
fun FlashScreenCoui(
    state: FlashUiState,
    actions: FlashScreenActions,
    snackBarHost: SnackbarHostState,
) {
    if (state.showJailbreakWarning) {
        CouiJailbreakWarningDialog(
            onConfirm = actions.onConfirmJailbreakWarning,
            onDismiss = actions.onDismissJailbreakWarning,
        )
    }
    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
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
                val palette = LocalCouiPalette.current
                Box(
                    modifier = Modifier
                        .size(CouiSpace.touchTarget)
                        .couiPressable(true, actions.onSaveLog, palette.cardPressed, palette.focus, palette.hoverOverlay(), CouiRadius.r8, showFocusRing = false),
                    contentAlignment = Alignment.Center,
                ) {
                    CouiIcon(Icons.Filled.Save, stringResource(R.string.save_log), palette.text, Modifier.size(24.dp))
                }
            },
        )
        Column(modifier = Modifier.fillMaxSize()) {
            CouiLogOutput(text = state.text, modifier = Modifier.weight(1f))
            if (state.flashingStatus == FlashingStatus.SUCCESS) {
                val isReboot = state.showRebootAction
                CouiButton(
                    text = stringResource(if (isReboot) state.rebootLabelRes else R.string.close),
                    onClick = { if (!state.actionInProgress) if (isReboot) actions.onReboot() else actions.onClose() },
                    icon = if (isReboot) Icons.Filled.Refresh else null,
                    enabled = !state.actionInProgress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CouiSpace.pageGutter)
                        .padding(bottom = CouiSpace.lg),
                )
            }
        }
    }
}

private const val JAILBREAK_COUNTDOWN = 10

@Composable
private fun CouiJailbreakWarningDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val palette = LocalCouiPalette.current
    var countdown by remember { mutableIntStateOf(JAILBREAK_COUNTDOWN) }
    LaunchedEffect(Unit) {
        while (countdown > 0) {
            delay(1000)
            countdown--
        }
    }
    CouiDialogFrame(
        visible = true,
        onDismissRequest = onDismiss,
        title = stringResource(android.R.string.dialog_alert_title),
    ) {
        CouiText(
            text = stringResource(R.string.jailbreak_flash_warning),
            color = palette.textMuted,
            fontSize = CouiType.body,
            lineHeight = CouiType.bodyLineHeight,
            maxLines = 6,
        )
        CouiDialogActions(
            confirmText = if (countdown > 0) {
                stringResource(R.string.jailbreak_flash_warning_countdown, countdown)
            } else {
                stringResource(R.string.install_next)
            },
            onConfirm = onConfirm,
            confirmEnabled = countdown == 0,
            dismissText = stringResource(android.R.string.cancel),
            onDismiss = onDismiss,
        )
    }
}
