package org.musu.next.ui.screen.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import org.musu.next.R
import org.musu.next.ui.component.KsuIsValid
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.component.material.SendLogBottomSheet
import org.musu.next.ui.component.uninstalldialog.UninstallDialog
import org.musu.next.ui.theme.LifeSpace

/**
 * Life Design variant of [SettingPagerMaterial]. Every state field, action callback and condition
 * is copied verbatim; only the containers/controls are rebuilt with Life tokens and components.
 */
@Composable
fun SettingPagerLife(
    uiState: SettingsUiState,
    actions: SettingsScreenActions,
    bottomInnerPadding: Dp,
) {
    val snackBarHost = remember { SnackbarHostState() }
    val showUninstallDialog = rememberSaveable { mutableStateOf(false) }
    var showBottomSheet by remember { mutableStateOf(false) }

    UninstallDialog(
        show = showUninstallDialog.value,
        onDismissRequest = { showUninstallDialog.value = false },
    )

    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(title = stringResource(R.string.settings))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LifeSpace.gutter),
        ) {
            UpdateSection(uiState, actions)
            AppearanceSection(uiState, actions)

            KsuIsValid { ProfileTemplateSection(actions) }

            KsuIsValid {
                FeatureSection(uiState, actions)
                BuiltinSection(uiState, actions)
                DynamicManagersSection(actions)
                SnapshotSection(actions)
                AdvancedSection(uiState, actions)
            }

            if (uiState.isLkmMode) {
                UninstallSection(enabled = !uiState.isLateLoadMode) { showUninstallDialog.value = true }
            }

            AboutSection(
                onSendLog = { showBottomSheet = true },
                onOpenAbout = actions.onOpenAbout,
            )

            Spacer(Modifier.height(bottomInnerPadding + LifeSpace.lg))
        }
    }

    if (showBottomSheet) {
        SendLogBottomSheet(
            onDismiss = { showBottomSheet = false },
            snackbarHostState = snackBarHost,
        )
    }
}
