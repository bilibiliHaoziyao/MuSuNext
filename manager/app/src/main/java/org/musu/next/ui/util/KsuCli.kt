package org.musu.next.ui.util

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Environment
import android.os.Parcelable
import android.os.SystemClock
import android.provider.OpenableColumns
import android.system.Os
import android.util.Log
import com.topjohnwu.superuser.CallbackList
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ShellUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize
import org.musu.next.BuildConfig
import org.musu.next.Natives
import org.musu.next.core.tasks.BootKernelVersion
import org.musu.next.core.tasks.ExtractImage
import org.musu.next.core.tasks.ProbeResult
import org.musu.next.core.utils.DataSourceChannel
import org.musu.next.data.registry.DownloadVerificationException
import org.musu.next.data.registry.RegistryDownloadStore
import org.musu.next.data.registry.copyForInstall
import org.musu.next.ksuApp
import okhttp3.OkHttpClient
import org.json.JSONArray
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit
import java.util.zip.ZipFile

/**
 * @author weishu
 * @date 2023/1/1.
 */
private const val TAG = "KsuCli"

private fun getKsuDaemonPath(): String {
    return ksuApp.applicationInfo.nativeLibraryDir + File.separator + "libksud.so"
}

// Single-quote a value for safe interpolation
private fun String.shellQuote(): String = "'" + replace("'", "'\\''") + "'"

data class FlashResult(val code: Int, val err: String, val showReboot: Boolean) {
    constructor(result: Shell.Result, showReboot: Boolean) : this(result.code, result.err.joinToString("\n"), showReboot)
    constructor(result: Shell.Result) : this(result, result.isSuccess)
}

/**
 * Both shells used to be plain fields of the `object`, so the very first touch of [KsuCli] — from
 * any thread, the main thread included — synchronously spawned two `su` processes. On a device
 * where KernelSU is installed but not yet authorised, `su` blocks on the grant prompt, which means
 * an ANR. `by lazy` keeps the initialiser free of subprocesses; callers that must not block pass
 * through [ensureShell] or run on [Dispatchers.IO].
 */
object KsuCli {
    val SHELL: Shell by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { createRootShell() }
    val GLOBAL_MNT_SHELL: Shell by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { createRootShell(true) }
}

/** Builds the root shell off the calling thread, so a slow `su` prompt cannot block the caller. */
suspend fun ensureShell(globalMnt: Boolean = false): Shell = withContext(Dispatchers.IO) {
    if (globalMnt) KsuCli.GLOBAL_MNT_SHELL else KsuCli.SHELL
}

fun getRootShell(globalMnt: Boolean = false): Shell {
    return if (globalMnt) KsuCli.GLOBAL_MNT_SHELL else {
        KsuCli.SHELL
    }
}

inline fun <T> withNewRootShell(
    globalMnt: Boolean = false,
    block: Shell.() -> T
): T {
    return createRootShell(globalMnt).use(block)
}

fun Uri.getFileName(context: Context): String? {
    var fileName: String? = null
    val contentResolver: ContentResolver = context.contentResolver
    val cursor: Cursor? = contentResolver.query(this, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            fileName = it.getString(it.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
        }
    }
    return fileName
}

fun createRootShell(globalMnt: Boolean = false): Shell {
    Shell.enableVerboseLogging = BuildConfig.DEBUG
    val builder = Shell.Builder.create()
    return try {
        if (globalMnt) {
            builder.build(getKsuDaemonPath(), "debug", "su", "-g")
        } else {
            builder.build(getKsuDaemonPath(), "debug", "su")
        }
    } catch (e: Throwable) {
        Log.w(TAG, "ksu failed: ", e)
        try {
            if (globalMnt) {
                builder.build("su", "-mm")
            } else {
                builder.build("su")
            }
        } catch (e: Throwable) {
            Log.e(TAG, "su failed: ", e)
            builder.build("sh")
        }
    }
}

fun execKsud(args: String, newShell: Boolean = false, globalMnt: Boolean = false): Boolean {
    return if (newShell) {
        withNewRootShell(globalMnt = globalMnt) {
            ShellUtils.fastCmdResult(this, "${getKsuDaemonPath()} $args")
        }
    } else {
        ShellUtils.fastCmdResult(getRootShell(globalMnt), "${getKsuDaemonPath()} $args")
    }
}

