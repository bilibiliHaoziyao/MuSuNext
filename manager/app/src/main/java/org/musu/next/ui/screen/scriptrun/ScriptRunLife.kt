package org.musu.next.ui.screen.scriptrun

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.data.script.PreparedScript
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life Design variant of [ScriptRunScreenMaterial]. Parameter form and source live in Sections. */
@Composable
internal fun ScriptRunScreenLife(state: ScriptRunUiState, actions: ScriptRunActions) {
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(R.string.script_run_title),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        when {
            state.phase == ScriptRunPhase.FAILED -> FailedView(state, actions)
            state.prepared == null -> PreparingView()
            else -> ReadyView(state, state.prepared, actions)
        }
    }
}

@Composable
private fun FailedView(state: ScriptRunUiState, actions: ScriptRunActions) {
    val palette = LocalLifePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(LifeSpace.gutter),
    ) {
        LifeCard {
            LifeText(
                text = stringResource(R.string.script_error_title),
                color = palette.danger,
                fontSize = LifeType.title,
                fontWeight = LifeType.semiBold,
                lineHeight = LifeType.titleLineHeight,
                maxLines = 1,
            )
            Spacer(Modifier.height(LifeSpace.sm))
            LifeText(
                text = state.error.orEmpty(),
                color = palette.textMuted,
                fontSize = LifeType.body,
                lineHeight = LifeType.bodyLineHeight,
                maxLines = 8,
            )
        }
        if (state.offerInstall) {
            Spacer(Modifier.height(LifeSpace.md))
            InstallAnywayCardLife(actions)
        }
    }
}

@Composable
private fun PreparingView() {
    val palette = LocalLifePalette.current
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LifeText(
                text = stringResource(R.string.script_preparing),
                color = palette.textMuted,
                fontSize = LifeType.body,
                lineHeight = LifeType.bodyLineHeight,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun ReadyView(state: ScriptRunUiState, prepared: PreparedScript, actions: ScriptRunActions) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = LifeSpace.gutter)
            .padding(bottom = LifeSpace.xxl),
    ) {
        ScriptInfoLife(state, prepared)
        if (state.offerInstall) {
            Spacer(Modifier.height(LifeSpace.md))
            InstallAnywayCardLife(actions)
        }
        ParamsFormLife(state, prepared, actions)
        Spacer(Modifier.height(LifeSpace.md))
        SourceSectionLife(prepared)
        Spacer(Modifier.height(LifeSpace.lg))
        LifeButton(
            text = stringResource(R.string.script_run),
            onClick = actions.onRun,
            enabled = state.canRun,
            icon = Icons.Filled.PlayArrow,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
internal fun InstallAnywayCardLife(actions: ScriptRunActions) {
    val palette = LocalLifePalette.current
    LifeCard {
        LifeText(
            text = stringResource(R.string.script_local_notice),
            color = palette.textMuted,
            fontSize = LifeType.body,
            lineHeight = LifeType.bodyLineHeight,
            maxLines = 4,
        )
        Spacer(Modifier.height(LifeSpace.sm))
        LifeButton(
            text = stringResource(R.string.script_install_anyway),
            onClick = actions.onInstallAsModule,
            style = org.musu.next.ui.component.life.LifeButtonStyle.Secondary,
        )
    }
}

@Composable
private fun ScriptInfoLife(state: ScriptRunUiState, prepared: PreparedScript) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val manifest = prepared.manifest
    LifeCard {
        LifeText(
            text = manifest.name,
            color = LocalLifePalette.current.text,
            fontSize = LifeType.title,
            fontWeight = LifeType.semiBold,
            lineHeight = LifeType.titleLineHeight,
            maxLines = 1,
        )
        Spacer(Modifier.height(LifeSpace.xs))
        LifeText(
            text = scriptSubtitle(manifest.id, manifest.version, manifest.versionCode),
            color = LocalLifePalette.current.textMuted,
            fontSize = LifeType.caption,
            fontFamily = LifeType.mono,
            maxLines = 1,
        )
        if (manifest.author.isNotBlank()) {
            LifeText(
                text = "${stringResource(R.string.module_author)}: ${manifest.author}",
                color = LocalLifePalette.current.textMuted,
                fontSize = LifeType.caption,
                maxLines = 1,
            )
        }
        if (manifest.description.isNotBlank()) {
            Spacer(Modifier.height(LifeSpace.xs))
            LifeText(
                text = manifest.description,
                color = LocalLifePalette.current.textMuted,
                fontSize = LifeType.body,
                lineHeight = LifeType.bodyLineHeight,
                maxLines = 3,
            )
        }
        Spacer(Modifier.height(LifeSpace.sm))
        LifeText(
            text = stringResource(R.string.script_notice),
            color = LocalLifePalette.current.text,
            fontSize = LifeType.caption,
            maxLines = 1,
        )
        LifeText(
            text = lastRunText(context, state.lastRun),
            color = LocalLifePalette.current.textMuted,
            fontSize = LifeType.caption,
            fontFamily = LifeType.mono,
            maxLines = 1,
        )
    }
}
