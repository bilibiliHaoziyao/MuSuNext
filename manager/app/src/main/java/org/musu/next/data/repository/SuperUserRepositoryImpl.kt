package org.musu.next.data.repository

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import com.topjohnwu.superuser.Shell
import com.topjohnwu.superuser.ipc.RootService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.musu.next.IKsuInterface
import org.musu.next.Natives
import org.musu.next.data.model.AppInfo
import org.musu.next.data.model.WEBVIEW_ZYGOTE_PROFILE_KEY
import org.musu.next.data.model.WEBVIEW_ZYGOTE_UID
import org.musu.next.ksuApp
import org.musu.next.ui.KsuService
import org.musu.next.ui.util.KsuCli
import org.musu.next.ui.util.ensureShell
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class SuperUserRepositoryImpl : SuperUserRepository {

    companion object {
        private const val TAG = "SuperUserRepository"

        /** The binder handshake is local IPC; anything slower than this is a broken service. */
        private const val CONNECT_TIMEOUT_MS = 8_000L
    }

    override suspend fun getAppList(): Result<Pair<List<AppInfo>, List<Int>>> = withContext(Dispatchers.IO) {
        runCatching {
            if (!KsuCli.SHELL.isRoot) {
                return@withContext Result.failure(
                    IllegalStateException("Root access is required")
                )
            }

            val result = connectKsuService {
                Log.w(TAG, "KsuService disconnected")
            }

            var currentBinder = result.first
            var currentConnection = result.second

            try {
                suspend fun reconnect(): IKsuInterface {
                    withContext(Dispatchers.Main) {
                        RootService.unbind(currentConnection)
                    }
                    val retry = connectKsuService { Log.w(TAG, "KsuService disconnected") }
                    currentBinder = retry.first
                    currentConnection = retry.second
                    return IKsuInterface.Stub.asInterface(currentBinder)
                }

                val pm = ksuApp.packageManager
                val start = SystemClock.elapsedRealtime()

                var iface = IKsuInterface.Stub.asInterface(currentBinder)
                val idsArray = try {
                    iface.userIds
                } catch (_: Exception) {
                    iface = reconnect()
                    iface.userIds
                }

                val slice = try {
                    iface.getPackages(0)
                } catch (_: Exception) {
                    iface = reconnect()
                    iface.getPackages(0)
                }

                val packages = slice.list
                val newApps = packages.filter {
                    val ai = it.applicationInfo ?: return@filter false
                    ai.uid != WEBVIEW_ZYGOTE_UID &&
                            (ai.flags and ApplicationInfo.FLAG_HAS_CODE) != 0
                }.map {
                    val appInfo = it.applicationInfo!!
                    val profile = Natives.getAppProfile(it.packageName, appInfo.uid)
                    AppInfo(
                        label = appInfo.loadLabel(pm).toString(),
                        packageInfo = it,
                        profile = profile,
                    )
                }.toMutableList()

                // WebView Zygote is a single system UID, not a per-user package. Reuse the system icon.
                val systemInfo = ApplicationInfo(pm.getApplicationInfo("android", 0)).apply {
                    uid = WEBVIEW_ZYGOTE_UID
                }
                val placeholder = PackageInfo().apply {
                    packageName = ""
                    applicationInfo = systemInfo
                }
                newApps += AppInfo(
                    label = "WebView Zygote",
                    packageInfo = placeholder,
                    profile = Natives.getAppProfile(WEBVIEW_ZYGOTE_PROFILE_KEY, WEBVIEW_ZYGOTE_UID),
                    profileKey = WEBVIEW_ZYGOTE_PROFILE_KEY,
                    special = true,
                )

                Log.i(TAG, "load cost: ${SystemClock.elapsedRealtime() - start}")
                Pair(newApps, idsArray.toList())
            } finally {
                withContext(Dispatchers.Main) {
                    RootService.unbind(currentConnection)
                }
            }
        }
    }

    override suspend fun refreshProfiles(currentApps: List<AppInfo>): Result<List<AppInfo>> = withContext(Dispatchers.IO) {
        runCatching {
            if (currentApps.isEmpty()) return@runCatching emptyList()

            currentApps.map {
                val profile = Natives.getAppProfile(it.profileKey, it.uid)
                it.copy(profile = profile)
            }
        }
    }

    private suspend fun connectKsuService(
        onDisconnect: () -> Unit = {}
    ): Pair<IBinder, ServiceConnection> {
        // Resolve (and on first use build) the shell on IO: `su` can block for as long as the
        // grant prompt is on screen, while the bind itself has to happen on the main thread.
        val shell = ensureShell()
        return withContext(Dispatchers.Main) {
            // A service that never reports back used to suspend this coroutine forever. That kept
            // SuperUserViewModel inside its refresh mutex, so `isRefreshing` stayed true and both
            // the superuser page and MainActivity's `uiState.first { it.hasLoaded }` hung with it.
            val connected = withTimeoutOrNull(CONNECT_TIMEOUT_MS) {
                suspendCancellableCoroutine<Pair<IBinder, ServiceConnection>> { cont ->
                    val connection = object : ServiceConnection {
                        override fun onServiceDisconnected(name: ComponentName?) {
                            onDisconnect()
                        }

                        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                            if (!cont.isActive) {
                                return
                            }
                            if (binder == null) {
                                // `binder` is nullable by contract. Casting it threw an NPE
                                // inside a framework callback, i.e. a crash with no recovery.
                                cont.resumeWithException(
                                    IllegalStateException("KsuService connected without a binder")
                                )
                            } else {
                                cont.resume(binder to this)
                            }
                        }
                    }

                    cont.invokeOnCancellation {
                        if (Looper.myLooper() == Looper.getMainLooper()) {
                            RootService.unbind(connection)
                        } else {
                            Handler(Looper.getMainLooper()).post {
                                RootService.unbind(connection)
                            }
                        }
                    }

                    val intent = Intent(ksuApp, KsuService::class.java)

                    val task = RootService.bindOrTask(
                        intent,
                        Shell.EXECUTOR,
                        connection,
                    )
                    task?.let { shell.execTask(it) }
                }
            }

            connected ?: throw IllegalStateException(
                "Timed out after ${CONNECT_TIMEOUT_MS}ms connecting to KsuService"
            )
        }
    }
}
