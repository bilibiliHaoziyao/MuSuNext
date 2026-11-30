package org.musu.next.ui.screen.colorpalette

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.roundToInt
import org.musu.next.ui.component.life.LifeCard
import org.musu.next.ui.component.life.LifeIcon
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeRadius
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/** Foundation-only slider: value is committed on tap/drag end, matching Material's onValueChangeFinished. */
@Composable
internal fun LifeSliderCard(
    icon: ImageVector,
    title: String,
    summary: String?,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    onValueChangeFinished: (Float) -> Unit,
) {
    val palette = LocalLifePalette.current
    var current by remember { mutableFloatStateOf(value) }
    LaunchedEffect(value) { current = value }
    val fraction = ((current - range.start) / (range.endInclusive - range.start)).coerceIn(0f, 1f)
    val commit = { x: Float, width: Int ->
        if (width > 0) {
            val raw = range.start + (x / width) * (range.endInclusive - range.start)
            val next = if (steps > 0) {
                val step = (range.endInclusive - range.start) / steps
                (range.start + ((raw - range.start) / step).roundToInt() * step).coerceIn(range)
            } else {
                raw.coerceIn(range)
            }
            current = next
            onValueChangeFinished(next)
        }
    }
    LifeCard(modifier = Modifier.padding(horizontal = LifeSpace.gutter)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LifeIcon(icon, null, palette.textMuted, Modifier.size(LifeSpace.xl))
            Spacer(Modifier.width(LifeSpace.md))
            Column(modifier = Modifier.weight(1f)) {
                LifeText(
                    text = title,
                    color = palette.text,
                    fontSize = LifeType.body,
                    lineHeight = LifeType.bodyLineHeight,
                )
                if (summary != null) {
                    LifeText(
                        text = summary,
                        color = palette.textMuted,
                        fontSize = LifeType.caption,
                        lineHeight = LifeType.captionLineHeight,
                        maxLines = 2,
                    )
                }
            }
            LifeText(
                text = valueText,
                color = palette.textMuted,
                fontSize = LifeType.caption,
                fontFamily = LifeType.mono,
                maxLines = 1,
            )
        }
        Spacer(Modifier.height(LifeSpace.md))
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(LifeSpace.touchTarget)
                .pointerInput(Unit) {
                    detectTapGestures { offset -> commit(offset.x, size.width) }
                }
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onHorizontalDrag = { change, _ -> commit(change.position.x, size.width) },
                        onDragEnd = { onValueChangeFinished(current) },
                    )
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(LifeSpace.xs)
                    .background(palette.outline, RoundedCornerShape(LifeRadius.r4)),
            )
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(LifeSpace.xs)
                    .background(palette.primary, RoundedCornerShape(LifeRadius.r4)),
            )
            Box(
                Modifier
                    .offset(x = (maxWidth - LifeSpace.lg) * fraction)
                    .size(LifeSpace.lg)
                    .background(palette.primary, RoundedCornerShape(LifeRadius.r4)),
            )
        }
    }
}