/**
 * Like [execKsud], but hands back stdout. Commands such as `snapshot create` answer with a single JSON
 * object and there is no other way to read it: the exit code alone cannot carry the reason.
 */
fun execKsudForResult(args: String, newShell: Boolean = false, globalMnt: Boolean = false): Result<String> {
    val cmd = "${getKsuDaemonPath()} $args"
    val out = ArrayList<String>()
    val result = if (newShell) {
        withNewRootShell(globalMnt = globalMnt) { newJob().add(cmd).to(out, null).exec() }
    } else {
        getRootShell(globalMnt).newJob().add(cmd).to(out, null).exec()
    }
    return if (result.isSuccess) {
        Result.success(out.joinToString("\n"))
    } else {
        val detail = result.err.joinToString(" ").trim()
        Result.failure(
            IOException(
                buildString {
                    append("ksud $args exited with ${result.code}")
                    if (detail.isNotEmpty()) append(": ").append(detail)
                }
            )
        )
    }
}

suspend fun getFeatureStatus(feature: String): String = withContext(Dispatchers.IO) {
    val shell = getRootShell()
    val out = shell.newJob()
        .add("${getKsuDaemonPath()} feature check $feature").to(ArrayList<String>(), null).exec().out
    out.firstOrNull()?.trim().orEmpty()
}

suspend fun getFeaturePersistValue(feature: String): Long? = readFeatureValue("--config $feature")

// Current value in kernel
suspend fun getFeatureValue(feature: String): Long? = readFeatureValue(feature)

private suspend fun readFeatureValue(args: String): Long? = withContext(Dispatchers.IO) {
    val shell = getRootShell()
    val out = shell.newJob()
        .add("${getKsuDaemonPath()} feature get $args").to(ArrayList<String>(), null).exec().out
    val valueLine = out.firstOrNull { it.trim().startsWith("Value:") } ?: return@withContext null
    valueLine.substringAfter("Value:").trim().toLongOrNull()
}

fun install() {
    val start = SystemClock.elapsedRealtime()
    val libadbroot = File(ksuApp.applicationInfo.nativeLibraryDir, "libadbroot.so").absolutePath
    val result = execKsud("install --libadbroot $libadbroot --data-path ${ksuApp.applicationInfo.deviceProtectedDataDir}", true)
    Log.w(TAG, "install result: $result, cost: ${SystemClock.elapsedRealtime() - start}ms")
}

fun listModules(): String {
    val shell = getRootShell()

    val out = shell.newJob()
        .add("${getKsuDaemonPath()} module list").to(ArrayList(), null).exec().out
    return out.joinToString("\n").ifBlank { "[]" }
}

fun getModuleCount(): Int {
    val result = listModules()
    runCatching {
        val array = JSONArray(result)
        return array.length()
    }.getOrElse { return 0 }
}

fun getSuperuserCount(): Int {
    return Natives.getSuperuserCount()
}

fun toggleModule(id: String, enable: Boolean): Boolean {
    val cmd = if (enable) {
        "module enable $id"
    } else {
        "module disable $id"
    }
    val result = execKsud(cmd, true)
    Log.i(TAG, "$cmd result: $result")
    return result
}

fun undoUninstallModule(id: String): Boolean {
    val cmd = "module undo-uninstall $id"
    val result = execKsud(cmd, true)
    Log.i(TAG, "undo uninstall module $id result: $result")
    return result
}

fun uninstallModule(id: String): Boolean {
    val cmd = "module uninstall $id"
    val result = execKsud(cmd, true)
    Log.i(TAG, "uninstall module $id result: $result")
    return result
}

private fun flashWithIO(
    cmd: String,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit
): Shell.Result {

    val stdoutCallback: CallbackList<String?> = object : CallbackList<String?>() {
        override fun onAddElement(s: String?) {
            onStdout(s ?: "")
        }
    }

    val stderrCallback: CallbackList<String?> = object : CallbackList<String?>() {
        override fun onAddElement(s: String?) {
            onStderr(s ?: "")
        }
    }

    return withNewRootShell {
        newJob().add(cmd).to(stdoutCallback, stderrCallback).exec()
    }
}

