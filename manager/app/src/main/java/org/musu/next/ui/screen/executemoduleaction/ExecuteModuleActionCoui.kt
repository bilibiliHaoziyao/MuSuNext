package org.musu.next.ui.screen.executemoduleaction

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiButtonStyle
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiLogOutput
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.CouiTone
import org.musu.next.ui.component.coui.CouiStatusTag
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI variant of [ExecuteModuleActionScreenLife]. */
@Composable
fun ExecuteModuleActionScreenCoui(
    state: ExecuteModuleActionUiState,
    actions: ExecuteModuleActionScreenActions,
    snackBarHost: SnackbarHostState,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
            title = state.title ?: stringResource(R.string.action),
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
            state.resultNotice?.let { CouiResultNotice(it, Modifier.padding(horizontal = CouiSpace.pageGutter)) }
            if (state.isComplete) {
                CouiButton(
                    text = stringResource(R.string.close),
                    onClick = actions.onClose,
                    icon = Icons.Filled.Close,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = CouiSpace.pageGutter)
                        .padding(bottom = CouiSpace.lg),
                )
            }
        }
    }
}

@Composable
private fun CouiResultNotice(notice: ActionResultNotice, modifier: Modifier = Modifier) {
    val palette = LocalCouiPalette.current
    val tone = when (notice.kind) {
        ActionResultKind.SUCCESS -> CouiTone.Success
        ActionResultKind.NOT_APPLICABLE -> CouiTone.Info
        ActionResultKind.FAILURE -> CouiTone.Danger
    }
    val fg = when (notice.kind) {
        ActionResultKind.SUCCESS -> palette.successText
        ActionResultKind.NOT_APPLICABLE -> palette.infoText
        ActionResultKind.FAILURE -> palette.errorText
    }
    CouiCard(modifier = modifier.padding(top = CouiSpace.sm)) {
        CouiStatusTag(text = notice.text, tone = tone)
        Spacer(Modifier.height(CouiSpace.xs))
        CouiText(notice.text, fg, CouiType.body, lineHeight = CouiType.bodyLineHeight, maxLines = 3)
    }
}
