package org.musu.next.ui.component.profile

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.Natives
import org.musu.next.R
import org.musu.next.profile.Capabilities
import org.musu.next.ui.component.life.LifeDialogActions
import org.musu.next.ui.component.life.LifeDialogFrame
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeMultiSelectDialog
import org.musu.next.ui.component.life.LifeTextField
import org.musu.next.ui.util.isSepolicyValid

@Composable
internal fun FlagsPanelLife(
    enabled: Boolean,
    selected: List<Natives.Profile.RootProfileFlag>,
    onSelectionChange: (flags: List<Natives.Profile.RootProfileFlag>) -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    val selectedFlags = remember(selected) {
        selected.mapNotNull { flag ->
            Natives.Profile.RootProfileFlag.entries.find { it.ordinal == flag.ordinal }
        }
    }

    val flags = remember {
        Natives.Profile.RootProfileFlag.entries.sortedBy { it.display }
    }

    if (showDialog.value) {
        LifeMultiSelectDialog(
            visible = true,
            title = stringResource(R.string.profile_flags),
            subtitle = "${selectedFlags.size} / ${Natives.Profile.RootProfileFlag.entries.size}",
            items = flags,
            selectedItems = selectedFlags.toSet(),
            itemTitle = { it.display },
            maxSelection = Int.MAX_VALUE,
            onSelectionChange = {
                onSelectionChange(it.toList())
            },
            onDismiss = { showDialog.value = false },
        )
    }

    val tag = if (selectedFlags.isEmpty()) {
        "None"
    } else {
        selectedFlags.joinToString(", ") { it.display }
    }

    LifeChoiceCard {
        LifeListItem(
            title = stringResource(R.string.profile_flags),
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
internal fun CapsPanelLife(
    enabled: Boolean,
    selected: List<Int>,
    onSelectionChange: (Set<Capabilities>) -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    val selectedCaps = remember(selected) {
        selected.mapNotNull { cap ->
            Capabilities.entries.find { it.cap == cap }
        }
    }

    val capabilities = remember {
        Capabilities.entries.sortedBy { it.display }
    }

    if (showDialog.value) {
        LifeMultiSelectDialog(
            visible = true,
            title = "Capabilities",
            subtitle = "${selectedCaps.size} / ${Capabilities.entries.size}",
            items = capabilities,
            selectedItems = selectedCaps.toSet(),
            itemTitle = { it.display },
            maxSelection = Int.MAX_VALUE,
            onSelectionChange = onSelectionChange,
            onDismiss = { showDialog.value = false },
        )
    }

    val tag = if (selectedCaps.isEmpty()) {
        "None"
    } else {
        selectedCaps.joinToString(", ") { it.display }
    }

    LifeChoiceCard {
        LifeListItem(
            title = stringResource(R.string.profile_capabilities),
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
internal fun SELinuxPanelLife(
    enabled: Boolean,
    context: String,
    rules: String,
    onContextChange: (String) -> Unit,
    onRulesChange: (String) -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }

    if (showDialog.value) {
        SELinuxDialogLife(
            domain = context,
            rules = rules,
            onConfirm = { domain, r ->
                onContextChange(domain)
                onRulesChange(r)
                showDialog.value = false
            },
            onDismiss = { showDialog.value = false }
        )
    }

    LifeChoiceCard {
        LifeListItem(
            title = stringResource(R.string.profile_selinux_context),
            subtitle = context.ifEmpty { "—" },
            enabled = enabled,
            showChevron = enabled,
            showDivider = false,
            onClick = if (enabled) {
                { showDialog.value = true }
            } else null,
        )
    }
}

/**
 * Life 版 SELinux 编辑框：域正则与 sepolicy 校验规则与 Material 版逐字一致，
 * 两个输入框换 [LifeTextField]（第二个多行 3–10 行），确认键受同一组校验约束。
 */
@Composable
private fun SELinuxDialogLife(
    domain: String,
    rules: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var currentDomain by remember { mutableStateOf(domain) }
    var currentRules by remember { mutableStateOf(rules) }

    val isDomainValid = remember(currentDomain) {
        val regex = Regex("^[a-z_]+:[a-z0-9_]+:[a-z0-9_]+(:[a-z0-9_]+)?$")
        currentDomain.matches(regex)
    }
    val isRulesValid = remember(currentRules) { isSepolicyValid(currentRules) }

    LifeDialogFrame(
        visible = true,
        onDismissRequest = onDismiss,
        title = stringResource(R.string.profile_selinux_context),
    ) {
        LifeTextField(
            value = currentDomain,
            onValueChange = { currentDomain = it },
            label = stringResource(R.string.profile_selinux_domain),
            singleLine = true,
        )
        Spacer(Modifier.height(8.dp))
        LifeTextField(
            value = currentRules,
            onValueChange = { currentRules = it },
            label = stringResource(R.string.profile_selinux_rules),
            singleLine = false,
            minLines = 3,
            maxLines = 10,
        )
        LifeDialogActions(
            confirmText = stringResource(R.string.confirm),
            onConfirm = { onConfirm(currentDomain, currentRules) },
            confirmEnabled = isDomainValid && isRulesValid,
            dismissText = stringResource(android.R.string.cancel),
            onDismiss = onDismiss,
        )
    }
}
