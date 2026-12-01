package org.musu.next.ui.component.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.Natives
import org.musu.next.R
import org.musu.next.profile.Capabilities
import org.musu.next.profile.Groups
import org.musu.next.toRawFlags
import org.musu.next.toRootProfileFlags
import org.musu.next.ui.component.coui.CouiDialogActions
import org.musu.next.ui.component.coui.CouiDialogFrame
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiMultiSelectDialog
import org.musu.next.ui.component.coui.CouiSingleSelectDialog
import org.musu.next.ui.component.coui.CouiSwitch
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTextField
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette
import org.musu.next.ui.util.isSepolicyValid
import org.musu.next.ui.util.listAppProfileTemplates
import org.musu.next.ui.util.setSepolicy
import org.musu.next.ui.viewmodel.getTemplateInfoById

/** COUI profile 选项容器：surface 底 + R24（Card 身份档），内距由 CouiListItem 承担，避免双留白。 */
@Composable
private fun CouiChoiceCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val palette = LocalCouiPalette.current
    val shape = RoundedCornerShape(CouiRadius.r24)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface, shape),
    ) {
        Column { content() }
    }
}

/** COUI 版应用配置文件区。字段与回调语义与另三套逐字一致，只换 COUI 视觉。 */
@Composable
fun AppProfileConfigCoui(
    modifier: Modifier = Modifier,
    fixedName: Boolean,
    enabled: Boolean,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    val palette = LocalCouiPalette.current
    Column(modifier = modifier) {
        if (!fixedName) {
            CouiChoiceCard(modifier = Modifier.padding(horizontal = CouiSpace.pageGutter)) {
                CouiTextField(
                    value = profile.name,
                    onValueChange = { onProfileChange(profile.copy(name = it)) },
                    label = stringResource(R.string.profile_name),
                    enabled = enabled,
                    singleLine = true,
                )
            }
        }
        CouiChoiceCard(
            modifier = Modifier.padding(
                horizontal = CouiSpace.pageGutter,
                vertical = if (fixedName) 0.dp else CouiSpace.sm,
            ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    CouiText(
                        text = stringResource(R.string.profile_umount_modules),
                        color = palette.text,
                        fontSize = CouiType.content,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(CouiSpace.xs))
                    CouiText(
                        text = stringResource(R.string.profile_umount_modules_summary),
                        color = palette.textMuted,
                        fontSize = CouiType.body,
                        lineHeight = CouiType.bodyLineHeight,
                        maxLines = 2,
                    )
                }
                Spacer(Modifier.width(CouiSpace.md))
                CouiSwitch(
                    checked = if (enabled) profile.umountModules else Natives.isDefaultUmountModules(),
                    onCheckedChange = {
                        onProfileChange(profile.copy(umountModules = it, nonRootUseDefault = false))
                    },
                    enabled = enabled,
                )
            }
        }
    }
}

/** COUI 版 root 配置文件区：六个面板字段/排序/复位/回调语义与 Life 分支逐字一致。 */
@Composable
fun RootProfileConfigCoui(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    Column(modifier = modifier, verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(CouiSpace.md)) {
        CouiChoiceCard {
            Column(modifier = Modifier.padding(CouiSpace.cardPadding)) {
                CouiTextField(
                    value = profile.uid.toString(),
                    onValueChange = { onProfileChange(profile.copy(uid = it.toIntOrNull() ?: 0, rootUseDefault = false)) },
                    label = "UID",
                    enabled = enabled,
                    singleLine = true,
                )
                Spacer(Modifier.height(CouiSpace.md))
                CouiTextField(
                    value = profile.gid.toString(),
                    onValueChange = { onProfileChange(profile.copy(gid = it.toIntOrNull() ?: 0, rootUseDefault = false)) },
                    label = "GID",
                    enabled = enabled,
                    singleLine = true,
                )
            }
        }

        CouiGroupsPanel(
            enabled = enabled,
            selected = profile.groups.mapNotNull { gid -> Groups.entries.find { it.gid == gid } },
            onSelectionChange = { selection ->
                onProfileChange(profile.copy(groups = selection.map { it.gid }, rootUseDefault = false))
            },
        )
        CouiCapsPanel(
            enabled = enabled,
            selected = profile.capabilities,
            onSelectionChange = { selection ->
                onProfileChange(profile.copy(capabilities = selection.map { it.cap }, rootUseDefault = false))
            },
        )
        CouiNamespacePanel(
            enabled = enabled,
            namespace = profile.namespace,
            onNamespaceChange = { onProfileChange(profile.copy(namespace = it, rootUseDefault = false)) },
        )
        CouiFlagsPanel(
            enabled = enabled,
            selected = profile.flags.toRootProfileFlags(),
            onSelectionChange = { onProfileChange(profile.copy(flags = it.toRawFlags())) },
        )
        CouiSelinuxPanel(
            enabled = enabled,
            context = profile.context,
            rules = profile.rules,
            onContextChange = { domain -> onProfileChange(profile.copy(context = domain, rootUseDefault = false)) },
            onRulesChange = { rules -> onProfileChange(profile.copy(rules = rules, rootUseDefault = false)) },
        )
    }
}

