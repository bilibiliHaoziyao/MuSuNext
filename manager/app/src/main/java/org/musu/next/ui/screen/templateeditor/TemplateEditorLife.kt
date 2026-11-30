package org.musu.next.ui.screen.templateeditor

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Save
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import org.musu.next.R
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.component.profile.RootProfileConfig
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life Design variant of [TemplateEditorScreenMaterial]. */
@Composable
fun TemplateEditorScreenLife(
    state: TemplateEditorUiState,
    actions: TemplateEditorActions,
) {
    val title = if (state.isCreation) {
        stringResource(R.string.app_profile_template_create)
    } else if (state.readOnly) {
        stringResource(R.string.app_profile_template_view)
    } else {
        stringResource(R.string.app_profile_template_edit)
    }
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = title,
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                if (!state.readOnly) {
                    LifeTopBarIconBtn(Icons.Filled.DeleteForever, stringResource(R.string.app_profile_template_delete), actions.onDelete)
                    LifeTopBarIconBtn(Icons.Filled.Save, stringResource(R.string.app_profile_template_save), actions.onSave)
                }
            },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(LifeSpace.gutter)
                .padding(bottom = LifeSpace.xxl),
        ) {
            EditorField(
                label = stringResource(R.string.app_profile_template_name),
                value = state.template.name,
                onValueChange = actions.onNameChange,
                readOnly = state.readOnly,
            )
            if (state.isCreation) {
                EditorField(
                    label = stringResource(R.string.app_profile_template_id),
                    value = state.template.id,
                    onValueChange = actions.onIdChange,
                    readOnly = state.readOnly,
                    error = state.idErrorHint,
                )
            }
            EditorField(
                label = stringResource(R.string.module_author),
                value = state.template.author,
                onValueChange = actions.onAuthorChange,
                readOnly = state.readOnly,
            )
            EditorField(
                label = stringResource(R.string.app_profile_template_description),
                value = state.template.description,
                onValueChange = actions.onDescriptionChange,
                readOnly = state.readOnly,
                multiline = true,
            )
            Spacer(Modifier.height(LifeSpace.md))
            RootProfileConfig(
                fixedName = true,
                enabled = !state.readOnly,
                profile = toNativeProfile(state.template),
                onProfileChange = actions.onProfileChange,
            )
        }
    }
}

@Composable
private fun LifeTopBarIconBtn(icon: ImageVector, description: String, onClick: () -> Unit) {
    val palette = LocalLifePalette.current
    Box(
        modifier = Modifier
            .size(LifeSpace.touchTarget)
            .clickable(onClick = onClick),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        LifeIcon(icon, description, palette.text, Modifier.size(LifeSpace.xl))
    }
}

@Composable
private fun EditorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    readOnly: Boolean,
    multiline: Boolean = false,
    error: String = "",
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r8)
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = LifeSpace.xs)) {
        LifeText(
            text = label,
            color = palette.text,
            fontSize = LifeType.caption,
            fontWeight = LifeType.semiBold,
            maxLines = 1,
        )
        Spacer(Modifier.height(LifeSpace.xs))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            singleLine = !multiline,
            maxLines = if (multiline) 6 else 1,
            textStyle = TextStyle(color = palette.text, fontSize = LifeType.body),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = LifeSpace.touchTarget)
                .background(palette.surface, shape)
                .border(LifeSpace.hairline, if (error.isNotEmpty()) palette.danger else palette.outline, shape)
                .padding(LifeSpace.md),
        )
        if (error.isNotEmpty()) {
            Spacer(Modifier.height(LifeSpace.xs))
            LifeText(text = error, color = palette.danger, fontSize = LifeType.meta, lineHeight = LifeType.metaLineHeight, maxLines = 2)
        }
    }
}
