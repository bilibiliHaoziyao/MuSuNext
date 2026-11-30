package org.musu.next.ui.component.choosekmidialog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.life.LifeDialogActions
import org.musu.next.ui.component.life.LifeDialogFrame
import org.musu.next.ui.component.life.LifeRadioRow
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette
import org.musu.next.ui.util.getCurrentKmi
import org.musu.next.ui.util.getSupportedKmis

/**
 * Life 版 KMI 选择框（对应 [ChooseKmiDialogMaterial] / [ChooseKmiDialogMiuix]）。
 *
 * 异步取 KMI 列表、默认值选取策略（设备自身 KMI 优先，否则第一个）与确认可用条件
 * 与 Material 分支逐字一致，只把单选列表换成 [LifeRadioRow] 自绘视觉。
 */
@Composable
fun ChooseKmiDialogLife(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onSelected: (String?) -> Unit
) {
    if (!show) return

    val palette = LocalLifePalette.current

    val supportedKMIs by produceState(initialValue = emptyList<String>()) {
        value = getSupportedKmis()
    }

    val currentKmi by produceState(initialValue = "") {
        value = getCurrentKmi()
    }

    // 清单是异步取回来的，默认值只能等它到了再定：
    // 设备自身的 KMI 优先，否则退回第一个，避免确认键一直灰着。
    var selectedKmi by remember { mutableStateOf("") }
    LaunchedEffect(supportedKMIs, currentKmi) {
        if (selectedKmi.isBlank() || selectedKmi !in supportedKMIs) {
            selectedKmi = if (currentKmi in supportedKMIs) {
                currentKmi
            } else {
                supportedKMIs.firstOrNull().orEmpty()
            }
        }
    }

    LifeDialogFrame(
        visible = show,
        onDismissRequest = onDismissRequest,
        title = stringResource(R.string.select_kmi),
    ) {
        if (supportedKMIs.isEmpty()) {
            LifeText(
                text = stringResource(R.string.lkm_not_bundled),
                color = palette.textMuted,
                fontSize = LifeType.caption,
                lineHeight = LifeType.captionLineHeight,
                maxLines = 3,
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                supportedKMIs.forEach { kmi ->
                    LifeRadioRow(
                        title = kmi,
                        selected = selectedKmi == kmi,
                        summary = if (kmi == currentKmi) {
                            stringResource(R.string.current_device_kmi)
                        } else {
                            null
                        },
                        onClick = { selectedKmi = kmi },
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            LifeText(
                text = stringResource(R.string.bundled_kmi_count, supportedKMIs.size),
                color = palette.textMuted,
                fontSize = LifeType.meta,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
        LifeDialogActions(
            confirmText = stringResource(R.string.confirm),
            onConfirm = {
                onSelected(selectedKmi)
                onDismissRequest()
            },
            confirmEnabled = selectedKmi.isNotBlank() && selectedKmi in supportedKMIs,
            dismissText = stringResource(android.R.string.cancel),
            onDismiss = onDismissRequest,
        )
    }
}
