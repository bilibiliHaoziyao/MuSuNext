package org.musu.next.ui.screen.flash

import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.os.Parcelable
import android.util.Log
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Adb
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.RemoveModerator
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize
import org.musu.next.R
import org.musu.next.ui.util.FlashResult
import org.musu.next.ui.util.LkmSelection
import org.musu.next.ui.util.downloadBoot
import org.musu.next.ui.util.flashModule
import org.musu.next.ui.util.installBoot
import org.musu.next.ui.util.restoreBoot
import org.musu.next.ui.util.uninstallPermanently
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.time.Duration.Companion.milliseconds

enum class FlashingStatus {
    FLASHING,
    SUCCESS,
    FAILED
}

enum class UninstallType(val icon: ImageVector, val title: Int, val message: Int) {
    TEMPORARY(
        Icons.Rounded.RemoveModerator,
        R.string.settings_uninstall_temporary,
        R.string.settings_uninstall_temporary_message
    ),
    PERMANENT(
        Icons.Rounded.DeleteForever,
        R.string.settings_uninstall_permanent,
        R.string.settings_uninstall_permanent_message
    ),
    RESTORE_STOCK_IMAGE(
        Icons.Rounded.RestartAlt,
        R.string.settings_restore_stock_image,
        R.string.settings_restore_stock_image_message
    ),
    NONE(Icons.Rounded.Adb, 0, 0)
}

@Parcelize
sealed class FlashIt : Parcelable {
    @Parcelize
    data class FlashBoot(
        val boot: Uri? = null,
        val lkm: LkmSelection,
        val ota: Boolean,
        val partition: String? = null,
        val allowShell: Boolean = false,
        val enableAdb: Boolean = false,
        val backup: Boolean = false,
    ) : FlashIt()

    @Parcelize
    data class DownloadBoot(
        val url: String,
        val partition: String,
        val lkm: LkmSelection,
        val allowShell: Boolean = false,
        val enableAdb: Boolean = false,
        val backup: Boolean = false,
    ) : FlashIt()

    @Parcelize
    data class FlashModules(val uris: List<Uri>) : FlashIt()

    @Parcelize
    data object FlashRestore : FlashIt()

    @Parcelize
    data object FlashUninstall : FlashIt()
}

fun flashModulesSequentially(
    uris: List<Uri>,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit
): FlashResult {
    var needsReboot = false
    for (uri in uris) {
        flashModule(uri, onStdout, onStderr).apply {
            needsReboot = needsReboot || showReboot
            if (code != 0) {
                return FlashResult(code, err, needsReboot)
            }
        }
    }
    return FlashResult(0, "", needsReboot)
}

fun flashIt(
    flashIt: FlashIt,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit
): FlashResult {
    return when (flashIt) {
        is FlashIt.FlashBoot -> installBoot(
            flashIt.boot,
            flashIt.lkm,
            flashIt.ota,
            flashIt.partition,
            flashIt.allowShell,
            flashIt.enableAdb,
            flashIt.backup,
            onStdout,
            onStderr
        )

        is FlashIt.DownloadBoot -> downloadBoot(
            flashIt.url,
            flashIt.partition,
            flashIt.lkm,
            flashIt.allowShell,
            flashIt.enableAdb,
            flashIt.backup,
            onStdout,
            onStderr
        )

        is FlashIt.FlashModules -> {
            flashModulesSequentially(flashIt.uris, onStdout, onStderr)
        }

        FlashIt.FlashRestore -> restoreBoot(onStdout, onStderr)
        FlashIt.FlashUninstall -> uninstallPermanently(onStdout, onStderr)
    }
}

/**
 * Runs [flashIt] exactly once per flash session and reports the outcome through
 * [onFlashingStatusChange].
 *
 * [flashingStatus] is threaded in on purpose: it (and [text]) are `rememberSaveable`, so after an
 * activity recreation they come back as "FLASHING + non-empty text" while the coroutine that did
 * the work is already dead. Keying the start on `text.isEmpty()` therefore used to leave the
 * screen reporting "flashing" forever, which also kept the back button disabled. A restored
 * non-empty text with a still-FLASHING status now means the session was interrupted, and that is
 * reported as FAILED instead of being silently ignored or, worse, re-flashed.
 */
