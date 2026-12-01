package org.musu.next.ui.screen.envcheck

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.coui.CouiButton
import org.musu.next.ui.component.coui.CouiCard
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiStatusTag
import org.musu.next.ui.component.coui.CouiText
import org.musu.next.ui.component.coui.CouiTopBar
import org.musu.next.ui.component.coui.CouiTone
import org.musu.next.ui.theme.CouiSpace
import org.musu.next.ui.theme.CouiType
import org.musu.next.ui.theme.LocalCouiPalette

/** COUI variant of [EnvCheckScreenLife]. state / actions 逐字一致。 */
@Composable
fun EnvCheckScreenCoui(state: EnvCheckUiState, actions: EnvCheckActions) {
    val palette = LocalCouiPalette.current
    val viewLabel = state.result?.takeIf { it.ok }?.let { envCheckViewLabel(it) }
    Column(modifier = Modifier.fillMaxSize()) {
        CouiTopBar(
            title = stringResource(R.string.envcheck_title),
            navigationIcon = Icons.AutoMirrored.Rounded.ArrowBack,
            navigationIconContentDescription = null,
            onNavigationClick = actions.onBack,
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = CouiSpace.pageGutter, end = CouiSpace.pageGutter, top = CouiSpace.md, bottom = CouiSpace.xl),
            verticalArrangement = Arrangement.spacedBy(CouiSpace.itemGap),
        ) {
            item(key = "intro") {
                CouiCard {
                    CouiText(stringResource(R.string.envcheck_intro), palette.textMuted, CouiType.body, lineHeight = CouiType.bodyLineHeight, maxLines = 12)
                    Spacer(Modifier.height(CouiSpace.lg))
                    CouiButton(
                        text = stringResource(if (state.isChecking) R.string.envcheck_checking else R.string.envcheck_start),
                        onClick = actions.onCheck,
                        enabled = !state.isChecking,
                        icon = Icons.Filled.Refresh,
                    )
                }
            }
            state.errorMessage?.let { message ->
                item(key = "shell_error") {
                    CouiCard {
                        CouiText(stringResource(R.string.envcheck_error_detail, message), palette.errorText, CouiType.body, lineHeight = CouiType.bodyLineHeight, maxLines = 12)
                    }
                }
            }
            val result = state.result
            if (result != null && !result.ok) {
                item(key = "backend_error") {
                    CouiCard {
                        CouiText(stringResource(R.string.envcheck_error_title), palette.errorText, CouiType.title, fontWeight = CouiType.medium, lineHeight = CouiType.titleLineHeight, maxLines = 2)
                        Spacer(Modifier.height(CouiSpace.sm))
                        CouiText(
                            stringResource(R.string.envcheck_error_detail, result.error ?: stringResource(R.string.envcheck_error_unknown)),
                            palette.text, CouiType.body, lineHeight = CouiType.bodyLineHeight, maxLines = 12,
                        )
                    }
                }
                if (result.partialItems.isNotEmpty()) {
                    item(key = "partial_title") {
                        CouiText(stringResource(R.string.envcheck_partial_title), palette.accent, CouiType.body, fontWeight = CouiType.medium)
                    }
                    items(result.partialItems, key = { "partial_${it.id}" }) { item -> CouiEnvCheckItemCard(item) }
                }
            } else if (result != null) {
                if (viewLabel != null) {
                    item(key = "view") {
                        CouiText(viewLabel, palette.textMuted, CouiType.caption, maxLines = 2)
                    }
                }
                if (result.items.isEmpty()) {
                    item(key = "empty_items") {
                        CouiCard { CouiText(stringResource(R.string.envcheck_empty), palette.textMuted, CouiType.body) }
                    }
                } else {
                    items(result.items, key = { it.id }) { item -> CouiEnvCheckItemCard(item) }
                }
                item(key = "summary") {
                    CouiCard {
                        CouiText(
                            stringResource(R.string.envcheck_exposed_count, result.effectiveExposedCount),
                            if (result.effectiveExposedCount > 0) palette.errorText else palette.accent,
                            CouiType.title, fontWeight = CouiType.medium, lineHeight = CouiType.titleLineHeight, maxLines = 1,
                        )
                        result.checkedAt?.let { checkedAt ->
                            Spacer(Modifier.height(CouiSpace.sm))
                            CouiText(stringResource(R.string.envcheck_checked_at, checkedAt), palette.textMuted, CouiType.caption, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CouiEnvCheckItemCard(item: EnvCheckItem) {
    val palette = LocalCouiPalette.current
    val color = when (item.exposed) {
        true -> palette.errorText
        false -> palette.successText
        null -> palette.textMuted
    }
    val tone = when (item.exposed) {
        true -> CouiTone.Danger
        false -> CouiTone.Success
        null -> CouiTone.Neutral
    }
    val icon: ImageVector = when (item.exposed) {
        true -> Icons.Filled.Warning
        false -> Icons.Filled.CheckCircle
        null -> Icons.AutoMirrored.Filled.HelpOutline
    }
    CouiCard {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            CouiIcon(icon, null, color, Modifier.size(24.dp))
            Spacer(Modifier.width(CouiSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                CouiText(item.label, palette.text, CouiType.title, fontWeight = CouiType.medium, lineHeight = CouiType.titleLineHeight, maxLines = 2)
                if (item.detail != null) {
                    Spacer(Modifier.height(CouiSpace.xs))
                    CouiText(item.detail, palette.textMuted, CouiType.caption, lineHeight = CouiType.captionLineHeight, maxLines = 6)
                }
            }
            Spacer(Modifier.width(CouiSpace.sm))
            CouiStatusTag(text = envCheckStatusLabel(item.exposed), tone = tone, icon = icon)
        }
    }
}
