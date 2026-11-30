package org.musu.next.ui.screen.executemoduleaction

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life Design variant of [ExecuteModuleActionScreenMaterial]. Exposes [LifeLogOutput] and
 * [LifeTopBarIconButton] for reuse by Flash and ScriptRun (shared output area).
 */
@Composable
fun ExecuteModuleActionScreenLife(
    state: ExecuteModuleActionUiState,
    actions: ExecuteModuleActionScreenActions,
    snackBarHost: SnackbarHostState,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = state.title ?: stringResource(R.string.action),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                LifeTopBarIconButton(Icons.Filled.Save, stringResource(R.string.save_log), actions.onSaveLog)
            },
        )
        Column(modifier = Modifier.fillMaxSize()) {
            LifeLogOutput(text = state.text, modifier = Modifier.weight(1f))
            state.resultNotice?.let { ResultNoticeLife(it, Modifier.padding(horizontal = LifeSpace.gutter)) }
            if (state.isComplete) {
                LifeButton(
                    text = stringResource(R.string.close),
                    onClick = actions.onClose,
                    icon = Icons.Filled.Close,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = LifeSpace.gutter)
                        .padding(bottom = LifeSpace.lg),
                )
            }
        }
    }
}

/** Reusable mono log area with auto-scroll to bottom, shared by Flash and ScriptRun. */
@Composable
internal fun LifeLogOutput(text: String, modifier: Modifier = Modifier) {
    val palette = LocalLifePalette.current
    val scrollState = rememberScrollState()
    LaunchedEffect(text) { scrollState.animateScrollTo(scrollState.maxValue) }
    SelectionContainer {
        LifeText(
            text = text,
            color = palette.text,
            fontSize = LifeType.caption,
            fontFamily = LifeType.mono,
            lineHeight = LifeType.captionLineHeight,
            modifier = modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(LifeSpace.gutter),
            maxLines = Int.MAX_VALUE,
            overflow = androidx.compose.ui.text.style.TextOverflow.Clip,
        )
    }
}

/** Small icon action for [LifeTopBar]'s actions slot (44dp touch target). */
@Composable
internal fun LifeTopBarIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = LocalLifePalette.current
    Box(
        modifier = Modifier
            .size(LifeSpace.touchTarget)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LifeIcon(icon, description, palette.text, Modifier.size(LifeSpace.xl))
    }
}

@Composable
private fun ResultNoticeLife(notice: ActionResultNotice, modifier: Modifier = Modifier) {
    val palette = LocalLifePalette.current
    val fg = when (notice.kind) {
        ActionResultKind.SUCCESS -> palette.success
        ActionResultKind.NOT_APPLICABLE -> palette.info
        ActionResultKind.FAILURE -> palette.danger
    }
    LifeCard(modifier = modifier.padding(top = LifeSpace.sm)) {
        LifeText(
            text = notice.text,
            color = fg,
            fontSize = LifeType.body,
            lineHeight = LifeType.bodyLineHeight,
            maxLines = 3,
        )
    }
    Spacer(Modifier.height(LifeSpace.xs))
}
