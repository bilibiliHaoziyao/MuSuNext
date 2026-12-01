package org.musu.next.ui.screen.template

import android.content.ClipData
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import org.musu.next.R
import org.musu.next.ui.LocalUiMode
import org.musu.next.ui.UiMode
import org.musu.next.ui.navigation3.LocalNavigator
import org.musu.next.ui.navigation3.Route
import org.musu.next.ui.util.isNetworkAvailable
import org.musu.next.ui.viewmodel.TemplateViewModel
import top.yukonga.miuix.kmp.basic.SnackbarHostState as MiuixSnackbarHostState

@Composable
fun AppProfileTemplateScreen() {
    val uiMode = LocalUiMode.current
    val navigator = LocalNavigator.current
    val viewModel = viewModel<TemplateViewModel>()
    val screenState by viewModel.uiState.collectAsStateWithLifecycle()
    val clipboard = LocalClipboard.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val requestKey = "template_edit"
    val snackBarHost = remember { SnackbarHostState() }
    val miuixSnackbarHost = remember { MiuixSnackbarHostState() }

    LaunchedEffect(Unit) {
        if (screenState.templateList.isEmpty()) {
            viewModel.fetchTemplates()
        }
    }

    LaunchedEffect(Unit) {
        navigator.observeResult<Boolean>(requestKey).collect { success ->
            if (success) {
                if (uiMode == UiMode.Miuix) {
                    navigator.clearResult(requestKey)
                }
                viewModel.fetchTemplates()
            }
        }
    }

    val importEmptyText = stringResource(R.string.app_profile_template_import_empty)
    val importSuccessText = stringResource(R.string.app_profile_template_import_success)
    val exportEmptyText = stringResource(R.string.app_profile_template_export_empty)

    fun showMessage(message: String) {
        scope.launch {
            // Miuix 变体渲染自己的 miuixSnackbarHost；
            // Material 变体与 Life/COUI 共用下面那层风格无关的 SnackbarHost。
            if (uiMode == UiMode.Miuix) {
                miuixSnackbarHost.showSnackbar(message)
            } else {
                snackBarHost.showSnackbar(message)
            }
        }
    }

    val uiState = screenState.copy(offline = !isNetworkAvailable(context))
    val actions = TemplateActions(
        onBack = dropUnlessResumed { navigator.pop() },
        onRefresh = { forceSync ->
            scope.launch {
                viewModel.fetchTemplates(forceSync)
            }
        },
        onImport = {
            scope.launch {
                clipboard.getClipEntry()?.clipData?.getItemAt(0)?.text?.toString()?.let { templateText ->
                    if (templateText.isEmpty()) {
                        showMessage(importEmptyText)
                        return@let
                    }
                    viewModel.importTemplates(
                        templateText,
                        onSuccess = {
                            showMessage(importSuccessText)
                            viewModel.fetchTemplates(false)
                        },
                        onFailure = { showMessage(it) },
                    )
                }
            }
        },
        onExport = {
            scope.launch {
                viewModel.exportTemplates(
                    onTemplateEmpty = {
                        showMessage(exportEmptyText)
                    },
                    callback = { templateText ->
                        clipboard.setClipEntry(
                            ClipEntry(ClipData.newPlainText("template", templateText))
                        )
                    },
                )
            }
        },
        onCreateTemplate = {
            when (uiMode) {
                UiMode.Life -> navigator.navigateForResult(
                    Route.TemplateEditor(TemplateViewModel.TemplateInfo(), false),
                    requestKey,
                )

                UiMode.Miuix -> navigator.navigateForResult(
                    Route.TemplateEditor(TemplateViewModel.TemplateInfo(), false),
                    requestKey,
                )

                UiMode.Material -> navigator.push(
                    Route.TemplateEditor(TemplateViewModel.TemplateInfo(), false)
                )

                UiMode.Coui -> navigator.navigateForResult(
                    Route.TemplateEditor(TemplateViewModel.TemplateInfo(), false),
                    requestKey,
                )
            }
        },
        onOpenTemplate = { template ->
            when (uiMode) {
                UiMode.Life -> navigator.navigateForResult(
                    Route.TemplateEditor(template, !template.local),
                    requestKey,
                )

                UiMode.Miuix -> navigator.navigateForResult(
                    Route.TemplateEditor(template, !template.local),
                    requestKey,
                )

                UiMode.Material -> navigator.push(
                    Route.TemplateEditor(template, !template.local)
                )

                UiMode.Coui -> navigator.navigateForResult(
                    Route.TemplateEditor(template, !template.local),
                    requestKey,
                )
            }
        },
    )

    Box(modifier = Modifier.fillMaxSize()) {
        when (uiMode) {
            UiMode.Life -> AppProfileTemplateScreenLife(
                state = uiState,
                actions = actions,
                snackBarHost = snackBarHost,
            )

            UiMode.Miuix -> AppProfileTemplateScreenMiuix(
                state = uiState,
                actions = actions,
                snackBarHost = miuixSnackbarHost,
            )

            UiMode.Material -> AppProfileTemplateScreenMaterial(
                state = uiState,
                actions = actions,
                snackBarHost = snackBarHost,
            )

            UiMode.Coui -> AppProfileTemplateScreenCoui(
                state = uiState,
                actions = actions,
                snackBarHost = snackBarHost,
            )
        }

        // Life / COUI 变体只收 snackBarHost 参数、不渲染宿主，导入/导出的结果提示会完全静默。
        // 这里在分发外层统一挂一个风格无关的宿主补齐；Material 变体已渲染同一 state，故不重复渲染。
        if (uiMode == UiMode.Life || uiMode == UiMode.Coui) {
            SnackbarHost(
                hostState = snackBarHost,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
            )
        }
    }
}