fun flashModule(
    uri: Uri,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit
): FlashResult {
    // Registry downloads live in app-private storage and carry their expected size + SHA-256;
    // the exact copy handed to ksud is re-hashed right before installing.
    val storeRoot = File(ksuApp.filesDir, RegistryDownloadStore.DIR_NAME)
    val expected = if (uri.scheme == ContentResolver.SCHEME_FILE) {
        uri.path?.let { RegistryDownloadStore.expectedFor(storeRoot, File(it)) }
    } else {
        null
    }
    val file = File.createTempFile("module-", ".zip", ksuApp.cacheDir)
    try {
        try {
            val input = ksuApp.contentResolver.openInputStream(uri) ?: throw IOException("Cannot open $uri")
            input.use { copyForInstall(it, file, expected) }
        } catch (e: IOException) {
            Log.w("MuSu Next", "module $uri not installed: ${e.message}")
            if (e is DownloadVerificationException) {
                // Corrupted or tampered after download: never keep it around for a retry.
                uri.path?.let { RegistryDownloadStore.delete(storeRoot, File(it)) }
            }
            val message = "! ${e.message ?: "Failed to read module"}"
            onStderr(message)
            return FlashResult(1, message, false)
        }
        val cmd = "module install ${file.absolutePath}"
        val result = flashWithIO("${getKsuDaemonPath()} $cmd", onStdout, onStderr)
        Log.i("MuSu Next", "install module $uri result: $result")
        return FlashResult(result, result.isSuccess && moduleNeedsReboot(file))
    } finally {
        file.delete()
    }
}

private val MODULE_ID_REGEX = Regex("^[a-zA-Z][a-zA-Z0-9._-]+$")

// A hot installed module goes live without leaving the "update" flag behind
private fun moduleNeedsReboot(zip: File): Boolean {
    val id = runCatching {
        ZipFile(zip).use { archive ->
            val entry = archive.getEntry("module.prop") ?: return@use null
            archive.getInputStream(entry).bufferedReader().useLines { lines ->
                lines.map { it.trim() }.firstOrNull { it.startsWith("id=") }?.substringAfter('=')?.trim()
            }
        }
    }.getOrNull()
    if (id == null || !MODULE_ID_REGEX.matches(id)) return true
    val dir = "/data/adb/modules/$id"
    // Any failure to check counts as needing a reboot
    return !ShellUtils.fastCmdResult(getRootShell(), "[ -d $dir ] && [ ! -e $dir/update ]")
}

fun runModuleAction(
    moduleId: String, onStdout: (String) -> Unit, onStderr: (String) -> Unit
): Boolean {
    if (!MODULE_ID_REGEX.matches(moduleId)) {
        Log.e(TAG, "runModuleAction: rejecting invalid module id: $moduleId")
        return false
    }
    val stdoutCallback: CallbackList<String?> = object : CallbackList<String?>() {
        override fun onAddElement(s: String?) {
            onStdout(s ?: "")
        }
    }

    val stderrCallback: CallbackList<String?> = object : CallbackList<String?>() {
        override fun onAddElement(s: String?) {
            onStderr(s ?: "")
        }
    }

    val result = withNewRootShell(true) {
        newJob().add("${getKsuDaemonPath()} module action '$moduleId'")
            .to(stdoutCallback, stderrCallback).exec()
    }

    Log.i("MuSu Next", "Module runAction result: $result")

    return result.isSuccess
}

/**
 * Runs a prepared one-shot script command (see ScriptCommand) in a new root shell in the
 * global mount namespace, like a module action. Returns the exit code.
 */
fun runOneshotScript(
    command: String, onStdout: (String) -> Unit, onStderr: (String) -> Unit
): Int {
    val stdoutCallback: CallbackList<String?> = object : CallbackList<String?>() {
        override fun onAddElement(s: String?) {
            onStdout(s ?: "")
        }
    }

    val stderrCallback: CallbackList<String?> = object : CallbackList<String?>() {
        override fun onAddElement(s: String?) {
            onStderr(s ?: "")
        }
    }

    val result = withNewRootShell(true) {
        newJob().add(command).to(stdoutCallback, stderrCallback).exec()
    }
    Log.i(TAG, "one-shot script exit code: ${result.code}")
    return result.code
}

/** Removes a script's extraction directory, including files the script created as root. */
fun removeAsRoot(path: String): Boolean {
    return ShellUtils.fastCmdResult(getRootShell(), "rm -rf ${path.shellQuote()}")
}