@Composable
private fun CouiGroupsPanel(
    enabled: Boolean,
    selected: List<Groups>,
    onSelectionChange: (Set<Groups>) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    val groups = remember {
        Groups.entries.sortedWith(
            compareBy<Groups> {
                when (it) {
                    Groups.ROOT -> 0
                    Groups.SYSTEM -> 1
                    Groups.SHELL -> 2
                    else -> Int.MAX_VALUE
                }
            }.then(compareBy { it.name })
        )
    }
    if (showDialog) {
        CouiMultiSelectDialog(
            visible = true,
            title = "Groups",
            subtitle = "${selected.size} / 32",
            items = groups,
            selectedItems = selected.toSet(),
            itemTitle = { it.display },
            itemSubtitle = { it.desc },
            maxSelection = 32,
            onSelectionChange = onSelectionChange,
            onDismiss = { showDialog = false },
        )
    }
    val tag = if (selected.isEmpty()) "None" else selected.joinToString(", ") { it.display }
    CouiChoiceCard {
        CouiListItem(
            title = stringResource(R.string.profile_groups),
            subtitle = tag,
            enabled = enabled,
            showChevron = enabled,
            showDivider = false,
            onClick = if (enabled) ({ showDialog = true }) else null,
        )
    }
}

@Composable
private fun CouiCapsPanel(
    enabled: Boolean,
    selected: List<Int>,
    onSelectionChange: (Set<Capabilities>) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    val selectedCaps = remember(selected) { selected.mapNotNull { cap -> Capabilities.entries.find { it.cap == cap } } }
    val capabilities = remember { Capabilities.entries.sortedBy { it.display } }
    if (showDialog) {
        CouiMultiSelectDialog(
            visible = true,
            title = "Capabilities",
            subtitle = "${selectedCaps.size} / ${Capabilities.entries.size}",
            items = capabilities,
            selectedItems = selectedCaps.toSet(),
            itemTitle = { it.display },
            maxSelection = Int.MAX_VALUE,
            onSelectionChange = onSelectionChange,
            onDismiss = { showDialog = false },
        )
    }
    val tag = if (selectedCaps.isEmpty()) "None" else selectedCaps.joinToString(", ") { it.display }
    CouiChoiceCard {
        CouiListItem(
            title = stringResource(R.string.profile_capabilities),
            subtitle = tag,
            enabled = enabled,
            showChevron = enabled,
            showDivider = false,
            onClick = if (enabled) ({ showDialog = true }) else null,
        )
    }
}

@Composable
private fun CouiNamespacePanel(
    enabled: Boolean,
    namespace: Int,
    onNamespaceChange: (Int) -> Unit,
) {
    data class NamespaceOption(val value: Int, val label: String)
    var showDialog by remember { mutableStateOf(false) }
    val inheritedLabel = stringResource(R.string.profile_namespace_inherited)
    val globalLabel = stringResource(R.string.profile_namespace_global)
    val individualLabel = stringResource(R.string.profile_namespace_individual)
    val options = remember(inheritedLabel, globalLabel, individualLabel) {
        listOf(NamespaceOption(0, inheritedLabel), NamespaceOption(1, globalLabel), NamespaceOption(2, individualLabel))
    }
    val selectedOption = options.find { it.value == namespace } ?: options[0]
    if (showDialog) {
        CouiSingleSelectDialog(
            visible = true,
            title = stringResource(R.string.profile_namespace),
            items = options,
            selectedItem = selectedOption,
            itemTitle = { it.label },
            onConfirm = { onNamespaceChange(it.value); showDialog = false },
            onDismiss = { showDialog = false },
        )
    }
    CouiChoiceCard {
        CouiListItem(
            title = stringResource(R.string.profile_namespace),
            subtitle = selectedOption.label,
            enabled = enabled,
            showChevron = enabled,
            showDivider = false,
            onClick = if (enabled) ({ showDialog = true }) else null,
        )
    }
}

@Composable
private fun CouiFlagsPanel(
    enabled: Boolean,
    selected: List<Natives.Profile.RootProfileFlag>,
    onSelectionChange: (List<Natives.Profile.RootProfileFlag>) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    val selectedFlags = remember(selected) {
        selected.mapNotNull { flag -> Natives.Profile.RootProfileFlag.entries.find { it.ordinal == flag.ordinal } }
    }
    val flags = remember { Natives.Profile.RootProfileFlag.entries.sortedBy { it.display } }
    if (showDialog) {
        CouiMultiSelectDialog(
            visible = true,
            title = stringResource(R.string.profile_flags),
            subtitle = "${selectedFlags.size} / ${Natives.Profile.RootProfileFlag.entries.size}",
            items = flags,
            selectedItems = selectedFlags.toSet(),
            itemTitle = { it.display },
            maxSelection = Int.MAX_VALUE,
            onSelectionChange = { onSelectionChange(it.toList()) },
            onDismiss = { showDialog = false },
        )
    }
    val tag = if (selectedFlags.isEmpty()) "None" else selectedFlags.joinToString(", ") { it.display }
    CouiChoiceCard {
        CouiListItem(
            title = stringResource(R.string.profile_flags),
            subtitle = tag,
            enabled = enabled,
            showChevron = enabled,
            showDivider = false,
            onClick = if (enabled) ({ showDialog = true }) else null,
        )
    }
}

