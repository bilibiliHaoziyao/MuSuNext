package org.musu.next.ui.screen.install

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.life.LifeButton
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace

/**
 * Life Design variant of [InstallScreenMaterial]. State reads, conditions and actions are
 * identical; only the visual tree is rebuilt with Life tokens and components.
 *
 * [snackBarHost] is kept to match the Material branch signature. Under Life the Screen's
 * showMessage routes through the Miuix host / Toast, so no Material3 snackbar surface is drawn.
 */
@Composable
internal fun InstallScreenLife(
    uiState: InstallUiState,
    actions: InstallScreenActions,
    snackBarHost: SnackbarHostState,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = stringResource(R.string.install),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = LifeSpace.gutter)
                .padding(bottom = LifeSpace.xxl),
            verticalArrangement = Arrangement.spacedBy(LifeSpace.md),
        ) {
            SelectInstallMethodLife(uiState = uiState, actions = actions)
            PartitionSectionLife(uiState = uiState, onSelectPartition = actions.onSelectPartition)
            LkmSectionLife(uiState = uiState, actions = actions)
            BackupSectionLife(uiState = uiState, onSelectForceBackup = actions.onSelectForceBackup)
            AdvancedSectionLife(uiState = uiState, actions = actions)
            LifeButton(
                text = stringResource(R.string.install_next),
                onClick = actions.onNext,
                enabled = uiState.installMethod != null,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(LifeSpace.sm))
        }
    }
}
