package org.musu.next.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performTextInput
import io.github.suqi8.coui.kmp.basic.Scaffold
import androidx.compose.ui.unit.dp
import androidx.activity.ComponentActivity
import com.materialkolor.dynamiccolor.ColorSpec
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.DropdownImpl
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.preference.InputPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.Colors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.musu.next.R
import org.musu.next.data.model.Module
import org.musu.next.ui.component.SearchStatus
import org.musu.next.ui.component.coui.ScaleDialog
import org.musu.next.ui.component.coui.SuperEditArrow
import org.musu.next.ui.screen.module.ModuleActions
import org.musu.next.ui.screen.module.ModuleItem
import org.musu.next.ui.screen.module.ModulePagerCoui
import org.musu.next.ui.screen.module.ModuleUiState
import org.musu.next.ui.theme.AppSettings
import org.musu.next.ui.theme.ColorMode
import org.musu.next.ui.theme.CouiMuSuNextTheme
import org.musu.next.ui.theme.PaletteStyle
import kotlin.math.pow

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class CouiV013RegressionTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun settings(dark: Boolean = false) = AppSettings(
        colorMode = if (dark) ColorMode.DARK else ColorMode.LIGHT,
        keyColor = 0,
        paletteStyle = PaletteStyle.TonalSpot,
        colorSpec = ColorSpec.SpecVersion.SPEC_2021,
    )

    private fun sampleModule(
        id: String = "demo",
        hasAction: Boolean = true,
        hasWebUi: Boolean = false,
        metamodule: Boolean = false,
    ) = Module(
        id = id,
        name = "Hybrid Mount",
        author = "MuSu",
        version = "6.2.5",
        versionCode = 1,
        description = "A demo module description",
        enabled = true,
        update = false,
        remove = false,
        updateJson = "",
        hasWebUi = hasWebUi,
        hasActionScript = hasAction,
        metamodule = metamodule,
        actionIconPath = null,
        webUiIconPath = null,
    )

    private fun composite(fg: Color, bg: Color): Color {
        val a = fg.alpha
        return Color(
            red = fg.red * a + bg.red * (1f - a),
            green = fg.green * a + bg.green * (1f - a),
            blue = fg.blue * a + bg.blue * (1f - a),
            alpha = 1f,
        )
    }

    private fun relLum(c: Color): Double {
        fun lin(v: Float): Double {
            val d = v.toDouble()
            return if (d <= 0.03928) d / 12.92 else ((d + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * lin(c.red) + 0.7152 * lin(c.green) + 0.0722 * lin(c.blue)
    }

    private fun contrast(a: Color, b: Color): Double {
        val l1 = relLum(a)
        val l2 = relLum(b)
        return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
    }

    @Test
    fun moduleItemSolidSecondaryButtonsAndCallbacksLightAndDark() {
        val darkState = mutableStateOf(false)
        var captured: Colors? = null
        var executed = 0
        var uninstalled = 0
        var updated = 0

        rule.setContent {
            val dark = darkState.value
            CouiMuSuNextTheme(appSettings = settings(dark = dark)) {
                val cs = COUITheme.colorScheme
                androidx.compose.runtime.SideEffect { captured = cs }
                Column(modifier = Modifier) {
                    ModuleItem(
                        module = sampleModule(hasAction = true, hasWebUi = false, metamodule = true),
                        updateUrl = "",
                        onUndoUninstall = {},
                        onUninstall = { uninstalled++ },
                        onCheckChanged = {},
                        onUpdate = { updated++ },
                        onExecuteAction = { executed++ },
                        onAddActionShortcut = {},
                        onOpenWebUi = {},
                    )
                    ModuleItem(
                        module = sampleModule(id = "upd", hasAction = false, hasWebUi = true),
                        updateUrl = "https://example.com/update.zip",
                        onUndoUninstall = {},
                        onUninstall = {},
                        onCheckChanged = {},
                        onUpdate = { updated++ },
                        onExecuteAction = {},
                        onAddActionShortcut = {},
                        onOpenWebUi = {},
                    )
                }
            }
        }

        val uninstallLabel = rule.activity.getString(R.string.uninstall)
        val actionLabel = rule.activity.getString(R.string.action)
        val updateLabel = rule.activity.getString(R.string.module_update)

        for (dark in listOf(false, true)) {
            rule.runOnUiThread { darkState.value = dark }
            rule.waitForIdle()

            val cs = captured ?: error("colors not captured")
            assertEquals(1f, cs.secondaryButton.alpha, 0.001f)
            val buttonContrast = contrast(cs.labelPrimary, cs.secondaryButton)
            val primaryContrast = contrast(cs.onPrimary, cs.primary)
            println("theme dark=$dark: buttonContrast=$buttonContrast primaryContrast=$primaryContrast")
            assertTrue("secondary button text contrast too low: $buttonContrast", buttonContrast >= 7.0)

            rule.onAllNodesWithText(actionLabel)[0].assertIsDisplayed().performClick()
            rule.waitForIdle()
            rule.onAllNodesWithText(uninstallLabel)[0].assertIsDisplayed().performClick()
            rule.waitForIdle()
            rule.onAllNodesWithText(updateLabel)[0].assertIsDisplayed().performClick()
            rule.waitForIdle()
        }

        assertEquals(2, executed)
        assertEquals(2, uninstalled)
        assertEquals(2, updated)
    }

    @Test
    fun modulePagerOfficialSearchExpandInputCancelWorks() {
        val ss = mutableStateOf(SearchStatus(""))
        val callbacks = mutableListOf<SearchStatus>()

        val actions = ModuleActions(
            onRefresh = {},
            onSearchStatusChange = { s -> callbacks.add(s); ss.value = s },
            onSearchTextChange = {},
            onClearSearch = {},
            onRequestUpdateConfirmation = { _, _ -> },
            onRequestUninstallConfirmation = {},
            onDismissConfirmRequest = {},
            onConfirmUpdate = {},
            onOpenRepo = {},
            onToggleSortActionFirst = {},
            onToggleSortEnabledFirst = {},
            onOpenWebUi = {},
            onToggleModule = {},
            onUninstallModule = {},
            onUndoUninstallModule = {},
            onOpenFlash = {},
            onExecuteModuleAction = {},
        )

        rule.setContent {
            CouiMuSuNextTheme(appSettings = settings()) {
                ModulePagerCoui(
                    uiState = ModuleUiState(
                        hasLoaded = true,
                        moduleList = listOf(sampleModule()),
                        searchStatus = ss.value,
                    ),
                    confirmDialogState = null,
                    moduleEvent = kotlinx.coroutines.flow.MutableSharedFlow(replay = 1),
                    actions = actions,
                    bottomInnerPadding = 0.dp,
                )
            }
        }

        rule.onAllNodes(hasSetTextAction())[0].assertIsDisplayed().performClick()
        rule.waitForIdle()
        assertTrue("Search should expand on tap; states=$callbacks", ss.value.shouldExpand())

        rule.onAllNodes(hasSetTextAction())[0].performTextInput("Hybrid")
        rule.waitForIdle()
        assertEquals("Hybrid", ss.value.searchText)

        val cancelText = rule.activity.getString(android.R.string.cancel)
        rule.onAllNodesWithText(cancelText)[0].assertIsDisplayed().performClick()
        rule.waitForIdle()
        assertTrue(
            "Search should collapse on cancel, got ${ss.value.current}",
            ss.value.isCollapsed(),
        )
        assertEquals("", ss.value.searchText)

        // Real touch tap on the collapsed capsule must re-expand immediately.
        rule.onAllNodes(hasSetTextAction())[0].assertIsDisplayed().performTouchInput {
            click(center)
        }
        rule.waitForIdle()
        assertTrue("Search should re-expand on user touch", ss.value.shouldExpand())

        // System back must also collapse and stay collapsed.
        rule.runOnUiThread {
            rule.activity.dispatchKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_BACK)
            )
            rule.activity.dispatchKeyEvent(
                android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_BACK)
            )
        }
        rule.waitForIdle()
        assertTrue("Search should collapse on system back", ss.value.isCollapsed())
    }

    @Test
    fun scaleDialogReturnsClampedVolume() {
        var volumeResult: Float? = null
        rule.setContent {
            CouiMuSuNextTheme(appSettings = settings()) {
                Scaffold {
                    ScaleDialog(
                        show = true,
                        onDismissRequest = {},
                        volumeState = { 0.9f },
                        onVolumeChange = { volumeResult = it },
                    )
                }
            }
        }
        rule.waitForIdle()
        val inputNode = rule.onAllNodes(hasSetTextAction())[0].assertIsDisplayed()
        inputNode.performClick()
        inputNode.performTextClearance()
        inputNode.performTextInput("105")
        rule.waitForIdle()
        rule.onNodeWithText(rule.activity.getString(android.R.string.ok)).performClick()
        rule.waitForIdle()
        assertEquals(1.05f, volumeResult ?: 0f, 0.001f)
    }

    @Test
    fun superEditArrowDialogReturnsInt() {
        var intResult: Int? = null
        rule.setContent {
            CouiMuSuNextTheme(appSettings = settings()) {
                Scaffold {
                    SuperEditArrow(title = "Retries", defaultValue = 5, onValueChange = { intResult = it })
                }
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("Retries").performClick()
        rule.waitForIdle()
        rule.onNodeWithText(rule.activity.getString(R.string.confirm)).assertIsDisplayed().performClick()
        rule.waitForIdle()
        assertEquals(5, intResult)
    }

    @Test
    fun officialDropdownImplAndInputPreferenceWork() {
        var selected = -1
        var textValue = "abc"
        rule.setContent {
            CouiMuSuNextTheme(appSettings = settings()) {
                Card {
                    ListPopupColumn {
                        DropdownImpl(
                            text = "OptionA",
                            optionSize = 1,
                            isSelected = false,
                            index = 0,
                            onSelectedIndexChange = { selected = it },
                        )
                    }
                    InputPreference(
                        value = textValue,
                        onValueChange = { textValue = it },
                        title = "Profile name",
                    )
                }
            }
        }
        rule.waitForIdle()
        rule.onNodeWithText("OptionA").assertIsDisplayed().performClick()
        rule.waitForIdle()
        assertEquals(0, selected)

        rule.onAllNodes(hasSetTextAction())[0].performTextInput("z")
        rule.waitForIdle()
        assertEquals("abcz", textValue)
    }
}
