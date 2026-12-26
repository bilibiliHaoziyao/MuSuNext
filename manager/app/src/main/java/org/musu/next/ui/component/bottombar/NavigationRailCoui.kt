package org.musu.next.ui.component.bottombar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.data.repository.SettingsRepositoryImpl
import org.musu.next.ui.LocalMainPagerState
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.NavigationRail
import io.github.suqi8.coui.kmp.basic.NavigationRailDefaults
import io.github.suqi8.coui.kmp.basic.NavigationRailDisplayMode
import io.github.suqi8.coui.kmp.basic.NavigationRailItem
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun NavigationRailCoui(
    navigationBadge: NavigationBadgeState,
    modifier: Modifier = Modifier,
) {
    val mainState = LocalMainPagerState.current
    val settingsRepo = remember { SettingsRepositoryImpl() }
    var expanded by remember { mutableStateOf(settingsRepo.navigationRailExpanded) }

    NavigationRail(
        modifier = modifier,
        mode = if (expanded) NavigationRailDisplayMode.IconAndText else NavigationRailDisplayMode.IconOnly,
        minWidth = if (expanded) 96.dp else NavigationRailDefaults.MinWidth,
        color = COUITheme.colorScheme.backgroundWithCard,
        header = {
            IconButton(
                onClick = {
                    expanded = !expanded
                    settingsRepo.navigationRailExpanded = expanded
                },
            ) {
                Icon(
                    imageVector = if (expanded) Icons.AutoMirrored.Rounded.KeyboardArrowLeft else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(if (expanded) R.string.nav_rail_collapse else R.string.nav_rail_expand),
                    tint = COUITheme.colorScheme.labelPrimary,
                )
            }
        },
    ) {
        BottomBarDestination.entries.forEachIndexed { index, destination ->
            NavigationRailItem(
                selected = mainState.selectedPage == index,
                onClick = { mainState.animateToPage(index) },
                icon = destination.icon,
                label = stringResource(destination.label),
                badge = badgeFor(index, navigationBadge)?.count,
            )
        }
    }
}