@Composable
fun FlashEffect(
    flashIt: FlashIt,
    text: String,
    flashingStatus: FlashingStatus,
    logContent: StringBuilder,
    onTextUpdate: (String) -> Unit,
    onShowRebootChange: (Boolean) -> Unit,
    onFlashingStatusChange: (FlashingStatus) -> Unit,
    enabled: Boolean = true
) {
    LaunchedEffect(enabled) {
        if (!enabled) {
            return@LaunchedEffect
        }
        // Already finished (covers the rotation case where a terminal status was restored).
        if (flashingStatus != FlashingStatus.FLASHING) {
            return@LaunchedEffect
        }
        // Restored output without a running job: the previous composition was torn down and its
        // coroutine cancelled with it. Report a failure so the user gets the back button back.
        if (text.isNotEmpty()) {
            Log.w(TAG_FLASH, "flash session restored without a running job, reporting failure")
            onFlashingStatusChange(FlashingStatus.FAILED)
            return@LaunchedEffect
        }

        var currentText = text
        val mainHandler = Handler(Looper.getMainLooper())
        // Anything that is not an explicit success must end up FAILED, including whatever
        // escapes flashIt() (SecurityException from openInputStream, IOException from
        // createTempFile, a missing shell in withNewRootShell, ...). Leaving the status at
        // FLASHING locks the user on this screen because back stays disabled.
        var outcome = FlashingStatus.FAILED
        try {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    flashIt(flashIt, onStdout = {
                        val tempText = "$it\n"
                        if (tempText.startsWith("\u001B[H\u001B[J")) { // clear command
                            currentText = tempText.substring(6)
                        } else {
                            currentText += tempText
                        }
                        mainHandler.post {
                            onTextUpdate(currentText)
                        }
                        logContent.append(it).append("\n")
                    }, onStderr = {
                        logContent.append(it).append("\n")
                    })
                }.getOrElse { e ->
                    if (e is CancellationException) throw e
                    Log.e(TAG_FLASH, "flashIt threw", e)
                    val message = e.message ?: e.javaClass.simpleName
                    logContent.append(message).append("\n")
                    FlashResult(-1, message, false)
                }
            }

            if (result.code != 0) {
                currentText += "Error code: ${result.code}.\n ${result.err} Please save and check the log.\n"
                mainHandler.post {
                    onTextUpdate(currentText)
                }
            }
            if (result.showReboot) {
                currentText += "\n\n\n"
                mainHandler.post {
                    onTextUpdate(currentText)
                    onShowRebootChange(true)
                }
            }
            outcome = if (result.code == 0) FlashingStatus.SUCCESS else FlashingStatus.FAILED
        } finally {
            // Single exit point: the status is published exactly once and never stays FLASHING.
            val finalStatus = outcome
            mainHandler.post {
                onFlashingStatusChange(finalStatus)
            }
        }
    }
}

private const val TAG_FLASH = "FlashEffect"

fun saveLog(
    logContent: StringBuilder,
    scope: CoroutineScope,
    showMessage: (String) -> Unit
): () -> Unit {
    return {
        // Snapshot on the calling (main) thread: the builder is still being appended to from the
        // flash IO thread, so it must not be read from a second thread later.
        val content = logContent.toString()
        scope.launch {
            // Downloads/ is often unwritable without storage permission; the old code ran
            // writeText on the main thread and let that IOException crash the app.
            val saved = withContext(Dispatchers.IO) {
                runCatching {
                    val format = SimpleDateFormat("yyyy-MM-dd-HH-mm-ss", Locale.getDefault())
                    val date = format.format(Date())
                    val file = File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                        "MuSuNext_install_log_${date}.log"
                    )
                    file.writeText(content)
                    file.absolutePath
                }
            }
            saved.onSuccess { path ->
                showMessage("Log saved to $path")
            }.onFailure { e ->
                Log.e(TAG_FLASH, "failed to save flash log", e)
                showMessage("Failed to save log: ${e.message ?: e.javaClass.simpleName}")
            }
        }
    }
}

private const val JAILBREAK_WARNING_COUNTDOWN = 10

@Composable
fun JailbreakFlashWarningDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    var countdown by remember { mutableIntStateOf(JAILBREAK_WARNING_COUNTDOWN) }

    LaunchedEffect(Unit) {
        while (countdown > 0) {
            delay(1000.milliseconds)
            countdown--
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(android.R.string.dialog_alert_title)) },
        text = {
            Text(
                stringResource(R.string.jailbreak_flash_warning),
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = countdown == 0
            ) {
                Text(
                    if (countdown > 0)
                        stringResource(R.string.jailbreak_flash_warning_countdown, countdown)
                    else
                        stringResource(R.string.install_next)
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        }
    )
}
