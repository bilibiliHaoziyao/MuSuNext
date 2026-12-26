package org.musu.next.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text as M3Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.activity.ComponentActivity
import org.musu.next.ui.theme.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.musu.next.ui.screen.about.AboutScreenCoui
import org.musu.next.ui.screen.about.AboutScreenActions
import org.musu.next.ui.screen.about.AboutUiState
import org.musu.next.ui.screen.about.LinkInfo
import org.musu.next.ui.theme.AppSettings
import org.musu.next.ui.theme.ColorMode
import org.musu.next.ui.theme.CouiMuSuNextTheme
import org.musu.next.ui.theme.MaterialMuSuNextTheme
import io.github.suqi8.coui.kmp.basic.Text
import org.musu.next.R
import org.musu.next.ui.component.dialog.ManagerTitleDialog

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class CouiSmokeTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun settings(dark: Boolean = false) = AppSettings(
        colorMode = if (dark) ColorMode.DARK else ColorMode.LIGHT,
        keyColor = 0,
        paletteStyle = PaletteStyle.TonalSpot,
        colorSpec = ColorSpec.SpecVersion.SPEC_2021,
    )

    @Test
    fun aboutCouiRenders() {
        rule.setContent {
            CouiMuSuNextTheme(appSettings = settings()) {
                AboutScreenCoui(
                    state = AboutUiState("关于", "MuSu Next", "0.1.2", listOf(LinkInfo("GitHub", "https://example.com"))),
                    actions = AboutScreenActions({}, {}),
                )
            }
        }
        rule.onRoot().assertExists()
    }

    @Test
    fun overlayDropdownOpensAndSelects() {
        var selected = -1
        rule.setContent {
            CouiMuSuNextTheme(appSettings = settings()) {
                Scaffold { _ ->
                    Card {
                        OverlayDropdownPreference(
                            items = listOf("COUI", "Material"),
                            selectedIndex = 0,
                            title = "界面风格",
                            onSelectedIndexChange = { selected = it },
                        )
                    }
                }
            }
        }
        rule.onNodeWithText("界面风格").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Material").assertIsDisplayed().performClick()
        rule.waitForIdle()
        org.junit.Assert.assertEquals(1, selected)
    }

    @Test
    fun materialThemeSwitchesToCouiAndBack() {
        var mode by mutableStateOf(UiMode.Material)
        rule.setContent {
            when (mode) {
                UiMode.Material -> MaterialMuSuNextTheme(appSettings = settings()) { M3Text("MaterialOK") }
                UiMode.Coui -> CouiMuSuNextTheme(appSettings = settings()) { Text("CouiOK", color = COUITheme.colorScheme.labelPrimary) }
            }
        }
        rule.onNodeWithText("MaterialOK").assertIsDisplayed()
        rule.runOnUiThread { mode = UiMode.Coui }
        rule.waitForIdle()
        rule.onNodeWithText("CouiOK").assertIsDisplayed()
        rule.runOnUiThread { mode = UiMode.Material }
        rule.waitForIdle()
        rule.onNodeWithText("MaterialOK").assertIsDisplayed()
    }

    @Test
    fun managerTitleDialogCouiOpensAndConfirms() {
        var confirmed: String? = null
        var dismissed = false
        rule.setContent {
            CompositionLocalProvider(LocalUiMode provides UiMode.Coui) {
                CouiMuSuNextTheme(appSettings = settings()) {
                    Scaffold {
                        ManagerTitleDialog(
                            initialTitle = "MuSu Next",
                            onDismiss = { dismissed = true },
                            onConfirm = { confirmed = it },
                        )
                    }
                }
            }
        }
        val save = rule.activity.getString(R.string.settings_manager_title_save)
        rule.onNodeWithText(save).assertIsDisplayed().performClick()
        rule.waitForIdle()
        org.junit.Assert.assertEquals("MuSu Next", confirmed)
        org.junit.Assert.assertFalse(dismissed)
    }

    @Test
    fun settingsUiModeDropdownHasNoDuplicateCouiAndSwitches() {
        var chosen = -1
        val actions = org.musu.next.ui.screen.settings.SettingsScreenActions(
            onSetCheckUpdate = {}, onSetCheckModuleUpdate = {}, onOpenTheme = {},
            onSetUiModeIndex = { chosen = it },
            onOpenProfileTemplate = {}, onSetSuCompatMode = {}, onSetKernelUmountEnabled = {},
            onSetSelinuxHideEnabled = {}, onSetSulogEnabled = {}, onSetAdbRootEnabled = {},
            onSetShellSuAdbOnlyEnabled = {}, onSetDefaultUmountModules = {},
            onSetEnableWebDebugging = {}, onSetAutoJailbreak = {}, onSetUseSoftReboot = {},
            onOpenAbout = {}, onOpenSnapshot = {}, onOpenDynamicManagers = {},
            onOpenManagerTitleDialog = {}, onSetCustomManagerTitle = {},
        )
        rule.setContent {
            CompositionLocalProvider(LocalUiMode provides UiMode.Coui) {
                CouiMuSuNextTheme(appSettings = settings()) {
                    org.musu.next.ui.screen.settings.SettingPagerCoui(
                        uiState = org.musu.next.ui.screen.settings.SettingsUiState(),
                        actions = actions,
                        bottomInnerPadding = 0.dp,
                    )
                }
            }
        }
        val title = rule.activity.getString(R.string.settings_ui_mode)
        val couiText = rule.activity.getString(R.string.settings_ui_mode_coui)
        val matText = rule.activity.getString(R.string.settings_ui_mode_material)
        rule.onNodeWithText(title).performClick()
        rule.waitForIdle()
        val couiCount = rule.onAllNodesWithText(couiText).fetchSemanticsNodes().size
        println("COUI text nodes after expand: $couiCount")
        org.junit.Assert.assertTrue("Duplicate COUI items in dropdown: $couiCount", couiCount <= 2)
        rule.onAllNodesWithText(matText)[rule.onAllNodesWithText(matText).fetchSemanticsNodes().size - 1]
            .performClick()
        rule.waitForIdle()
        org.junit.Assert.assertEquals(1, chosen)
    }

    @Test
    fun aboutCouiLinkClickInvokesCallback() {
        var opened: String? = null
        rule.setContent {
            CouiMuSuNextTheme(appSettings = settings()) {
                AboutScreenCoui(
                    state = AboutUiState("关于", "MuSu Next", "0.1.2", listOf(LinkInfo("GitHub", "https://example.com"))),
                    actions = AboutScreenActions(onBack = {}, onOpenLink = { opened = it }),
                )
            }
        }
        rule.onNodeWithText("GitHub").assertIsDisplayed().performClick()
        rule.waitForIdle()
        org.junit.Assert.assertEquals("https://example.com", opened)
    }

    @Test
    fun managerTitleDialogMaterialModeRenders() {
        rule.setContent {
            CompositionLocalProvider(LocalUiMode provides UiMode.Material) {
                MaterialMuSuNextTheme(appSettings = settings()) {
                    ManagerTitleDialog(initialTitle = "Title", onDismiss = {}, onConfirm = {})
                }
            }
        }
        val save = rule.activity.getString(R.string.settings_manager_title_save)
        rule.onNodeWithText(save).assertIsDisplayed()
    }

    @Test
    fun loadingDialogCouiWindowRenders() {
        val show = androidx.compose.runtime.mutableStateOf(true)
        rule.setContent {
            CouiMuSuNextTheme(appSettings = settings()) {
                org.musu.next.ui.component.dialog.LoadingDialogCoui(showDialog = show)
            }
        }
        rule.waitForIdle()
        org.junit.Assert.assertTrue(show.value)
    }

    @Test
    fun colorPaletteCouiRendersWithoutDynamicColorCrash() {
        val actions = org.musu.next.ui.screen.colorpalette.ColorPaletteScreenActions(
            onBack = {}, onSetThemeMode = {}, onSetCouiMonet = {}, onSetKeyColor = {},
            onSetColorMode = {}, onSetColorStyle = {}, onSetColorSpec = {}, onSetEnableBlur = {},
            onSetEnableFloatingBottomBar = {}, onSetEnableFloatingBottomBarBlur = {},
            onSetEnableNavigationBadge = {}, onSetEnablePredictiveBack = {},
            onSetEnableSwipeDismiss = {}, onSetPagerInterceptionMode = {},
            onSetPageScale = {}, onSetModuleDescriptionMaxLines = {},
        )
        rule.setContent {
            CompositionLocalProvider(LocalUiMode provides UiMode.Coui) {
                CouiMuSuNextTheme(appSettings = settings()) {
                    org.musu.next.ui.screen.colorpalette.ColorPaletteScreenCoui(
                        state = org.musu.next.ui.screen.colorpalette.ColorPaletteUiState(
                            uiState = org.musu.next.ui.screen.settings.SettingsUiState(),
                            currentColorMode = ColorMode.LIGHT,
                            currentPaletteStyle = PaletteStyle.TonalSpot,
                            currentColorSpec = ColorSpec.SpecVersion.SPEC_2021,
                        ),
                        actions = actions,
                    )
                }
            }
        }
        rule.onRoot().assertExists()
    }
}
