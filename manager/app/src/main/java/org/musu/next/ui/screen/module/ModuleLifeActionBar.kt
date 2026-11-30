package org.musu.next.ui.screen.module

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.musu.next.R
import org.musu.next.data.model.Module
import org.musu.next.data.model.ModuleUpdateInfo
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

@Composable
internal fun ModuleActionsLife(
    module: Module,
    updateInfo: ModuleUpdateInfo,
    actions: ModuleActions,
    onModuleAddShortcut: (ShortcutType) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val updateUrl = updateInfo.downloadUrl
    val actionButtonsEnabled = !module.remove && module.enabled
    val hasUpdate = updateUrl.isNotEmpty()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AnimatedVisibility(visible = actionButtonsEnabled, enter = fadeIn(), exit = fadeOut()) {
            Row(horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm)) {
                if (module.hasActionScript) {
                    LifeButton(
                        text = stringResource(R.string.action),
                        onClick = { actions.onExecuteModuleAction(module) },
                        style = LifeButtonStyle.Secondary,
                        icon = Icons.Outlined.PlayArrow,
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .pointerInput(Unit) {
                                detectTapGestures(onLongPress = { onModuleAddShortcut(ShortcutType.Action) })
                            },
                    )
                }
                if (module.hasWebUi) {
                    LifeButton(
                        text = stringResource(R.string.open),
                        onClick = { actions.onOpenWebUi(module) },
                        style = LifeButtonStyle.Secondary,
                        icon = Icons.Outlined.Code,
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .pointerInput(Unit) {
                                detectTapGestures(onLongPress = { onModuleAddShortcut(ShortcutType.WebUI) })
                            },
                    )
                }
            }
        }
        Spacer(Modifier.weight(1f))
        if (hasUpdate) {
            LifeButton(
                text = stringResource(R.string.module_update),
                onClick = {
                    scope.launch { actions.onRequestUpdateConfirmation(module, updateInfo) }
                },
                style = LifeButtonStyle.Primary,
                icon = Icons.Outlined.Download,
                modifier = Modifier.heightIn(min = 32.dp),
            )
        }
        LifeButton(
            text = stringResource(if (module.remove) R.string.undo else R.string.uninstall),
            onClick = {
                if (module.remove) actions.onUndoUninstallModule(module)
                else actions.onRequestUninstallConfirmation(module)
            },
            style = LifeButtonStyle.Destructive,
            icon = if (module.remove) Icons.Outlined.Refresh else Icons.Outlined.Delete,
            modifier = Modifier.heightIn(min = 32.dp),
        )
    }
}

@Composable
fun LifeRebootSnackbar(data: LifeRebootSnack, modifier: Modifier = Modifier) {
    val palette = LocalLifePalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.lg)
            .background(palette.surface, RoundedCornerShape(LifeRadius.r12))
            .border(LifeSpace.hairline, palette.outline, RoundedCornerShape(LifeRadius.r12))
            .padding(LifeSpace.cardPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LifeText(data.message, palette.text, LifeType.caption, modifier = Modifier.weight(1f), maxLines = 3)
        Spacer(Modifier.width(LifeSpace.sm))
        LifeButton(data.actionLabel, data.onAction, style = LifeButtonStyle.Ghost)
    }
}
