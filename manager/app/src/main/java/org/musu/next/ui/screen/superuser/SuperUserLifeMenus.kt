package org.musu.next.ui.screen.superuser

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import org.musu.next.R
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.viewmodel.AppSortType

@Composable
internal fun SortMenuLife(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    onDismiss: () -> Unit,
) {
    val sortConfig = uiState.sortConfig
    val entries = listOf(
        AppSortType.NAME to R.string.sort_by_name,
        AppSortType.PACKAGE_NAME to R.string.sort_by_package_name,
        AppSortType.INSTALL_TIME to R.string.sort_by_install_time,
        AppSortType.UPDATE_TIME to R.string.sort_by_update_time,
    )
    LifeMenuPanel(
        rows = buildList {
            entries.forEach { (type, label) ->
                add(LifeMenuRow(stringResource(label), sortConfig.sortType == type) {
                    actions.onUpdateSortConfig(sortConfig.withType(type))
                    onDismiss()
                })
            }
            add(LifeMenuRow(stringResource(R.string.sort_reverse), sortConfig.reversed) {
                actions.onUpdateSortConfig(sortConfig.toggleReversed())
                onDismiss()
            })
        },
    )
}

@Composable
internal fun MoreMenuLife(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    onDismiss: () -> Unit,
) {
    LifeMenuPanel(
        rows = buildList {
            add(LifeMenuRow(stringResource(R.string.show_system_apps), uiState.showSystemApps) {
                actions.onToggleShowSystemApps()
                onDismiss()
            })
            if (uiState.userIds.size > 1) {
                add(LifeMenuRow(stringResource(R.string.show_only_primary_user_apps), uiState.showOnlyPrimaryUserApps) {
                    actions.onToggleShowOnlyPrimaryUserApps()
                    onDismiss()
                })
            }
        },
    )
}

@Composable
internal fun LifeMenuPanel(rows: List<LifeMenuRow>) {
    val palette = LocalLifePalette.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = LifeSpace.gutter, vertical = LifeSpace.xs)
            .background(palette.surfaceAlt, RoundedCornerShape(LifeRadius.r12))
            .padding(LifeSpace.xs),
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = LifeSpace.touchTarget)
                    .clickable(onClick = row.onClick)
                    .padding(horizontal = LifeSpace.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                LifeText(
                    text = row.label,
                    color = palette.text,
                    fontSize = LifeType.caption,
                    modifier = Modifier.weight(1f),
                )
                if (row.selected) {
                    LifeIcon(Icons.Rounded.Check, null, palette.primary, Modifier.size(LifeSpace.xl))
                }
            }
        }
    }
}

internal data class LifeMenuRow(
    val label: String,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@Composable
internal fun LifeIconAction(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    val palette = LocalLifePalette.current
    Box(
        modifier = Modifier
            .size(LifeSpace.touchTarget)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        LifeIcon(icon, description, palette.text, Modifier.size(LifeSpace.xl))
    }
}
