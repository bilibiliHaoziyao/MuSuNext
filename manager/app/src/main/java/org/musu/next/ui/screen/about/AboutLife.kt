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
import org.musu.next.ui.component.life.LifeListItem
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTopBar
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Life Design variant of [AboutScreenMaterial]; business state/actions are unchanged. */
@Composable
fun AboutScreenLife(
    state: AboutUiState,
    actions: AboutScreenActions,
) {
    val palette = LocalLifePalette.current
    Column(modifier = Modifier.fillMaxSize()) {
        LifeTopBar(
            title = state.title,
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = LifeSpace.md)
                    .padding(vertical = LifeSpace.xxxl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(88.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_logo_rounded),
                        contentDescription = null,
                    )
                }
                LifeText(
                    text = state.appName,
                    color = palette.text,
                    fontSize = LifeType.display,
                    fontWeight = LifeType.semiBold,
                    lineHeight = LifeType.displayLineHeight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = LifeSpace.md),
                )
                LifeText(
                    text = state.versionName,
                    color = palette.textMuted,
                    fontSize = LifeType.caption,
                    fontFamily = LifeType.mono,
                    textAlign = TextAlign.Center,
                )
            }
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = LifeSpace.gutter)) {
                state.links.forEach { linkInfo ->
                    LifeListItem(
                        title = linkInfo.fullText,
                        onClick = { actions.onOpenLink(linkInfo.url) },
                        showDivider = true,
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
