package org.musu.next.ui.screen.templateeditor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Save
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTextField
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.component.profile.AppProfileConfigCoui
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI variant of [TemplateEditorScreenMaterial]. Field and callback contract matches the Life variant. */
@Composable
fun TemplateEditorScreenCoui(
    state: TemplateEditorUiState,
    actions: TemplateEditorActions,
) {
    val palette = LocalCouiPalette.current
    val title = if (state.isCreation) {
        stringResource(R.string.app_profile_template_create)
    } else if (state.readOnly) {
        stringResource(R.string.app_profile_template_view)
    } else {
        stringResource(R.string.app_profile_template_edit)
    }
    Column(modifier = Modifier.fillMaxSize().background(palette.background)) {
        CouiTopBar(
            title = title,
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
            actions = {
                if (!state.readOnly) {
                    CouiTopBarIcon(
                        Icons.Filled.DeleteForever,
                        stringResource(R.string.app_profile_template_delete),
                        actions.onDelete,
                    )
                    CouiTopBarIcon(
                        Icons.Filled.Save,
                        stringResource(R.string.app_profile_template_save),
                        actions.onSave,
                    )
                }
            },
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = CouiSpace.pageGutter)
                .padding(top = CouiSpace.md, bottom = CouiSpace.xl),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.md),
        ) {
            EditorField(
                label = stringResource(R.string.app_profile_template_name),
                value = state.template.name,
                onValueChange = actions.onNameChange,
                enabled = !state.readOnly,
            )
            if (state.isCreation) {
                EditorField(
                    label = stringResource(R.string.app_profile_template_id),
                    value = state.template.id,
                    onValueChange = actions.onIdChange,
                    enabled = !state.readOnly,
                    error = state.idErrorHint,
                )
            }
            EditorField(
                label = stringResource(R.string.module_author),
                value = state.template.author,
                onValueChange = actions.onAuthorChange,
                enabled = !state.readOnly,
            )
            EditorField(
                label = stringResource(R.string.app_profile_template_description),
                value = state.template.description,
                onValueChange = actions.onDescriptionChange,
                enabled = !state.readOnly,
                multiline = true,
            )
            AppProfileConfigCoui(
                fixedName = true,
                enabled = !state.readOnly,
                profile = toNativeProfile(state.template),
                onProfileChange = actions.onProfileChange,
            )
        }
    }
}

@Composable
private fun CouiTopBarIcon(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = LocalCouiPalette.current
    Box(
        modifier = Modifier
            .size(CouiSpace.touchTarget)
            .couiPressable(
                enabled = true,
                onClick = onClick,
                pressedColor = palette.cardPressed,
                focusColor = palette.focus,
                hoverColor = palette.hoverOverlay(),
                shapeRadius = CouiRadius.r8,
            ),
        contentAlignment = Alignment.Center,
    ) {
        CouiIcon(
            imageVector = icon,
            contentDescription = description,
            tint = palette.text,
            modifier = Modifier.size(CouiSpace.xl),
        )
    }
}

@Composable
private fun EditorField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    multiline: Boolean = false,
    error: String = "",
) {
    val palette = LocalCouiPalette.current
    Column(modifier = Modifier.fillMaxSize()) {
        CouiTextField(
            value = value,
            onValueChange = onValueChange,
            label = label,
            enabled = enabled,
            singleLine = !multiline,
            minLines = if (multiline) 3 else 1,
            maxLines = if (multiline) 6 else 1,
        )
        if (error.isNotEmpty()) {
            Spacer(Modifier.height(CouiSpace.xs))
            CouiText(
                text = error,
                color = palette.errorText,
                fontSize = CouiType.body,
                lineHeight = CouiType.bodyLineHeight,
                maxLines = 2,
            )
        }
    }
}
