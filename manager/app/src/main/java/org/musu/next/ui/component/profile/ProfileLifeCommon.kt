package org.musu.next.ui.component.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Profile 配置区共用的「选项卡」容器：surface 底 + R12 + 1dp outline，**不加内距**
 * （内距由内部 [org.musu.next.ui.component.life.LifeListItem] 的 16dp 承担，避免双重留白）。
 */
@Composable
internal fun LifeChoiceCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val palette = LocalLifePalette.current
    val shape = RoundedCornerShape(LifeRadius.r12)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surface, shape)
            .border(LifeSpace.hairline, palette.outline, shape),
    ) {
        Column { content() }
    }
}
