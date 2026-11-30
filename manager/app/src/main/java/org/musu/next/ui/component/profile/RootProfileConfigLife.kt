package org.musu.next.ui.component.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.musu.next.Natives
import org.musu.next.R
import org.musu.next.profile.Groups
import org.musu.next.toRawFlags
import org.musu.next.toRootProfileFlags
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeMultiSelectDialog
import org.musu.next.ui.component.life.LifeSingleSelectDialog
import org.musu.next.ui.component.life.LifeTextField
import org.musu.next.ui.theme.LifeSpace

/**
 * Life 版 root 配置文件区（对应 [RootProfileConfigMaterial] / [RootProfileConfigMiuix]）。
 *
 * 六个面板（UID/GID、Groups、Capabilities、Mount namespace、Root flags、SELinux）的字段、
 * 排序规则、`rootUseDefault = false` 复位与回调语义与 Material 分支逐字一致，
 * 只把分段卡片换成 [LifeChoiceCard] + [LifeListItem]，对话框换 Life 泛型单选/多选。
 */
@Composable
fun RootProfileConfigLife(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(LifeSpace.md)
    ) {
        LifeChoiceCard {
            Column(modifier = Modifier.padding(LifeSpace.cardPadding)) {
                LifeTextField(
                    value = profile.uid.toString(),
                    onValueChange = { onProfileChange(profile.copy(uid = it.toIntOrNull() ?: 0, rootUseDefault = false)) },
                    label = "UID",
                    enabled = enabled,
                    singleLine = true,
                )
                Spacer(Modifier.height(LifeSpace.md))
                LifeTextField(
                    value = profile.gid.toString(),
                    onValueChange = { onProfileChange(profile.copy(gid = it.toIntOrNull() ?: 0, rootUseDefault = false)) },
                    label = "GID",
                    enabled = enabled,
                    singleLine = true,
                )
            }
        }

        GroupsPanelLife(
            enabled = enabled,
            selected = profile.groups.mapNotNull { gid ->
                Groups.entries.find { it.gid == gid }
            },
            onSelectionChange = { selection ->
                onProfileChange(
                    profile.copy(
                        groups = selection.map { it.gid },
                        rootUseDefault = false
                    )
                )
            }
        )

        CapsPanelLife(
            enabled = enabled,
            selected = profile.capabilities,
            onSelectionChange = { selection ->
                onProfileChange(
                    profile.copy(
                        capabilities = selection.map { it.cap },
                        rootUseDefault = false
                    )
                )
            }
        )

        NamespacePanelLife(
            enabled = enabled,
            namespace = profile.namespace,
            onNamespaceChange = { onProfileChange(profile.copy(namespace = it, rootUseDefault = false)) }
        )

        FlagsPanelLife(
            enabled = enabled,
            selected = profile.flags.toRootProfileFlags(),
            onSelectionChange = {
                onProfileChange(
                    profile.copy(
                        flags = it.toRawFlags(),
                    )
                )
            }
        )

        SELinuxPanelLife(
            enabled = enabled,
            context = profile.context,
            rules = profile.rules,
            onContextChange = { domain ->
                onProfileChange(profile.copy(context = domain, rootUseDefault = false))
            },
            onRulesChange = { rules ->
                onProfileChange(profile.copy(rules = rules, rootUseDefault = false))
            }
        )
    }
}

@Composable
private fun GroupsPanelLife(
    enabled: Boolean,
    selected: List<Groups>,
    onSelectionChange: (Set<Groups>) -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    val groups = remember {
        Groups.entries.sortedWith(
            compareBy<Groups> {
                when (it) {
                    Groups.ROOT -> 0
                    Groups.SYSTEM -> 1
                    Groups.SHELL -> 2
                    else -> Int.MAX_VALUE
                }
            }
                .then(compareBy { it.name })
        )
    }

    if (showDialog.value) {
        LifeMultiSelectDialog(
            visible = true,
            title = "Groups",
            subtitle = "${selected.size} / 32",
            items = groups,
            selectedItems = selected.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { it.desc },
            maxSelection = 32,
            onSelectionChange = onSelectionChange,
            onDismiss = { showDialog.value = false },
        )
    }

    val tag = if (selected.isEmpty()) {
        "None"
    } else {
        selected.joinToString(", ") { it.display }
    }

    LifeChoiceCard {
        LifeListItem(
            title = stringResource(R.string.profile_groups),
            subtitle = tag,
            enabled = enabled,
            showChevron = enabled,
            showDivider = false,
            onClick = if (enabled) {
                { showDialog.value = true }
            } else null,
        )
    }
}

@Composable
private fun NamespacePanelLife(
    enabled: Boolean,
    namespace: Int,
    onNamespaceChange: (Int) -> Unit
) {
    data class NamespaceOption(
        val value: Int,
        val label: String
    )

    val showDialog = remember { mutableStateOf(false) }

    val inheritedLabel = stringResource(R.string.profile_namespace_inherited)
    val globalLabel = stringResource(R.string.profile_namespace_global)
    val individualLabel = stringResource(R.string.profile_namespace_individual)

    val options = remember(inheritedLabel, globalLabel, individualLabel) {
        listOf(
            NamespaceOption(0, inheritedLabel),
            NamespaceOption(1, globalLabel),
            NamespaceOption(2, individualLabel)
        )
    }

    val selectedOption = options.find { it.value == namespace } ?: options[0]

    if (showDialog.value) {
        LifeSingleSelectDialog(
            visible = true,
            title = stringResource(R.string.profile_namespace),
            items = options,
            selectedItem = selectedOption,
            itemTitle = { it.label },
            onConfirm = {
                onNamespaceChange(it.value)
                showDialog.value = false
            },
            onDismiss = { showDialog.value = false },
        )
    }

    LifeChoiceCard {
        LifeListItem(
            title = stringResource(R.string.profile_namespace),
            subtitle = selectedOption.label,
            enabled = enabled,
            showChevron = enabled,
            showDivider = false,
            onClick = if (enabled) {
                { showDialog.value = true }
            } else null,
        )
    }
}
