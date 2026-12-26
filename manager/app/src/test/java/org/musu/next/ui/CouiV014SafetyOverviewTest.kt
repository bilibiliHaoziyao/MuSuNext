package org.musu.next.ui

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performGesture
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import com.materialkolor.dynamiccolor.ColorSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.musu.next.R
import org.musu.next.ui.screen.envcheck.EnvCheckItem
import org.musu.next.ui.screen.envcheck.EnvCheckResult
import org.musu.next.ui.screen.envcheck.EnvCheckUiState
import org.musu.next.ui.screen.safety.SafetyEntryActions
import org.musu.next.ui.screen.safety.SafetyEntryOverviewData
import org.musu.next.ui.screen.safety.SafetyEntryCoui
import org.musu.next.ui.screen.safety.SafetyEntryMaterial
import org.musu.next.ui.screen.safety.computeSulogDroppedCount
import org.musu.next.ui.screen.safety.isSafetyOverviewWarning
import org.musu.next.ui.screen.settings.SettingsUiState
import org.musu.next.ui.theme.AppSettings
import org.musu.next.ui.theme.ColorMode
import org.musu.next.ui.theme.CouiMuSuNextTheme
import org.musu.next.ui.theme.PaletteStyle
import org.musu.next.ui.util.SulogEntry
import org.musu.next.ui.util.SulogEventType
import org.musu.next.ui.viewmodel.SafetyOverviewProvider
import org.musu.next.ui.viewmodel.SafetyOverviewState
import org.musu.next.ui.viewmodel.SafetyOverviewViewModel
import org.musu.next.ui.viewmodel.SelinuxMode
import org.musu.next.ui.viewmodel.parseSelinuxMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
@OptIn(ExperimentalTestApi::class)
class CouiV014SafetyOverviewTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun settings(dark: Boolean = false) = AppSettings(
        colorMode = if (dark) ColorMode.DARK else ColorMode.LIGHT,
        keyColor = 0,
        paletteStyle = PaletteStyle.TonalSpot,
        colorSpec = ColorSpec.SpecVersion.SPEC_2021,
    )

    private fun safeEnvState(exposed: Int = 0) = EnvCheckUiState(
        isChecking = false,
        result = EnvCheckResult(
            ok = true,
            view = null,
            uid = null,
            items = emptyList(),
            partialItems = emptyList(),
            exposedCount = exposed,
            checkedAt = null,
            error = null,
        ),
    )

    private fun baseSettingsState() = SettingsUiState(
        kernelUmountStatus = "supported",
        isKernelUmountEnabled = false,
        selinuxHideStatus = "supported",
        isSelinuxHideEnabled = false,
        isDefaultUmountModules = false,
        adbRootStatus = "supported",
        isAdbRootEnabled = false,
        shellSuAdbOnlyStatus = "supported",
        isShellSuAdbOnlyEnabled = false,
        isLateLoadMode = true,
        autoJailbreak = false,
    )

    private fun isNodeInViewport(bounds: androidx.compose.ui.geometry.Rect): Boolean {
        val root = rule.onRoot().fetchSemanticsNode().boundsInRoot
        return bounds.width > 0f && bounds.height > 0f &&
            bounds.top >= root.top - 1f && bounds.bottom <= root.bottom + 1f &&
            bounds.left >= root.left - 1f && bounds.right <= root.right + 1f
    }

    private fun clickLazyText(text: String) {
        // All switch rows live in Lazy item "quick_switches"; align that item first to avoid matching unplaced prefetched nodes.
        rule.onAllNodes(hasScrollToIndexAction())[0].performScrollToKey("quick_switches")
        rule.waitForIdle()

        val matcher = hasText(text)
        var pickedIndex = -1
        repeat(20) {
            if (pickedIndex < 0) {
                val all = rule.onAllNodes(matcher, useUnmergedTree = false).fetchSemanticsNodes()
                val placedIndices = all.indices.filter { all[it].boundsInRoot.width > 0f && all[it].boundsInRoot.height > 0f }
                val hit = placedIndices.firstOrNull { isNodeInViewport(all[it].boundsInRoot) }
                if (hit != null) {
                    pickedIndex = hit
                } else {
                    val listNode = rule.onAllNodes(hasScrollToIndexAction())[0]
                    val placedTops = placedIndices.map { all[it].boundsInRoot.top }
                    val rootB = rule.onRoot().fetchSemanticsNode().boundsInRoot
                    if (placedTops.isNotEmpty() && placedTops.average() < rootB.top) {
                        listNode.performGesture { swipeDown(startY = 220f, endY = 330f) }
                    } else {
                        listNode.performGesture { swipeUp(startY = 360f, endY = 280f) }
                    }
                    rule.waitForIdle()
                }
            }
        }
        assertTrue("Could not bring '$text' into visible viewport", pickedIndex >= 0)
        rule.onAllNodes(matcher, useUnmergedTree = false)[pickedIndex].assertIsDisplayed().performClick()
        rule.waitForIdle()
    }

    private fun assertLazyTextPresent(text: String) {
        rule.onAllNodes(hasScrollToIndexAction())[0].performScrollToKey("quick_switches")
        rule.waitForIdle()
        val matcher = hasText(text)
        var found = false
        repeat(20) {
            if (!found) {
                val nodes = rule.onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes().filter { it.boundsInRoot.width > 0f }
                if (nodes.isNotEmpty()) {
                    found = true
                } else {
                    rule.onAllNodes(hasScrollToIndexAction())[0].performGesture { swipeUp(startY = 360f, endY = 240f) }
                    rule.waitForIdle()
                }
            }
        }
        assertTrue("Expected text '$text' present in LazyColumn", found)
    }

    @Test
    fun overviewPureHelpersAndViewModelWorkAndSurviveFailures() {
        assertEquals(SelinuxMode.ENFORCING, parseSelinuxMode("Enforcing"))
        assertEquals(SelinuxMode.PERMISSIVE, parseSelinuxMode("0"))
        assertEquals(SelinuxMode.PERMISSIVE, parseSelinuxMode("Permissive"))
        assertEquals(SelinuxMode.DISABLED, parseSelinuxMode("Disabled"))
        assertEquals(SelinuxMode.UNKNOWN, parseSelinuxMode("weird"))
        assertEquals(SelinuxMode.UNKNOWN, parseSelinuxMode(null))

        fun entry(type: SulogEventType, fields: Map<String, String> = emptyMap()) = SulogEntry(
            key = fields.toString(), eventType = type, rawLine = "", timestampText = null, fields = fields,
        )
        val entries = listOf(
            entry(SulogEventType.RootExecve, mapOf("dropped" to "999")),
            entry(SulogEventType.Dropped, mapOf("dropped" to "12")),
            entry(SulogEventType.Dropped, mapOf("dropped" to "3")),
            entry(SulogEventType.Dropped),
        )
        assertEquals(16L, computeSulogDroppedCount(entries))

        val good = SafetyEntryOverviewData(
            settings = baseSettingsState(),
            overview = SafetyOverviewState(selinuxMode = SelinuxMode.ENFORCING, superuserCount = 4),
            isSulogEnabled = true,
            droppedCount = 0L,
            envState = safeEnvState(0),
        )
        assertFalse(isSafetyOverviewWarning(good))
        assertTrue(isSafetyOverviewWarning(good.copy(overview = good.overview.copy(selinuxMode = SelinuxMode.PERMISSIVE))))
        assertTrue(isSafetyOverviewWarning(good.copy(settings = good.settings.copy(autoJailbreak = true))))
        assertTrue(isSafetyOverviewWarning(good.copy(envState = safeEnvState(2))))

        val okVm = SafetyOverviewViewModel(
            provider = object : SafetyOverviewProvider {
                override suspend fun readSelinuxMode(): SelinuxMode = SelinuxMode.PERMISSIVE
                override fun readSuperuserCount(): Int? = 7
            },
        )
        okVm.refresh()
        rule.waitUntil(5000) {
            val s = okVm.uiState.value
            !s.isLoading && s.superuserCount == 7 && s.selinuxMode == SelinuxMode.PERMISSIVE
        }

        val failVm = SafetyOverviewViewModel(
            provider = object : SafetyOverviewProvider {
                override suspend fun readSelinuxMode(): SelinuxMode = throw IllegalStateException("boom")
                override fun readSuperuserCount(): Int? = throw UnsatisfiedLinkError("no native")
            },
        )
        failVm.refresh()
        rule.waitUntil(5000) {
            val s = failVm.uiState.value
            !s.isLoading && s.selinuxMode == SelinuxMode.UNKNOWN && s.superuserCount == null
        }
    }

    @Test
    fun safetyEntryCouiOverviewAndAllSixSwitchesClickWork() {
        val toggles = mutableMapOf<String, Int>()
        fun bump(k: String) { toggles[k] = (toggles[k] ?: 0) + 1 }
        val openedEnv = mutableStateOf(0)
        val refreshed = mutableStateOf(0)

        rule.setContent {
            CouiMuSuNextTheme(appSettings = settings()) {
                SafetyEntryCoui(
                    auditStatus = "audit status",
                    envStatus = "env status",
                    overviewData = SafetyEntryOverviewData(
                        settings = baseSettingsState(),
                        overview = SafetyOverviewState(selinuxMode = SelinuxMode.ENFORCING, superuserCount = 5),
                        isSulogEnabled = true,
                        droppedCount = 0L,
                        envState = safeEnvState(0),
                    ),
                    actions = SafetyEntryActions(
                        onOpenAudit = {},
                        onOpenEnvCheck = { openedEnv.value++ },
                        onSetKernelUmountEnabled = { if (it) bump("umount") },
                        onSetSelinuxHideEnabled = { if (it) bump("selinuxHide") },
                        onSetDefaultUmountModules = { if (it) bump("defaultUmount") },
                        onSetAdbRootEnabled = { if (it) bump("adbRoot") },
                        onSetShellSuAdbOnlyEnabled = { if (it) bump("shellAdb") },
                        onSetAutoJailbreak = { if (it) bump("jailbreak") },
                        onRefreshOverview = { refreshed.value++ },
                    ),
                    bottomInnerPadding = 0.dp,
                )
            }
        }
        rule.waitForIdle()

        val act = rule.activity
        assertTrue(act.getString(R.string.safety_overview_risk_safe).let { rule.onAllNodesWithText(it, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() })
        rule.onNodeWithContentDescription(act.getString(R.string.safety_overview_refresh)).performClick()
        assertEquals(1, refreshed.value)

        val cases = listOf(
            R.string.settings_kernel_umount to "umount",
            R.string.settings_selinux_hide to "selinuxHide",
            R.string.settings_umount_modules_default to "defaultUmount",
            R.string.settings_adb_root to "adbRoot",
            R.string.settings_shell_su_adb_only to "shellAdb",
            R.string.settings_auto_jailbreak to "jailbreak",
        )
        for ((resId, key) in cases) {
            clickLazyText(act.getString(resId))
        }
        assertEquals(1, toggles["umount"])
        assertEquals(1, toggles["selinuxHide"])
        assertEquals(1, toggles["defaultUmount"])
        assertEquals(1, toggles["adbRoot"])
        assertEquals(1, toggles["shellAdb"])
        assertEquals(1, toggles["jailbreak"])
    }

    @Test
    fun safetyEntryCouiForcedManagedUnsupportedAndWarningStates() {
        var forcedClicks = 0
        var defaultClicks = 0
        val gatedSettings = baseSettingsState().copy(
            kernelUmountStatus = "forced",
            selinuxHideStatus = "unsupported",
            adbRootStatus = "managed",
            shellSuAdbOnlyStatus = "unsupported",
            isLateLoadMode = false,
            autoJailbreak = true,
        )

        rule.setContent {
            CouiMuSuNextTheme(appSettings = settings(dark = true)) {
                SafetyEntryCoui(
                    auditStatus = "audit status",
                    envStatus = "env status",
                    overviewData = SafetyEntryOverviewData(
                        settings = gatedSettings,
                        overview = SafetyOverviewState(selinuxMode = SelinuxMode.PERMISSIVE, superuserCount = 3),
                        isSulogEnabled = true,
                        droppedCount = 8L,
                        envState = safeEnvState(1),
                    ),
                    actions = SafetyEntryActions(
                        onOpenAudit = {},
                        onOpenEnvCheck = {},
                        onSetKernelUmountEnabled = { forcedClicks++ },
                        onSetSelinuxHideEnabled = { forcedClicks++ },
                        onSetDefaultUmountModules = { if (it) defaultClicks++ },
                        onSetAdbRootEnabled = { forcedClicks++ },
                        onSetShellSuAdbOnlyEnabled = { forcedClicks++ },
                        onSetAutoJailbreak = { forcedClicks++ },
                    ),
                    bottomInnerPadding = 0.dp,
                )
            }
        }
        rule.waitForIdle()

        val act = rule.activity
        assertTrue(rule.onAllNodesWithText(act.getString(R.string.safety_overview_risk_warning), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        assertTrue(rule.onAllNodesWithText(act.getString(R.string.selinux_status_permissive), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        assertLazyTextPresent(act.getString(R.string.safety_auto_jailbreak_active_warning))

        val gatedTitles = listOf(
            R.string.settings_kernel_umount,
            R.string.settings_selinux_hide,
            R.string.settings_adb_root,
            R.string.settings_shell_su_adb_only,
            R.string.settings_auto_jailbreak,
        )
        for (resId in gatedTitles) {
            clickLazyText(act.getString(resId))
        }
        assertEquals(0, forcedClicks)

        clickLazyText(act.getString(R.string.settings_umount_modules_default))
        assertEquals(1, defaultClicks)
    }

    @Test
    fun safetyEntryMaterialRendersAndSwitchesToggleWithGating() {
        val events = mutableListOf<String>()
        val matSettings = baseSettingsState().copy(
            isKernelUmountEnabled = true,
            adbRootStatus = "forced",
        )
        rule.setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                SafetyEntryMaterial(
                    auditStatus = "audit",
                    envStatus = "env",
                    overviewData = SafetyEntryOverviewData(
                        settings = matSettings,
                        overview = SafetyOverviewState(selinuxMode = SelinuxMode.ENFORCING, superuserCount = 2),
                        isSulogEnabled = false,
                        droppedCount = 0L,
                        envState = safeEnvState(0),
                    ),
                    actions = SafetyEntryActions(
                        onOpenAudit = {},
                        onOpenEnvCheck = {},
                        onSetKernelUmountEnabled = { events.add("umount:$it") },
                        onSetAdbRootEnabled = { events.add("adb:$it") },
                        onSetDefaultUmountModules = { events.add("defUmount:$it") },
                    ),
                    bottomInnerPadding = 0.dp,
                )
            }
        }
        rule.waitForIdle()
        val act = rule.activity
clickLazyText(act.getString(R.string.settings_kernel_umount))
        clickLazyText(act.getString(R.string.settings_umount_modules_default))
        clickLazyText(act.getString(R.string.settings_adb_root))

        assertTrue("Expected kernel umount toggle off, got $events", events.contains("umount:false"))
        assertTrue("Expected default umount toggle on, got $events", events.contains("defUmount:true"))
        assertFalse("Forced ADB root must not toggle, got $events", events.any { it.startsWith("adb:") })
    }
}