fun restoreBoot(
    onStdout: (String) -> Unit, onStderr: (String) -> Unit
): FlashResult {
    val result = flashWithIO("${getKsuDaemonPath()} boot-restore -f", onStdout, onStderr)
    return FlashResult(result)
}

fun uninstallPermanently(
    onStdout: (String) -> Unit, onStderr: (String) -> Unit
): FlashResult {
    val result = flashWithIO("${getKsuDaemonPath()} uninstall --package-name ${BuildConfig.APPLICATION_ID}", onStdout, onStderr)
    return FlashResult(result)
}

@Parcelize
sealed class LkmSelection : Parcelable {
    @Parcelize
    data class LkmUri(val uri: Uri) : LkmSelection()

    @Parcelize
    data class KmiString(val value: String) : LkmSelection()

    @Parcelize
    data object KmiNone : LkmSelection()
}

private fun writeLkmFile(lkm: LkmSelection): File? {
    if (lkm !is LkmSelection.LkmUri) return null
    val file = File(ksuApp.cacheDir, "musu-tmp-lkm.ko")
    ksuApp.contentResolver.openInputStream(lkm.uri)?.use { input ->
        file.outputStream().use { output -> input.copyTo(output) }
    }
    return file
}

private fun bootPatchFlags(
    allowShell: Boolean,
    enableAdb: Boolean,
    forceBackup: Boolean,
): String = buildString {
    if (allowShell) append(" --allow-shell")
    if (enableAdb) append(" --enable-adbd")
    if (forceBackup) append(" --backup")
}

fun installBoot(
    bootUri: Uri?,
    lkm: LkmSelection,
    ota: Boolean,
    partition: String?,
    allowShell: Boolean,
    enableAdb: Boolean,
    forceBackup: Boolean,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
): FlashResult {
    val resolver = ksuApp.contentResolver

    // A null stream used to be skipped silently by `this?.copyTo(output)`, leaving a 0-byte
    // boot.img that was still handed to ksud via `-b`: the user believed their own image was
    // being flashed while an empty file was. Every failure path now aborts before ksud runs.
    var bootFile: File? = null
    if (bootUri != null) {
        val target = File(ksuApp.cacheDir, "boot.img")
        val input = runCatching { resolver.openInputStream(bootUri) }
            .onFailure { Log.e(TAG, "open boot image failed: $bootUri", it) }
            .getOrNull()
        if (input == null) {
            val message = "Cannot read the selected image"
            onStderr("! $message")
            return FlashResult(-1, message, false)
        }
        try {
            input.use { source -> target.outputStream().use { output -> source.copyTo(output) } }
        } catch (e: IOException) {
            Log.e(TAG, "copy boot image failed: $bootUri", e)
            target.delete()
            val message = "Failed to read the selected image: ${e.message ?: e.javaClass.simpleName}"
            onStderr("! $message")
            return FlashResult(-1, message, false)
        }
        if (target.length() <= 0L) {
            target.delete()
            val message = "The selected image is empty"
            onStderr("! $message")
            return FlashResult(-1, message, false)
        }
        bootFile = target
    }

    var cmd = "boot-patch"

    cmd += if (bootFile == null) {
        // no boot.img, use -f to flash
        " -f"
    } else {
        " -b ${bootFile.absolutePath}"
    }
    cmd += bootPatchFlags(allowShell, enableAdb, forceBackup)

    if (ota) {
        cmd += " -u"
    }

    val lkmFile = writeLkmFile(lkm)
    if (lkmFile != null) {
        cmd += " -m ${lkmFile.absolutePath}"
    } else if (lkm is LkmSelection.KmiString) {
        cmd += " --kmi ${lkm.value}"
    }

    if (bootFile != null) {
        val downloadsDir =
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        cmd += " -o $downloadsDir"
    }

    partition?.let { part ->
        cmd += " --partition $part"
    }

    try {
        val result = flashWithIO("${getKsuDaemonPath()} $cmd", onStdout, onStderr)
        Log.i("MuSu Next", "install boot result: ${result.isSuccess}")

        // if boot uri is empty, it is direct install, when success, we should show reboot button
        val showReboot = bootUri == null && result.isSuccess // we create a temporary val here, to avoid calc showReboot double
        if (showReboot) { // because we decide do not update ksud when startActivity
            // A failure here must not turn a successful patch into a reported failure.
            runCatching { install() }
                .onFailure { Log.e(TAG, "post-flash ksud install failed", it) }
        }
        return FlashResult(result, showReboot)
    } finally {
        // Temp copies must go away on every path, including the ones that throw.
        bootFile?.delete()
        lkmFile?.delete()
    }
}

