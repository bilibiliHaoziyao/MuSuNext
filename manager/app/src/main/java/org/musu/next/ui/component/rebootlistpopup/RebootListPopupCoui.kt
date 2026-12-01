package org.musu.next.ui.component.rebootlistpopup

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.R
import org.musu.next.ui.component.KsuIsValid
import org.musu.next.ui.component.coui.CouiIcon
import org.musu.next.ui.component.coui.CouiMenuItem
import org.musu.next.ui.component.coui.CouiMenuPopup
import org.musu.next.ui.component.coui.couiPressable
import org.musu.next.ui.component.coui.hoverOverlay
import org.musu.next.ui.theme.CouiRadius
import org.musu.next.ui.theme.LocalCouiPalette

/**
 * COUI 版重启入口（对应 RebootListPopupLife / Material / Miuix）。
 * 顶栏 48dp 触摸盒 + 24dp power 图标；弹出列表为自绘 [CouiMenuPopup]，
 * 选项来源与点击语义（先走 rememberRebootAction 的 jailbreak 确认逻辑）与另三套一致。
 */
@Composable
fun RebootListPopupCoui() {
    var expanded by remember { mutableStateOf(false) }

    KsuIsValid {
        val palette = LocalCouiPalette.current
        val onReboot = rememberRebootAction()

        Box(
            modifier = Modifier
                .size(48.dp)
                .couiPressable(
                    enabled = true,
                    onClick = { expanded = true },
                    pressedColor = palette.cardPressed,
                    focusColor = palette.focus,
                    hoverColor = palette.hoverOverlay(),
                    shapeRadius = CouiRadius.r8,
                    showFocusRing = false,
                ),
            contentAlignment = Alignment.Center,
        ) {
            CouiIcon(
                imageVector = Icons.Filled.PowerSettingsNew,
                contentDescription = stringResource(id = R.string.reboot),
                tint = palette.text,
                modifier = Modifier.size(24.dp),
            )
        }

        CouiMenuPopup(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            getRebootListOption().forEach { option ->
                CouiMenuItem(
                    text = stringResource(option.labelRes),
                    onClick = {
                        expanded = false
                        onReboot(option.reason)
                    },
                )
            }
        }
    }
}
