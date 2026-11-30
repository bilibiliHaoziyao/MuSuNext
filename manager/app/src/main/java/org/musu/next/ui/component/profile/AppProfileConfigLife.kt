package org.musu.next.ui.component.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.musu.next.Natives
import org.musu.next.R
import org.musu.next.ui.component.life.LifeGroupCard
import org.musu.next.ui.component.life.LifeSwitch
import org.musu.next.ui.component.life.LifeText
import org.musu.next.ui.component.life.LifeTextField
import org.musu.next.ui.theme.LifeSpace
import org.musu.next.ui.theme.LifeType
import org.musu.next.ui.theme.LocalLifePalette

/**
 * Life 版应用配置文件区（对应 [AppProfileConfigMaterial] / [AppProfileConfigMiuix]）。
 *
 * 字段与回调、`nonRootUseDefault` 复位等业务语义逐字一致，只把分段卡片换成
 * [LifeGroupCard] + [LifeTextField] + [LifeSwitch]。
 */
@Composable
fun AppProfileConfigLife(
    modifier: Modifier = Modifier,
    fixedName: Boolean,
    enabled: Boolean,
    profile: Natives.Profile,
    onProfileChange: (Natives.Profile) -> Unit,
) {
    val palette = LocalLifePalette.current
    Column(modifier = modifier) {
        if (!fixedName) {
            LifeGroupCard(modifier = Modifier.padding(horizontal = LifeSpace.gutter)) {
                LifeTextField(
                    value = profile.name,
                    onValueChange = { onProfileChange(profile.copy(name = it)) },
                    label = stringResource(R.string.profile_name),
                    enabled = enabled,
                    singleLine = true,
                )
            }
        }

        LifeGroupCard(
            modifier = Modifier.padding(
                horizontal = LifeSpace.gutter,
                vertical = if (fixedName) 0.dp else LifeSpace.sm,
            ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    LifeText(
                        text = stringResource(R.string.profile_umount_modules),
                        color = palette.text,
                        fontSize = LifeType.body,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(LifeSpace.xs))
                    LifeText(
                        text = stringResource(R.string.profile_umount_modules_summary),
                        color = palette.textMuted,
                        fontSize = LifeType.caption,
                        lineHeight = LifeType.captionLineHeight,
                        maxLines = 2,
                    )
                }
                Spacer(Modifier.width(LifeSpace.md))
                LifeSwitch(
                    checked = if (enabled) {
                        profile.umountModules
                    } else {
                        Natives.isDefaultUmountModules()
                    },
                    onCheckedChange = {
                        onProfileChange(
                            profile.copy(
                                umountModules = it,
                                nonRootUseDefault = false,
                            )
                        )
                    },
                    enabled = enabled,
                )
            }
        }
    }
}