fun downloadBoot(
    url: String,
    partition: String,
    lkm: LkmSelection,
    allowShell: Boolean,
    enableAdb: Boolean,
    forceBackup: Boolean,
    onStdout: (String) -> Unit,
    onStderr: (String) -> Unit,
): FlashResult {
    val bootFile = File(ksuApp.cacheDir, "download-boot.img")
    var probedKmi: String? = null
    try {
        onStdout("- Downloading and extracting boot image")
        val channel = DataSourceChannel(newDownloadClient(), url)
        val magic = readMagic(channel)
        val image = ExtractImage(bootFile, onStdout)
        // Extract the KMI here while the payload is open. ZipFile closes the
        // channel it is built on, so probe on a separate channel.
        val probeChannel = DataSourceChannel(newDownloadClient(), url)
        probedKmi = try {
            if (magic == "CrAU") {
                ExtractImage.probePayload(
                    probeChannel,
                    withKmi = lkm is LkmSelection.KmiNone,
                    onProgress = onStdout,
                ).kmi
            } else {
                ExtractImage.probe(
                    probeChannel,
                    withKmi = lkm is LkmSelection.KmiNone,
                    onProgress = onStdout,
                ).kmi
            }
        } finally {
            probeChannel.close()
        }
        if (magic == "CrAU") {
            image.consumePayload(channel, partition)
        } else {
            image.consume(channel, partition)
        }
    } catch (e: Exception) {
        bootFile.delete()
        return FlashResult(-1, e.message ?: "Download failed", false)
    }

    // init_boot/vendor_boot carry no kernel, so their KMI comes from the
    // payload's boot probe and must be passed explicitly. A remote download
    // is unrelated to this device, so ksud must not use the local kernel.
    val autoKmi = if (lkm is LkmSelection.KmiNone) {
        (probedKmi ?: BootKernelVersion.parseKmiFromBoot(bootFile))?.also {
            onStdout("- Auto detected KMI: $it")
        }
    } else {
        null
    }
    if (autoKmi == null && lkm is LkmSelection.KmiNone) {
        bootFile.delete()
        return FlashResult(-1, "Failed to determine KMI from the package", false)
    }

    var cmd = "${getKsuDaemonPath()} boot-patch -b ${bootFile.absolutePath}"
    cmd += bootPatchFlags(allowShell, enableAdb, forceBackup)

    val lkmFile = writeLkmFile(lkm)
    if (lkmFile != null) {
        cmd += " -m ${lkmFile.absolutePath}"
    } else if (lkm is LkmSelection.KmiString) {
        cmd += " --kmi ${lkm.value}"
    }
    if (autoKmi != null) cmd += " --kmi $autoKmi"
    cmd += " --partition $partition"
    // ksud defaults to cwd, which is read-only in the su session; use Downloads.
    val downloadsDir =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
    cmd += " -o $downloadsDir"

    val stdoutCallback: CallbackList<String?> = object : CallbackList<String?>() {
        override fun onAddElement(s: String?) {
            onStdout(s ?: "")
        }
    }
    val stderrCallback: CallbackList<String?> = object : CallbackList<String?>() {
        override fun onAddElement(s: String?) {
            onStderr(s ?: "")
        }
    }

    val result = Shell.getShell().newJob().add(cmd).to(stdoutCallback, stderrCallback).exec()
    lkmFile?.delete()
    bootFile.delete()
    return FlashResult(result, false)
}

suspend fun probeRemoteBootPartitions(url: String): ProbeResult = withContext(Dispatchers.IO) {
    Log.d(TAG, "probe start: $url")
    val channel = DataSourceChannel(newDownloadClient(), url)
    Log.d(TAG, "probe connected, size=${channel.size()}")
    val magic = readMagic(channel)
    Log.d(TAG, "probe magic: $magic")
    // Only list the partitions here; the KMI is extracted later when the
    // payload is downloaded for patching.
    val result = if (magic == "CrAU") {
        ExtractImage.probePayload(channel, withKmi = false)
    } else {
        ExtractImage.probe(channel, withKmi = false)
    }
    Log.d(TAG, "probe partitions: ${result.partitions}")
    result
}