@Composable
private fun CouiSelinuxPanel(
    enabled: Boolean,
    context: String,
    rules: String,
    onContextChange: (String) -> Unit,
    onRulesChange: (String) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    if (showDialog) {
        CouiSelinuxDialog(
            domain = context,
            rules = rules,
            onConfirm = { domain, r ->
                onContextChange(domain)
                onRulesChange(r)
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }
    CouiChoiceCard {
        CouiListItem(
            title = stringResource(R.string.profile_selinux_context),
            subtitle = context.ifEmpty { "—" },
            enabled = enabled,
            showChevron = enabled,
            showDivider = false,
            onClick = if (enabled) ({ showDialog = true }) else null,
        )
    }
}

@Composable
private fun CouiSelinuxDialog(
    domain: String,
    rules: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var currentDomain by remember { mutableStateOf(domain) }
    var currentRules by remember { mutableStateOf(rules) }
    val isDomainValid = remember(currentDomain) {
        val regex = Regex("^[a-z_]+:[a-z0-9_]+:[a-z0-9_]+(:[a-z0-9_]+)?$")
        currentDomain.matches(regex)
    }
    val isRulesValid = remember(currentRules) { isSepolicyValid(currentRules) }
    CouiDialogFrame(visible = true, onDismissRequest = onDismiss, title = stringResource(R.string.profile_selinux_context)) {
        CouiTextField(
            value = currentDomain,
            onValueChange = { currentDomain = it },
            label = stringResource(R.string.profile_selinux_domain),
            singleLine = true,
        )
        Spacer(Modifier.height(CouiSpace.sm))
        CouiTextField(
            value = currentRules,
            onValueChange = { currentRules = it },
            label = stringResource(R.string.profile_selinux_rules),
            singleLine = false,
            minLines = 3,
            maxLines = 10,
        )
        CouiDialogActions(
            confirmText = stringResource(R.string.confirm),
            onConfirm = { onConfirm(currentDomain, currentRules) },
            confirmEnabled = isDomainValid && isRulesValid,
            dismissText = stringResource(android.R.string.cancel),
            onDismiss = onDismiss,
        )
    }
}

private data class CouiTemplateOption(val id: String, val name: String)

/** COUI 版模板配置区。模板选取、setSepolicy 校验、字段写入等业务语义与 Life 分支逐字一致。 */
@Composable
fun TemplateConfigCoui(
    profile: Natives.Profile,
    onViewTemplate: (id: String) -> Unit = {},
    onManageTemplate: () -> Unit = {},
    onProfileChange: (Natives.Profile) -> Unit,
) {
    var showDialog by remember { mutableStateOf(false) }
    val template = profile.rootTemplate ?: ""
    val profileTemplates = listAppProfileTemplates()
    val noTemplates = profileTemplates.isEmpty()
    val templateOptions = remember(profileTemplates) { profileTemplates.map { CouiTemplateOption(it, it) } }
    val selectedTemplate = remember(template, templateOptions) {
        templateOptions.find { it.id == template } ?: templateOptions.firstOrNull()
    }

    if (showDialog && !noTemplates) {
        CouiSingleSelectDialog(
            visible = true,
            title = stringResource(R.string.profile_template),
            items = templateOptions,
            selectedItem = selectedTemplate ?: templateOptions.first(),
            itemTitle = { it.name },
            onConfirm = { selected ->
                val tid = selected.id
                val templateInfo = getTemplateInfoById(tid)
                if (templateInfo != null && setSepolicy(tid, templateInfo.rules.joinToString("\n"))) {
                    onProfileChange(
                        profile.copy(
                            rootTemplate = tid,
                            rootUseDefault = false,
                            uid = templateInfo.uid,
                            gid = templateInfo.gid,
                            groups = templateInfo.groups,
                            capabilities = templateInfo.capabilities,
                            context = templateInfo.context,
                            namespace = templateInfo.namespace,
                        )
                    )
                }
                showDialog = false
            },
            onDismiss = { showDialog = false },
        )
    }

    val selectedTemplateName = template.ifEmpty { "None" }
    Column(modifier = Modifier.padding(horizontal = CouiSpace.pageGutter)) {
        CouiChoiceCard {
            CouiListItem(
                title = stringResource(R.string.profile_template),
                subtitle = selectedTemplateName,
                showDivider = template.isNotEmpty(),
                onClick = { if (!noTemplates) showDialog = true else onManageTemplate() },
            )
            if (template.isNotEmpty()) {
                CouiListItem(
                    title = stringResource(R.string.app_profile_template_view),
                    showChevron = true,
                    showDivider = false,
                    onClick = { onViewTemplate(template) },
                )
            }
        }
    }
}
