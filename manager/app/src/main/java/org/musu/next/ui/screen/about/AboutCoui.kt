package org.musu.next.ui.screen.about

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiListItem
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI variant of [AboutScreenLife]. 业务状态 / actions 不变，仅换 COUI 视觉。 */
@Composable
fun AboutScreenCoui(
    state: AboutUiState,
    actions: AboutScreenActions,
) {
    val palette = LocalCouiPalette.current
    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
            title = state.title,
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = CouiSpace.lg)
                    .padding(vertical = CouiSpace.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(88.dp)) {
                    Image(painter = painterResource(id = R.drawable.ic_logo_rounded), contentDescription = null)
                }
                CouiText(
                    text = state.appName,
                    color = palette.text,
                    fontSize = CouiType.display,
                    fontWeight = CouiType.medium,
                    lineHeight = CouiType.displayLineHeight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = CouiSpace.md),
                    maxLines = 2,
                )
                CouiText(
                    text = state.versionName,
                    color = palette.textMuted,
                    fontSize = CouiType.caption,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
            CouiCard(modifier = Modifier.padding(horizontal = CouiSpace.pageGutter)) {
                state.links.forEachIndexed { index, linkInfo ->
                    CouiListItem(
                        title = linkInfo.fullText,
                        onClick = { actions.onOpenLink(linkInfo.url) },
                        showChevron = true,
                        showDivider = index != state.links.lastIndex,
                    )
                }
            }
            Spacer(
                Modifier.height(
                    WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                        WindowInsets.captionBar.asPaddingValues().calculateBottomPadding(),
                ),
            )
        }
    }
}