private fun newDownloadClient(): OkHttpClient {
    return OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()
}

private fun readMagic(channel: DataSourceChannel): String {
    val buffer = ByteBuffer.allocate(4)
    channel.read(buffer)
    channel.position(0)
    return String(buffer.array(), StandardCharsets.ISO_8859_1)
}

fun reboot(reason: String = "") {
    if (reason == "soft_reboot") {
        execKsud("soft-reboot", true, true)
        return
    }
    val shell = getRootShell()
    if (reason == "recovery") {
        // KEYCODE_POWER = 26, hide incorrect "Factory data reset" message
        ShellUtils.fastCmd(shell, "/system/bin/input keyevent 26")
    }
    ShellUtils.fastCmd(shell, "/system/bin/svc power reboot $reason || /system/bin/reboot $reason")
}

/**
 * Cached root state. [rootAvailable] is called from composition (through
 * `Natives.isFullFeatured()`), so it must never spawn a shell: the first `su` of the process can
 * block on the grant prompt. The cache is filled by [queryRootAvailable] from an IO thread.
 */
@Volatile
private var cachedRootAvailable: Boolean = false

/** True once [queryRootAvailable] has actually asked the shell, i.e. the cache is meaningful. */
@Volatile
private var rootStateProbed: Boolean = false

fun rootAvailable(): Boolean = cachedRootAvailable

/** Whether [rootAvailable] has been filled yet (false on a cold start until the warm-up runs). */
fun isRootStateProbed(): Boolean = rootStateProbed

/**
 * Reads the real root state and refreshes the cache. The first call spawns a root shell and can
 * block on the `su` prompt, so this must **not** run on the main thread.
 */
fun queryRootAvailable(): Boolean {
    val root = runCatching { getRootShell().isRoot }
        .onFailure { Log.e(TAG, "failed to query root state", it) }
        .getOrDefault(false)
    cachedRootAvailable = root
    rootStateProbed = true
    return root
}

suspend fun getCurrentKmi(): String = withContext(Dispatchers.IO) {
    val shell = getRootShell()
    val cmd = "boot-info current-kmi"
    ShellUtils.fastCmd(shell, "${getKsuDaemonPath()} $cmd")
}

/**
 * 与 `.github/workflows/build-lkm.yml` 的 matrix 保持一致的兜底清单。
 *
 * 正常情况下 ksud 会用 `boot-info supported-kmis` 自报内置了哪些 KMI。
 * 但这条命令要经过 root shell：设备还没 root、su 授权超时、或者某次构建
 * 漏打包 ko 时都可能返回空。此时弹窗如果跟着空，用户就完全没法继续，
 * 所以这里必须有一份不依赖运行时的清单兜底。
 */
val BUNDLED_KMIS: List<String> = listOf(
    "android12-5.10",
    "android13-5.10",
    "android13-5.15",
    "android14-5.15",
    "android14-6.1",
    "android15-6.6",
    "android16-6.12",
    "android17-6.18",
)

/** `android14-6.1` → `"014.006.001"`，用于把 KMI 按版本排好，而不是字典序。 */
private fun kmiSortKey(kmi: String): String {
    val rest = kmi.removePrefix("android")
    val sdk = rest.substringBefore('-').toIntOrNull() ?: 0
    val kernel = rest.substringAfter('-', "")
    val major = kernel.substringBefore('.').toIntOrNull() ?: 0
    val minor = kernel.substringAfter('.', "").toIntOrNull() ?: 0
    return "%03d.%03d.%03d".format(sdk, major, minor)
}

private val KMI_PATTERN = Regex("^android\\d+-\\d+\\.\\d+$")

suspend fun getSupportedKmis(): List<String> = withContext(Dispatchers.IO) {
    val reported = runCatching {
        val shell = getRootShell()
        val cmd = "boot-info supported-kmis"
        shell.newJob().add("${getKsuDaemonPath()} $cmd").to(ArrayList(), null).exec().out
            .map { it.trim() }
            .filter { KMI_PATTERN.matches(it) }
            .distinct()
    }.getOrDefault(emptyList())

    (if (reported.isEmpty()) BUNDLED_KMIS else reported).sortedBy { kmiSortKey(it) }
}

