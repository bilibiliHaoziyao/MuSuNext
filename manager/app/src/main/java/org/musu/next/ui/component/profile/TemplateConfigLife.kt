package org.musu.next.ui.component.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.musu.next.Natives
import org.musu.next.R
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeSingleSelectDialog
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.util.listAppProfileTemplates
import org.musu.next.ui.util.setSepolicy
import org.musu.next.ui.viewmodel.getTemplateInfoById

private data class LifeTemplateOption(
    val id: String,
    val name: String,
)

/**
 * Life 版模板配置区（对应 [TemplateConfigMaterial] / [TemplateConfigMiuix]）。
 *
 * 模板选取、`setSepolicy` 校验、UID/GID/caps/context 写入等业务语义与 Material 分支逐字一致；
 * 视觉换成 [LifeListItem] + [LifeSingleSelectDialog]。
 */
@Composable
fun TemplateConfigLife(
    profile: Natives.Profile,
    onViewTemplate: (id: String) -> Unit = {},
    onManageTemplate: () -> Unit = {},
    onProfileChange: (Natives.Profile) -> Unit
) {
    val showDialog = remember { mutableStateOf(false) }
    val template = profile.rootTemplate ?: ""
    val profileTemplates = listAppProfileTemplates()
    val noTemplates = profileTemplates.isEmpty()

    val templateOptions = remember(profileTemplates) {
        profileTemplates.map { tid ->
            LifeTemplateOption(tid, tid)
        }
    }

    val selectedTemplate = remember(template, templateOptions) {
        templateOptions.find { it.id == template } ?: templateOptions.firstOrNull()
    }

    if (showDialog.value && !noTemplates) {
        LifeSingleSelectDialog(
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
                showDialog.value = false
            },
            onDismiss = { showDialog.value = false },
        )
    }

    val selectedTemplateName = template.ifEmpty { "None" }

    Column(modifier = Modifier.padding(horizontal = LifeSpace.gutter)) {
        LifeChoiceCard {
            LifeListItem(
                title = stringResource(R.string.profile_template),
                subtitle = selectedTemplateName,
                showDivider = template.isNotEmpty(),
                onClick = {
                    if (!noTemplates) {
                        showDialog.value = true
                    } else {
                        onManageTemplate()
                    }
                },
            )
            if (template.isNotEmpty()) {
                LifeListItem(
                    title = stringResource(R.string.app_profile_template_view),
                    showChevron = true,
                    showDivider = false,
                    onClick = { onViewTemplate(template) },
                )
            }
        }
    }
}
