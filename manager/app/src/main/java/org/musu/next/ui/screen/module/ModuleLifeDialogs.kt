package org.musu.next.ui.screen.module

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.musu.next.R
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeButtonStyle
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life-native confirm dialog driven directly by [ModuleConfirmDialogState] (Foundation Dialog). */
@Composable
fun ModuleLifeConfirmDialog(
    state: ModuleConfirmDialogState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalLifePalette.current
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(LifeSpace.xxxl),
            contentAlignment = Alignment.Center,
        ) {
            LifeCard {
                LifeText(
                    text = state.title,
                    color = palette.text,
                    fontSize = LifeType.title,
                    fontWeight = LifeType.semiBold,
                    lineHeight = LifeType.titleLineHeight,
                    maxLines = 3,
                )
                if (state.content != null) {
                    Spacer(Modifier.height(LifeSpace.md))
                    LifeText(
                        text = state.content,
                        color = palette.textMuted,
                        fontSize = LifeType.body,
                        lineHeight = LifeType.bodyLineHeight,
                        maxLines = 12,
                    )
                }
                Spacer(Modifier.height(LifeSpace.lg))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LifeButton(
                        text = state.dismiss ?: stringResource(android.R.string.cancel),
                        onClick = onDismiss,
                        style = LifeButtonStyle.Secondary,
                        modifier = Modifier.weight(1f),
                    )
                    LifeButton(
                        text = state.confirm ?: stringResource(android.R.string.ok),
                        onClick = onConfirm,
                        style = if (state.request is ModuleConfirmRequest.Uninstall) {
                            LifeButtonStyle.Destructive
                        } else {
                            LifeButtonStyle.Primary
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** Life-native shortcut editor (Foundation Dialog replacing Material ModalBottomSheet). */
@Composable
fun ModuleShortcutSheetLife(
    shortcutState: ModuleShortcutState,
    onDismiss: () -> Unit,
    onPickShortcutIcon: () -> Unit,
    onDeleteShortcut: () -> Unit,
    onConfirmShortcut: () -> Unit,
) {
    val palette = LocalLifePalette.current
    val context = LocalContext.current
    val resources = LocalResources.current

    fun copyShortcutUrl() {
        val url = shortcutState.buildShortcutUrl() ?: return
        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("MuSu Next deep link", url))
        Toast.makeText(context, resources.getString(R.string.module_shortcut_scheme_copied), Toast.LENGTH_SHORT).show()
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(LifeSpace.xl),
            contentAlignment = Alignment.Center,
        ) {
            LifeCard {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
                ) {
                    LifeText(
                        text = stringResource(R.string.module_shortcut_title),
                        color = palette.text,
                        fontSize = LifeType.title,
                        fontWeight = LifeType.semiBold,
                        lineHeight = LifeType.titleLineHeight,
                    )

                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .background(palette.surfaceAlt, RoundedCornerShape(LifeRadius.r12))
                            .border(LifeSpace.hairline, palette.outline, RoundedCornerShape(LifeRadius.r12)),
                        contentAlignment = Alignment.Center,
                    ) {
                        val preview = shortcutState.previewIcon
                        if (preview != null) {
                            Image(bitmap = preview, contentDescription = null, modifier = Modifier.size(80.dp))
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.ic_logo_rounded),
                                contentDescription = null,
                                modifier = Modifier.size(80.dp),
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm)) {
                        LifeButton(
                            text = stringResource(R.string.module_shortcut_icon_pick),
                            onClick = onPickShortcutIcon,
                            style = LifeButtonStyle.Secondary,
                            modifier = Modifier.weight(1f),
                        )
                        if (shortcutState.iconUri != shortcutState.defaultShortcutIconUri) {
                            LifeButton(
                                text = stringResource(R.string.module_shortcut_name_label),
                                onClick = shortcutState::resetIconToDefault,
                                style = LifeButtonStyle.Ghost,
                                icon = Icons.Outlined.Refresh,
                            )
                        }
                    }

                    Column {
                        LifeText(
                            text = stringResource(R.string.module_shortcut_name_label),
                            color = palette.textMuted,
                            fontSize = LifeType.caption,
                        )
                        Spacer(Modifier.height(LifeSpace.xs))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(palette.surfaceAlt, RoundedCornerShape(LifeRadius.r8))
                                .border(LifeSpace.hairline, palette.outline, RoundedCornerShape(LifeRadius.r8))
                                .padding(horizontal = LifeSpace.md, vertical = LifeSpace.sm),
                        ) {
                            BasicTextField(
                                value = shortcutState.name,
                                onValueChange = shortcutState::updateName,
                                singleLine = true,
                                textStyle = TextStyle(color = palette.text, fontSize = LifeType.body),
                                cursorBrush = SolidColor(palette.primary),
                                modifier = Modifier.fillMaxWidth().heightIn(min = LifeSpace.lg),
                            )
                        }
                    }

                    LifeButton(
                        text = stringResource(R.string.module_shortcut_copy_scheme),
                        onClick = ::copyShortcutUrl,
                        style = LifeButtonStyle.Secondary,
                        icon = Icons.Outlined.Link,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (shortcutState.hasExistingShortcut) {
                        LifeButton(
                            text = stringResource(R.string.module_shortcut_delete),
                            onClick = onDeleteShortcut,
                            style = LifeButtonStyle.Destructive,
                            icon = Icons.Outlined.Delete,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(LifeSpace.sm)) {
                        LifeButton(
                            text = stringResource(android.R.string.cancel),
                            onClick = onDismiss,
                            style = LifeButtonStyle.Secondary,
                            modifier = Modifier.weight(1f),
                        )
                        LifeButton(
                            text = if (shortcutState.hasExistingShortcut) {
                                stringResource(R.string.module_update)
                            } else {
                                stringResource(android.R.string.ok)
                            },
                            onClick = onConfirmShortcut,
                            style = LifeButtonStyle.Primary,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