/**
 * `null` means the partition scheme could not be determined (no root shell, ksud missing, empty
 * output). Callers must treat that as "unknown" and refuse to flash: `"".toBoolean()` is false,
 * which silently classified every A/B device as non-A/B and could write the wrong slot.
 */
suspend fun isAbDevice(): Boolean? = withContext(Dispatchers.IO) {
    val shell = getRootShell()
    if (!shell.isRoot) return@withContext null
    val cmd = "boot-info is-ab-device"
    val raw = runCatching { ShellUtils.fastCmd(shell, "${getKsuDaemonPath()} $cmd") }
        .onFailure { Log.w(TAG, "is-ab-device failed", it) }
        .getOrNull()
        ?.trim()
        .orEmpty()
    when {
        raw.isEmpty() -> null
        raw.equals("true", ignoreCase = true) -> true
        raw.equals("false", ignoreCase = true) -> false
        else -> {
            Log.w(TAG, "is-ab-device returned an unexpected value: $raw")
            null
        }
    }
}

/** `null` when ksud answered nothing — callers must abort instead of passing `--partition ""`. */
suspend fun getDefaultPartition(): String? = withContext(Dispatchers.IO) {
    val shell = getRootShell()
    if (shell.isRoot) {
        val cmd = "boot-info default-partition"
        runCatching { ShellUtils.fastCmd(shell, "${getKsuDaemonPath()} $cmd") }
            .onFailure { Log.w(TAG, "default-partition failed", it) }
            .getOrNull()
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    } else {
        if (!Os.uname().release.contains("android12-")) "init_boot" else "boot"
    }
}

/** `null` when ksud answered nothing — callers must abort instead of flashing an empty slot. */
suspend fun getSlotSuffix(ota: Boolean): String? = withContext(Dispatchers.IO) {
    val shell = getRootShell()
    val cmd = if (ota) {
        "boot-info slot-suffix --ota"
    } else {
        "boot-info slot-suffix"
    }
    runCatching { ShellUtils.fastCmd(shell, "${getKsuDaemonPath()} $cmd") }
        .onFailure { Log.w(TAG, "slot-suffix failed", it) }
        .getOrNull()
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
}

suspend fun getAvailablePartitions(): List<String> = withContext(Dispatchers.IO) {
    val shell = getRootShell()
    val cmd = "boot-info available-partitions"
    val out = shell.newJob().add("${getKsuDaemonPath()} $cmd").to(ArrayList(), null).exec().out
    out.filter { it.isNotBlank() }.map { it.trim() }
}

fun hasMagisk(): Boolean {
    val shell = getRootShell(true)
    val result = shell.newJob().add("which magisk").exec()
    Log.i(TAG, "has magisk: ${result.isSuccess}")
    return result.isSuccess
}

fun isSepolicyValid(rules: String?): Boolean {
    if (rules == null) {
        return true
    }
    val shell = getRootShell()
    val result =
        shell.newJob().add("${getKsuDaemonPath()} sepolicy check ${rules.shellQuote()}").to(ArrayList(), null)
            .exec()
    return result.isSuccess
}

fun getSepolicy(pkg: String): String {
    val shell = getRootShell()
    val result =
        shell.newJob().add("${getKsuDaemonPath()} profile get-sepolicy ${pkg.shellQuote()}").to(ArrayList(), null)
            .exec()
    Log.i(TAG, "code: ${result.code}, out: ${result.out}, err: ${result.err}")
    return result.out.joinToString("\n")
}

fun setSepolicy(pkg: String, rules: String): Boolean {
    val shell = getRootShell()
    val result = shell.newJob().add("${getKsuDaemonPath()} profile set-sepolicy ${pkg.shellQuote()} ${rules.shellQuote()}")
        .to(ArrayList(), null).exec()
    Log.i(TAG, "set sepolicy result: ${result.code}")
    return result.isSuccess
}

fun listAppProfileTemplates(): List<String> {
    val shell = getRootShell()
    return shell.newJob().add("${getKsuDaemonPath()} profile list-templates").to(ArrayList(), null)
        .exec().out
}

fun getAppProfileTemplate(id: String): String {
    val shell = getRootShell()
    return shell.newJob().add("${getKsuDaemonPath()} profile get-template ${id.shellQuote()}")
        .to(ArrayList(), null).exec().out.joinToString("\n")
}

fun setAppProfileTemplate(id: String, template: String): Boolean {
    val shell = getRootShell()
    val cmd = """${getKsuDaemonPath()} profile set-template ${id.shellQuote()} ${template.shellQuote()}"""
    return shell.newJob().add(cmd)
        .to(ArrayList(), null).exec().isSuccess
}

fun deleteAppProfileTemplate(id: String): Boolean {
    val shell = getRootShell()
    return shell.newJob().add("${getKsuDaemonPath()} profile delete-template ${id.shellQuote()}")
        .to(ArrayList(), null).exec().isSuccess
}

fun forceStopApp(packageName: String, userId: Int? = null) {
    val shell = getRootShell()
    val userArg = userId?.let { " --user $it" } ?: ""
    val result = shell.newJob().add("am force-stop$userArg $packageName").exec()
    Log.i(TAG, "force stop $packageName result: $result")
}

fun launchApp(packageName: String, userId: Int? = null) {
    val shell = getRootShell()
    val userArg = userId?.let { " --user $it" } ?: ""
    val result =
        shell.newJob()
            .add("cmd package resolve-activity --brief$userArg $packageName | tail -n 1 | xargs cmd activity start-activity$userArg -n")
            .exec()
    Log.i(TAG, "launch $packageName result: $result")
}

fun restartApp(packageName: String, userId: Int? = null) {
    forceStopApp(packageName, userId)
    launchApp(packageName, userId)
}

// ---------------------------------------------------------------------------
// Dynamic managers
// ---------------------------------------------------------------------------

data class DynamicManagerEntry(
    val packageName: String,
    val certSize: Int,
    val hash: String,
    val uid: Int,
)

data class DynamicManagerState(
    val enabled: Boolean,
    val entries: List<DynamicManagerEntry>,
)

data class DynamicManagerSignature(val certSize: Int, val hash: String)

private suspend fun runDynamicManagerCommand(vararg args: String): String =
    withContext(Dispatchers.IO) {
        val quoted = args.joinToString(" ") { it.shellQuote() }
        execKsudForResult("manager $quoted").getOrThrow()
    }

suspend fun getDynamicManagers(): DynamicManagerState {
    val lines = runDynamicManagerCommand("list").lines()
    val enabled = lines.firstOrNull { it.startsWith("enabled:") }
        ?.substringAfter(':')?.trim()?.toBooleanStrictOrNull() ?: false
    val entries = lines.drop(1).filter { it.isNotBlank() }.mapNotNull { line ->
        val fields = line.split('\t')
        if (fields.size < 4) return@mapNotNull null
        DynamicManagerEntry(
            packageName = fields[0],
            certSize = fields[1].toIntOrNull() ?: return@mapNotNull null,
            hash = fields[2],
            uid = fields[3].toIntOrNull() ?: return@mapNotNull null,
        )
    }
    return DynamicManagerState(enabled, entries)
}

suspend fun setDynamicManagersEnabled(enabled: Boolean) {
    runDynamicManagerCommand("set-enabled", enabled.toString())
}

suspend fun removeDynamicManager(packageName: String) {
    runDynamicManagerCommand("remove", packageName)
}

suspend fun getDynamicManagerSignature(apkPath: String): DynamicManagerSignature {
    val output = withContext(Dispatchers.IO) {
        execKsudForResult("debug get-sign ${apkPath.shellQuote()}").getOrThrow()
    }
    val size = Regex("size:\\s*(0x[0-9a-fA-F]+|[0-9]+)").find(output)?.groupValues?.get(1)
        ?: error("Could not parse signature size")
    val certSize = if (size.startsWith("0x")) size.substring(2).toLong(16).toInt() else size.toInt()
    val hash = Regex("hash:\\s*([0-9a-fA-F]{64})").find(output)?.groupValues?.get(1)
        ?: error("Could not parse signature hash")
    return DynamicManagerSignature(certSize, hash)
}

suspend fun addDynamicManager(packageName: String, signature: DynamicManagerSignature) {
    runDynamicManagerCommand(
        "add",
        packageName,
        signature.certSize.toString(),
        signature.hash,
    )
}
