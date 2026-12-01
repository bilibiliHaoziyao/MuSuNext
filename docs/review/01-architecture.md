# MuSu Next 管理器 — 架构与逻辑层代码审查（01）

- 审查人：高见远（首席架构师）
- 审查范围：`manager/app/src/main/java/org/musu/next`（384 个 kt / 68,818 行）
- 审查日期：见文件 mtime
- 编译状态：已知 `compileReleaseKotlin` BUILD SUCCESSFUL，本报告只讨论运行时与结构问题

---

## 0. 方法与边界

### 0.1 审查方式

不是逐行读 6.9 万行，而是按「风险密度」抽样：

1. 以 `grep` 定位所有 `Natives.` 外部调用（136 处）、`viewModelScope.launch`（39 处）、`!!`（14 处）、`GlobalScope`（0 处）、裸 `Thread`（0 处）、`CoroutineScope(`（39 处）的分布，再精读高风险文件。
2. 从 Kotlin 侧反查 C++ 侧：读 `app/src/main/cpp/{jni.cc,ksu.cc,ksu.h}` 共 877 行，确认每个 `external` 函数在「未安装 KernelSU」时的真实返回值。**只读 Kotlin 侧无法判断未安装态是否崩溃，必须读 JNI。**
3. 对四套 UI 变体做量化重复度比对（去 import / 去缩进后取交集行数）。
4. 用「分层 import 方向」检查分层倒置。

### 0.2 三条需要修正的前提（重要）

任务书给的三条线索，有两条在半数程度上不成立。审查不采信未核实的结论，先把这几条钉正，否则后面的定级会整体偏。

**修正 1：「未安装时 JNI 符号不存在，可能抛 UnsatisfiedLinkError」——不成立。**

`libkernelsu.so` 是**随 APK 一起编译打包**的，不是由内核提供的：

- `Natives.kt:34-36` → `System.loadLibrary("kernelsu")`
- 库源码在 `app/src/main/cpp/`（`jni.cc` 423 行 + `ksu.cc` 242 行），经 CMake 编入 APK

未安装 KernelSU 时，Android 内核不响应 `prctl(0xDEADBEEF)`，`ksuctl()` 拿不到 `[ksu_driver]` 的 fd，`ioctl(-1, ...)` 直接返回 `-1`（`ksu.cc:69-76`）。**所有 native 函数退化为返回 `false` / `0` / 一个默认 Profile 对象，不抛异常。** `isManager()` 也不会误判：`legacy_get_info()` 的 `version` 初始化为 `-1`，prctl 失败时不写入，`-1 > 0` 为假（`ksu.h:58-63`、`ksu.cc:136-142`）。

结论：**未安装态不会因为 JNI 抛 `UnsatisfiedLinkError` 崩溃。** 真实风险不是崩溃，是「native 静默返回 0/false，UI 把它当成真实值展示」——这是体验撕裂，不是崩溃。这个区别决定了本次发版的处置方式完全不同。

**修正 2：「SuperUserViewModel 的 4 处 Natives 调用 0 兜底 → 未安装时 loadAppList 抛 UnsatisfiedLinkError」——不成立。**

`loadAppList()` 的实际链路是 `SuperUserRepositoryImpl.getAppList()`，整个函数体包在 `runCatching { }` 里（`SuperUserRepositoryImpl.kt:35`），并且**第一行就做了 root 前置判断**：

```
SuperUserRepositoryImpl.kt:36-40
if (!KsuCli.SHELL.isRoot) return@withContext Result.failure(IllegalStateException("Root access is required"))
```

所以未安装时它走的是「返回失败 Result」而不是抛异常，`fetchAppList` 的 `onFailure` 会接住（`SuperUserViewModel.kt:376-384`）。**这条路径不会崩。**

**修正 3：「BuiltinViewModel / SnapshotViewModel / SettingsViewModel 0 兜底」——前两个不成立。**

`BuiltinViewModel.kt:37-43`、`SnapshotViewModel.kt:26-33` 用的是 `Result.fold(onSuccess, onFailure)`，仓储层返回 `Result`，失败会写进 `errorMessage` / `loadFailed` 并被 UI 渲染。**这两个 ViewModel 的兜底是合格的**，不需要 try/catch。真正的兜底缺口在别处（见 P1-04、P1-05）。

### 0.3 仍然成立、且比任务书预判更严重的部分

- `SettingsViewModel` 的写操作确实没有任何失败反馈，而且有一条**无条件更新 UI 状态**（P0-03）。
- 巨型文件确实存在，且四套变体占 `ui/screen` 全部代码的 **85%**（见 §5）。
- 未安装态的滑动放开后，**页面级门控组件 `KsuIsValid` 存在但几乎没用**（19 个页面里只有 Settings 用了），这是本次发版的最大结构性缺口（见 §4）。

---

## 1. P0 — 崩溃 / 功能坏（4 条 + 1 条潜在）

### P0-01 冷启动在主线程创建 root shell，已安装设备可能 ANR

**证据链**

```
HomeScreen.kt:27          val viewModel = viewModel<HomeViewModel>()   // 组合期，主线程
  → HomeViewModel.kt:36   MutableStateFlow(buildState())              // 构造期内同步执行
  → HomeViewModel.kt:85   val isRootAvailable = rootAvailable()
  → KsuCli.kt:611-613     fun rootAvailable() = getRootShell().isRoot
  → KsuCli.kt:57-58       val SHELL = createRootShell()               // object 初始化，立即执行两次
  → KsuCli.kt:86-108      builder.build(...)                          // 同步阻塞直到 shell 就绪
```

`object KsuCli` 的 `SHELL` 与 `GLOBAL_MNT_SHELL` 是**类初始化期**赋值的非 lazy 字段，首次触碰 `KsuCli` 就会同步 spawn 两个 shell 进程并等待就绪。首个触碰点有两处，都在主线程：

- `MainActivity.kt:339` `val isFullFeatured = Natives.isFullFeatured()` → `Natives.kt:130` `rootAvailable()`，这一行写在 **Compose 函数体里**，不包 `remember`；
- `HomeViewModel` 构造期（`HomeScreen.kt:27`）。

**为什么归 P0**：`createRootShell` 的第一选择是 `builder.build(ksudPath, "debug", "su")`（`KsuCli.kt:91`）。KernelSU 已安装但**尚未授权本管理器**时，`su` 会弹授权框并等待用户点击，libsu 的 `build()` 在此期间阻塞调用线程。主线程阻塞 = ANR。设备越"正常"（root 可用）越容易触发，未安装设备反而因为三次快速失败而很快返回。

**修复方向**：把 `SHELL` / `GLOBAL_MNT_SHELL` 改成 `by lazy`（或显式 `suspend fun ensureShell()`），`rootAvailable()` 改为读一个在 IO 线程预热好的缓存布尔值；`MainScreen` 里的 `Natives.isFullFeatured()` 改成 `remember { Natives.isFullFeatured() }` 或由 `MainActivityViewModel` 在 `viewModelScope` 里算好再下发。不要在 Compose 函数体里直接调会碰 JNI + 进程的同步函数。

**顺带**：`MainActivity.kt:339` 这一行在每次重组时都会重新执行 JNI 调用，属于 Compose 纯度违规，即使 shell 已就绪也仍在主线程做 native 调用。

---

### P0-02 未安装态：五个主页面无门控，模块页把「读不到」显示成「没有」

**证据链**

```
MainActivity.kt:346   val userScrollEnabled = true        // 0.0.14 放开滑动
MainActivity.kt:460-466  0..4 五页无条件可组合
ModuleViewModel.kt:249-251
    repo.getModules().getOrElse {
        Log.e(TAG, "fetchModuleList: ", it)
        emptyList()                                        // ← 异常被吞成空列表
    }
```

`ModuleUiState` 里没有任何 `error` 字段承载这次失败（对比 `SuperUserUiState` 有 `error`，见 `SuperUserViewModel.kt:381`），所以 UI 拿到的是 `modules = emptyList()`，渲染出的就是「暂无模块」。

**为什么归 P0**：这不是「少了提示」，是**功能坏**。区分不了三种状态：真没装模块 / 没权限读 / ksud 不存在。用户在有 KernelSU 但 ksud 异常的设备上打开模块页，会看到自己所有模块"消失"，可能直接去重刷系统。在未安装设备上滑到模块页，看到的是一个空页面，没有任何"未安装 KernelSU"的解释。

同一缺陷波及：Safety 页（`SafetyPager`）、SuperUser 页（有 `error` 但展示的是未翻译的英文 `"Root access is required"`）、Snapshot 页、Sulog 页、Builtin 页。

**修复方向**：`ModuleViewModel.kt:249` 的 `getOrElse` 不要返回 `emptyList()`，把 `Throwable` 存进 `ModuleUiState.error`（新增字段），四套变体统一渲染一个「不可用原因」态。同时按 §4 的矩阵给五个页面加统一的 `KsuIsValid` 外层门控 —— 门控组件已经写好了（`KsuValidCheck.kt:12-21`，注释明确写了"调用方应只包裹需要 root 的 section，不要包裹整页导航"），但 19 个页面里只有 Settings 与 rebootlistpopup 在用。

---

### P0-03 SELinux 隐藏开关：失败时 UI 仍然显示「已开启」

**证据**

```
SettingsViewModel.kt:326-347
fun setSelinuxHideEnabled(enabled: Boolean) {
    viewModelScope.launch(Dispatchers.IO) {
        val status = repo.setSelinuxHideEnabled(enabled)
        repo.execKsudFeatureSave()
        _uiState.update { it.copy(isSelinuxHideEnabled = enabled) }   // ← :330 无条件写入
        when (status) {
            0 -> {}
            -OsConstants.EAGAIN -> { Toast 提示需重启 }
            else -> { Toast 提示失败 }
        }
    }
}
```

三个问题叠在一起：

1. `:330` 在 `status != 0`（写入失败）时**依然**把 state 改成 `enabled`，UI 立刻显示开关已开；
2. 失败只弹一个 Toast，页面上的开关不会回滚，用户离开再回来（`refresh()` 重新读真实值）才会跳回去 —— 典型的状态撕裂；
3. `repo.execKsudFeatureSave()` 在 `status != 0` 时也被执行，把**未生效的配置持久化**了。

**为什么归 P0**：这是安全类开关（SELinux 隐藏），用户以为已经隐藏、实际没隐藏，属于"谎报安全状态"。且与旁边 6 个开关的处理方式不一致（它们是 `if (repo.setX()) { update }`，至少不会撒谎），属于复制粘贴时漏了 `if`。

**修复方向**：改成 `if (status == 0 || status == -EAGAIN) { update }`，`execKsudFeatureSave()` 仅在成功分支执行；失败分支保留原值并给出明确失败原因。

---

### P0-04 `installBoot` 读取失败时生成 0 字节 boot 镜像并继续刷机

**证据**

```
KsuCli.kt:415-424
val bootFile = bootUri?.let { uri ->
    with(resolver.openInputStream(uri)) {          // ← 可能返回 null
        val bootFile = File(ksuApp.cacheDir, "boot.img")
        bootFile.outputStream().use { output ->
            this?.copyTo(output)                    // ← null 时静默跳过，留下空文件
        }
        bootFile
    }
}
...
KsuCli.kt:428-433
cmd += if (bootFile == null) { " -f" } else { " -b ${bootFile.absolutePath}" }
```

`openInputStream` 返回 null（URI 权限被回收、provider 异常）时，`this?.copyTo` 静默跳过，`bootFile` 仍是一个**存在的 0 字节文件**。于是 `bootFile != null`，走 `-b` 分支，把一个空文件当作 boot 镜像交给 `ksud boot-patch`。

**为什么归 P0**：这是刷机主路径。下游 ksud 大概率会校验失败并报错，但"把空文件当 boot 镜像送进刷机流程"这件事本身不可接受 —— 一旦 ksud 的校验存在缺口，后果是设备变砖。同一函数还有两个次要问题：

- `KsuCli.kt:460-461` `bootFile?.delete()` / `lkmFile?.delete()` **不在 finally 里**，`flashWithIO` 抛异常时缓存目录会残留几百 MB 的 boot 镜像；
- 异常没有任何接住的地方。调用链 `FlashUtils.kt:174-207` 的 `withContext(Dispatchers.IO) { flashIt(...) }` **没有 try/catch**，`openInputStream` 的 `FileNotFoundException` 会一路穿过 `LaunchedEffect` → 未捕获协程异常 → **进程崩溃**（不是"卡在页面上"，比卡住更糟）。另一条路径是协程被取消（`LaunchedEffect(enabled)` 在 `enabled` 变化时重启，会 cancel 前一次）：shell 命令本身不可取消，`onFlashingStatusChange` 永远不会被调用，`flashingStatus` 停在 `FLASHING`，而 `FlashScreen.kt:50` `backEnabled = flashingStatus != FlashingStatus.FLASHING` 意味着**返回键被永久禁用**。

**修复方向**：`openInputStream(uri) ?: return FlashResult(-1, "无法读取所选镜像文件", false)`；把两个 `delete()` 移入 `finally`；`installBoot` 整体包 `runCatching`，异常统一转 `FlashResult`。

---

### P0-05（潜在）`getAppProfile` 的参数声明为 nullable，JNI 侧无空检查会直接崩

**证据**

```
Natives.kt:66      external fun getAppProfile(key: String?, uid: Int): Profile
                   //                       ^^^^^^^ Kotlin 层允许传 null
jni.cc:144-146     if (env->GetStringLength(pkg) > KSU_MAX_PACKAGE_NAME) { return nullptr; }
                   //   ^^^ pkg 为 null 时 GetStringLength 触发 JNI fatal，进程直接死，try/catch 拦不住
```

这是一条**契约层面的洞**：Kotlin 签名主动允许 `null`，C++ 侧不做判空。当前 3 个调用点（`SuperUserRepositoryImpl.kt:85,104,124`、`AppProfileScreen.kt:63`）传的都是非空值，所以现在不会触发。但只要后续有人顺着签名传了 `null`（`AppInfo.profileKey` 是可被构造的），就是不可捕获的 native 崩溃，崩溃栈里看不到 Kotlin 行号。

顺带纠正一处签名谎报：`Natives.kt:66` 声明返回非空 `Profile`，而 `jni.cc:145` 确实会 `return nullptr`（包名超长时）。Kotlin 以为非空 → 调用方不会写判空 → 真触发时是 NPE。这条与上面的参数问题是一对，应当一起改。

**修复方向**：Kotlin 侧把参数改为 `key: String`、返回值改为 `Profile?`；或在 JNI 入口加 `if (!pkg) return nullptr;` 并把 Kotlin 返回类型改 `Profile?`，调用点补 `?:` 兜底。两处必须同时改，只改一边等于没改。

---

## 2. P1 — 逻辑缺陷（11 条）

### P1-01 root shell 三级回退到非 root `sh`，全部调用方都不检查 `isRoot` → 静默降权

```
KsuCli.kt:86-108
fun createRootShell(globalMnt: Boolean = false): Shell {
    return try {
        builder.build(getKsuDaemonPath(), "debug", "su")   // ① ksud
    } catch (e: Throwable) {
        try { builder.build("su") }                        // ② 系统 su
        catch (e: Throwable) { builder.build("sh") }       // ③ 普通 sh，app uid
    }
}
```

第 ③ 级回退拿到的 shell 是**应用自身权限**，但下游没有任何一处校验：

- `execKsud()` / `execKsudForResult()`（`KsuCli.kt:110-145`）只把 `result.isSuccess` 当结果。`sh` 执行 `ksud module list` 会因 `Permission denied` 非零退出，`isSuccess == false`，被当成"命令失败"——这一层还算能看出来；
- 真正危险的是**把失败当空数据**的那一类：`listModules()`（`:174-180`）返回 `out.joinToString("\n").ifBlank { "[]" }` —— 命令失败、输出为空，于是返回 `"[]"`，`ModuleRepository` 解析出**零个模块**，用户看到"没有模块"；
- `runOneshotScript()`（`:330-350`）返回 exit code，脚本以 app 身份运行失败，UI 只能看到一个非零码，无法区分"脚本逻辑失败"和"没有 root"。

**一句话**：回退机制是为了"尽量能用"，但回退后**没有任何标记**告诉上层"现在是降权状态"。这是未安装态一切"假状态"的总源头。

**修复方向**：`KsuCli` 增加一个 `enum ShellTier { KSUD, SU, NONE }`，`createRootShell` 返回 `(Shell, ShellTier)`，把 tier 存进单例；所有读操作在 `tier == NONE` 时直接返回 `Result.failure`，而不是返回空集合。这一条改完，§4 矩阵里大半问题会自动消失。

---

### P1-02 root 命令全程无超时 + 协程无兜底 → 唯一出路是把 `isRefreshing` 卡死

全项目 39 处 `viewModelScope.launch`，只有 3 处带 `runCatching`/`try`；给 root 操作设了超时的只有两处（`BuiltinViewModel.kt:53` `withTimeoutOrNull(3s)`、`ModuleViewModel.kt:329` `withTimeoutOrNull(5s)`）。

`ShellUtils.fastCmd` / `job.exec()` **没有超时参数**。`su` 弹授权框而用户不点、或 ksud 卡住时，调用线程会一直阻塞。最致命的是它发生在持锁区间内：

```
SuperUserRepositoryImpl.kt:130-166
private suspend inline fun connectKsuService(...) = withContext(Dispatchers.Main) {
    suspendCancellableCoroutine { cont ->
        ...
        val task = RootService.bindOrTask(intent, Shell.EXECUTOR, connection)
        task?.let { shell.execTask(it) }        // ← 没有 else 分支
    }
}
```

`bindOrTask` 返回类型是 `Shell.Task?`，**libsu 自己的 `bind()` 实现里就有 `ifnull → return` 的判空**（`RootService.bind` 字节码 offset 14-15），说明 null 是 libsu 认可的合法返回值。而这里 `task` 为 null 时**既不 `resume` 也不 `resumeWithException`**，`suspendCancellableCoroutine` 永久挂起。

挂起位置的后果是连锁的：`fetchAppList` 在 `refreshMutex.withLock { }` 内部（`SuperUserViewModel.kt:363`），mutex 永不释放 → 后续每次刷新都排队等这把锁 → `SuperUserUiState.isRefreshing` 永远为 `true` → **SuperUser 页永久 loading，只能杀进程**。

触发条件窄（`SHELL.isRoot == true` 但 `RootService` 判定 root 不可用，或绑定中断），但一旦触发就是不可自愈的死状态，符合 P0 里"状态死锁"的定义，只是概率低于前四条，故列 P1 首位。

**修复方向**：`connectKsuService` 加 `withTimeoutOrNull(5_000)`，`task == null` 时 `cont.resumeWithException(IllegalStateException("RootService unavailable"))`；`fetchAppList` 的 `withLock` 整体套 `try/finally` 确保 `isRefreshing = false` 一定执行。

---

### P1-03 `Application.onCreate` 在冷启动做主线程重活，且未安装态也照跑

```
MuSuNextApplication.kt:54-55
val superUserViewModel = ViewModelProvider(this)[SuperUserViewModel::class.java]
superUserViewModel.loadAppList()
```

这行在 `Application.onCreate`（主线程）执行，效果是每次冷启动都：

1. 触发 `KsuCli` 类初始化 → **三次进程 spawn**（ksud → su → sh，`KsuCli.kt:89-107`），未安装设备上三次全失败；
2. `RootService.bindOrTask` 拉一个进程间 Service；
3. 遍历 PackageManager 全部已安装应用，并对**每一个**调 `Natives.getAppProfile()`（`SuperUserRepositoryImpl.kt:85`）。

未安装 KernelSU 时，这一切的产出是 `Result.failure`，然后被丢弃 —— 纯浪费。同时 `MainActivity` 里 `:353` 又建了**第二个** `SuperUserViewModel` 实例，两个实例共享 `companion` 里的静态缓存（`SuperUserViewModel.kt:93-98`），互相覆盖。

顺带一条**潜在崩溃**：`MuSuNextApplication.kt:44-46` 在用户未解锁时 `return`，跳过了 `okhttpClient` 的初始化（`:65`）。`okhttpClient` 是 `lateinit`，若此时有任何路径访问 `ksuApp.okhttpClient`，抛 `UninitializedPropertyAccessException`。正常启动顺序下 Launcher 不会在解锁前拉 Activity，但在 direct-boot 场景（开机自启、`BOOT_COMPLETED` 拉起）需要验证。**标注：需运行验证。**

**修复方向**：把这段移到 `MainActivity` 首次 `RESUMED` 之后的 `viewModelScope` 里，或加 `if (!Natives.isManager) return` 前置判断；`okhttpClient` 改为 `by lazy`。

---

### P1-04 设置页 6 个写操作失败时零反馈，开关点了没反应

```
SettingsViewModel.kt:290-315  setSuCompatMode       — 三个分支都是 if(...) 无 else
SettingsViewModel.kt:317-324  setKernelUmountEnabled — if(repo.set...) 无 else
SettingsViewModel.kt:359-366  setSulogEnabled        — 同上
SettingsViewModel.kt:368-375  setShellSuAdbOnlyEnabled — 同上
SettingsViewModel.kt:377-384  setAdbRootEnabled      — 同上
SettingsViewModel.kt:386-392  setDefaultUmountModules — 同上
```

写失败时：`_uiState` 不更新，UI 开关弹回原位，**没有任何 Toast / Snackbar / 文案**。用户连点三次，三次都"自己弹回去"，不知道是没权限、没装、还是 bug。

未安装态下这 6 个开关全部属于「点了完全没反应」。这是体验撕裂里最刺眼的一类 —— 因为它看起来像 UI 坏了。

**修复方向**：抽出统一 `runSettingWrite(label, block)`：失败时 `emitEffect(Toast(具体原因))`，成功才 `_uiState.update`。6 处共用，顺带消灭重复。

---

### P1-05 设置页刷新整段跑在主线程，含 6 处直接 JNI

```
SettingsViewModel.kt:38-148
fun refresh() {
    viewModelScope.launch {              // ← 默认 Main 调度器，没有 withContext(IO)
        ...
        val isSuEnabled = repo.isSuEnabled()                 // :62  → Natives.isSuEnabled()，主线程 JNI
        val isKernelUmountEnabled = repo.isKernelUmountEnabled()   // :73
        val isSelinuxHideEnabled = repo.isSelinuxHideEnabled()     // :75
        val isDefaultUmountModules = repo.isDefaultUmountModules()  // :94  → JNI + ioctl + 构造对象
        val isLkmMode = repo.isLkmMode()                     // :57
        val isLateLoadMode = Natives.isLateLoadMode          // :98
    }
}
```

`SettingsRepositoryImpl` 里这几个都是**非 suspend** 的直接 JNI 调用（`SettingsRepositoryImpl.kt:186,196,202,237,241`），所以 `viewModelScope.launch` 的 Main 调度器直接把它们放在主线程。`isDefaultUmountModules()` 最重：JNI → `KsuIOCTL_GET_APP_PROFILE` → 反射构造 `Natives.Profile` 对象。

未安装态叠加放大：`ksu.cc:69-71` 的 `if (fd < 0) fd = scan_driver_fd();` 因为 fd 永远是 -1，**每次调用都会重新遍历 `/proc/self/fd` 并 readlink 每一个 fd**。6 次 JNI = 6 次全量 fd 扫描，全在主线程。设置页由此成为最容易掉帧的页面。

**修复方向**：`refresh()` 整体 `withContext(Dispatchers.IO)`，只有最后 `_uiState.update` 回主线程；`ksu.cc` 的 fd 缓存加"扫描失败也记一个负缓存"避免每次重扫。

---

### P1-06 特性开关读取不检查命令成败，失败被当成"未启用"

```
KsuCli.kt:147-152
suspend fun getFeatureStatus(feature: String): String = withContext(Dispatchers.IO) {
    val out = shell.newJob().add("... feature check $feature").to(ArrayList(), null).exec().out
    out.firstOrNull()?.trim().orEmpty()          // ← 不看 isSuccess，失败 → ""
}

KsuCli.kt:159-165
private suspend fun readFeatureValue(args: String): Long? = withContext(Dispatchers.IO) {
    val out = shell.newJob().add("... feature get $args").to(...).exec().out   // ← 同样不看 isSuccess
    val valueLine = out.firstOrNull { it.trim().startsWith("Value:") } ?: return@withContext null
    ...
}
```

`result.isSuccess` 被丢弃。命令失败时 `getFeatureStatus` 返回 `""`，`readFeatureValue` 返回 `null`，然后在 `SettingsViewModel.kt:65-93` 被当成"非 forced、值为 0"参与判断：

```
suCompatMode = when {
    suCompatStatus == "forced" -> ...      // "" ≠ "forced"，落空
    suCompatPersistValue == 0L -> 2        // null ≠ 0L，落空
    !isSuEnabled -> 1                      // isSuEnabled=false（因为 JNI 返回 false）→ 命中 1
    else -> 0
}
```

结论：**读取全部失败时，设置页会把 su_compat 显示成"重启后失效"**，而不是"不可用"。5 个特性开关（su_compat / kernel_umount / selinux_hide / sulog / adb_root / shell_su_adb_only）都会这样被误判。

**修复方向**：`getFeatureStatus` / `readFeatureValue` 返回 `Result<String>` / `Result<Long?>`，失败与"值为空"必须可区分；`SettingsUiState` 增加 `featureUnavailable: Boolean`，UI 在不可用态禁用整组开关（而不是显示一个错误的"关闭"）。

---

### P1-07 `downloadBoot` 是唯一一处用 `Shell.getShell()` 而非 `getRootShell()` 的地方

```
KsuCli.kt:560
val result = Shell.getShell().newJob().add(cmd).to(stdoutCallback, stderrCallback).exec()
```

同文件其余 20 余处全部走 `getRootShell()` / `withNewRootShell()`。`Shell.getShell()` 会触发 libsu **自己的** root 请求通道，与 `KsuCli` 用 ksud 建立的通道并行存在。后果：

- 首次调用会在下载完成后、刷机开始前多弹一次授权（或直接失败），用户已经等了 500MB 下载，却在最后一步卡住；
- 两个 shell 的挂载命名空间不同，`boot-patch` 需要读写 `/data/adb` 时行为不可预期。

**修复方向**：改成 `getRootShell().newJob()`，与文件内其余写法一致。这是一行的改动。

---

### P1-08 模板读取失败返回空串，直接喂给 `JSONObject` → 抛 JSONException

```
KsuCli.kt:740-744
fun getAppProfileTemplate(id: String): String {
    return shell.newJob().add("... profile get-template ${id.shellQuote()}")
        .to(ArrayList(), null).exec().out.joinToString("\n")     // ← 不判 isSuccess
}
```

失败的三种表现（ksud 不存在 / id 不存在 / 无 root）全部返回 `""`。下游：

```
TemplateViewModel.kt:85
TemplateInfo.fromJSON(JSONObject(getAppProfileTemplate(id)))
```

`JSONObject("")` 抛 `JSONException`。`TemplateViewModel.kt:85` 所在函数有没有 `runCatching` 决定这是崩溃还是静默失败 —— 由于 `KsuCli` 这层已经把"失败"抹成了"空字符串"，即使下游吞掉异常，用户看到的也是"模板内容为空"，而不是"读取失败"。

**修复方向**：`getAppProfileTemplate` 返回 `Result<String>`；`TemplateInfo.fromJSON` 前判空。

---

### P1-09 `KsuIsValid` 在 Compose 函数体里直接调 JNI，每次重组都执行

```
KsuValidCheck.kt:15-16
val isManager = Natives.isManager
val ksuVersion = if (isManager) Natives.version else null
```

这是**每个页面每个 section 都会用到的门控组件**，但 `Natives.isManager` 是 `external get`（`Natives.kt:53-54`），每次读都走 JNI → `get_info()` → 未安装态还要扫 `/proc/self/fd`。写在可组合函数体里、无 `remember`，意味着**每次重组都重新调一遍**。Settings 页用了 8 处 `KsuIsValid`（`SettingsCoui.kt:108-117` 等），滚动时重组频繁。

`MainActivity.kt:339` 的 `Natives.isFullFeatured()` 是同类问题，且更重（内含 `rootAvailable()`）。

**修复方向**：把 `isManager` / `isFullFeatured` 收进一个 `object KsuCapability`，在 `Application.onCreate` 的 IO 线程算一次并缓存成 `@Volatile` 字段；Compose 侧通过 `CompositionLocal` 下发一个不可变的 `KsuCapabilitySnapshot`。

---

### P1-10 `ModuleViewModel.refreshEnvironmentState` 每次进页面都 spawn 一个全局挂载 shell

```
ModuleViewModel.kt:128-139
fun refreshEnvironmentState() {
    viewModelScope.launch {
        val magiskInstalled = withContext(Dispatchers.IO) { hasMagisk() }   // ← KsuCli.kt:699-704
        ...
    }
}
```

`hasMagisk()` 用的是 `getRootShell(true)`，即 `GLOBAL_MNT_SHELL`，每次执行 `which magisk` 都要 `Shell.Builder.build` 一个新的全局挂载命名空间 shell 并 teardown。而 `refreshEnvironmentState()` 挂在 `ModuleScreen.kt:70` 的 `LaunchedEffect(isCurrentPage)` 里，**每次切回模块页都跑一次**。

`which magisk` 完全可以在已有的 `SHELL` 上执行，不需要全局挂载。

**修复方向**：改用 `getRootShell()`（非 globalMnt），并把结果缓存（Magisk 是否安装在一次进程生命周期内不会变）。

---

### P1-11 `AppProfileScreen` 在 `remember` 块里同步执行 root shell 命令

```
AppProfileScreen.kt:62-70
val initialProfile = remember(uid, packageName, primaryAppInfo.special) {
    Natives.getAppProfile(packageName, uid).let {                 // JNI，组合期主线程
        if (primaryAppInfo.special) it.copy(allowSu = false) else it
    }.also {
        if (it.allowSu && !primaryAppInfo.special) {
            it.rules = getSepolicy(packageName)                   // ← 阻塞式 shell exec，主线程
        }
    }
}
```

`getSepolicy()`（`KsuCli.kt:717-724`）是**非 suspend** 的同步 shell 执行，且 `remember` 的 calculation 在**组合期于主线程运行**。也就是说：只要打开一个已授权 root 的应用的 Profile 页，就会在主线程同步跑一条 `ksud profile get-sepolicy`。

授权应用少的时候不易察觉，但这正是 P0-01 里"主线程碰 shell"的同一个病根，只是入口不同。同时它违反 Compose 的组合纯度：`remember` 的 calculation 必须是纯计算，不应有 IO。

**修复方向**：`initialProfile` 先给一个占位（`remember { mutableStateOf<Natives.Profile?>(null) }`），在 `LaunchedEffect(uid)` 里 `withContext(Dispatchers.IO)` 拉取再赋值；sepolicy 单独异步加载，与 Profile 主体解耦。

---

## 3. P2 — 屎山代码（10 条）

### P2-01 巨型文件：一个文件装 4 个独立页面、16 个 composable

| 文件 | 行数 | `@Composable` 数 | 实际承载的「页面」 |
|------|------|------------------|--------------------|
| `ModuleRepoMiuix.kt` | 1439 | 16 | Repo 列表（139-518）/ Readme（682-780）/ Releases（782-950）/ Info（1131-1288）/ Detail（1290-1439） |
| `ModuleRepoMaterial.kt` | 1126 | — | 同上（643/730/1001 起） |
| `ModuleMiuix.kt` | 1073 | — | 模块列表 + 确认弹窗 + 更新对话框 + 快捷方式 |
| `ModuleMaterial.kt` | 1040 | — | 同上 |

**为什么是屎山**：不是"UI 代码长所以是屎山"，而是**它的拆分维度和导航维度不一致**。导航上 Repo 列表和 Repo 详情是两个独立路由（`MainActivity.kt:265-266` `Route.ModuleRepo` / `Route.ModuleRepoDetail`），代码里却挤在一个文件；反过来说，`ReadmePage` / `ReleasesPage` / `InfoPage` 是详情页的三个 tab，反而被 Miuix 和 Material **各写了一遍**（`ModuleRepoMiuix.kt:682,782,1131` vs `ModuleRepoMaterial.kt:643,730,1001`）。

**建议怎么拆（值得拆，成本低）**：按「一个路由一个文件」切，而不是按「一个风格一个文件」切。`ModuleRepoMiuix.kt` → `RepoListMiuix.kt` + `RepoDetailMiuix.kt` + `ReadmePageMiuix.kt` + `ReleasesPageMiuix.kt` + `InfoPageMiuix.kt`。纯 move，不改一行逻辑，风险接近 0，且能立刻让「哪两个变体的哪个 tab 不一致」变得可 diff。

**不建议现在做**：拆完会变成 4 风格 × 5 文件 = 20 个文件，文件数暴涨。**发版后做**，且与 §6 的组件抽象一起做，否则只是把大文件换成小文件，重复度一点没降。

---

### P2-02 四套变体复制粘贴：85% 的页面代码是变体，变体间 34%-53% 逐字相同

量化结果（去掉 `import` / `package` / 空行 / 注释、去缩进后取**逐字相同的逻辑行**）：

| 对比 | 相同行 / 基数 | 重复度 |
|------|--------------|--------|
| `HomeMiuix` vs `HomeMaterial` | 170 / 318 | 53% |
| `ModuleRepoMiuix` vs `ModuleRepoMaterial` | 262 / 572 | 45% |
| `ModuleMiuix` vs `ModuleMaterial` | 225 / 530 | 42% |
| `SulogMiuix` vs `SulogMaterial` | 103 / 277 | 37% |
| `SuperUserMiuix` vs `SuperUserMaterial` | 98 / 285 | 34% |
| `ModuleMiuix` vs `ModuleCoui` | 108 / 530 | 20% |

总量分布：

- `ui/screen` 合计 **36,568 行 / 147 文件**
- 变体文件（文件名含 Miuix/Material/Life/Coui）**97 个 / 31,243 行 = 85.4%**
- 公共层（`*Screen.kt` + `*UiState.kt` + `*Utils.kt` + `*Models.kt`）**50 个 / 5,325 行 = 14.6%**

**判断：现有分层方向是对的，但抽象层级停在「页」而不是「组件」。**

`ModuleScreen.kt` 已经是一个很好的样板：它把 `actions`（15 个回调）、`uiState`、`confirmDialogState` 收成三个参数传给四个变体（`ModuleScreen.kt:200-230`）——业务逻辑与 UI 彻底分离，这块做得比多数 Compose 项目好。问题在**下一层**：四个变体各自从零画「模块卡片」「标签」「空状态」「错误弹窗」，而那 40% 的相同行，绝大部分正是这些卡片。

**明确建议（发版后做，不要现在做）**：

1. **不值得做的**：把 4 个变体合并成 1 个 + 参数化主题。四套风格的圆角/间距/动效/字体层级差异是产品卖点，参数化会做出四不像，而且这是 31k 行的重写，风险远大于收益。
2. **值得做的**：只抽「无样式语义的行级组件」——`ModuleRow`、`TagBadge`、`EmptyState`、`ErrorState`、`SectionCard`。这类组件在四套里的**结构**相同、只有颜色/圆角不同，用 `LocalUiMode` 在组件内部 `when` 分发（和 `FloatingBottomBar`/`BottomBar` 现在的做法一致）。按 42%-45% 的重复度估算，**可压缩约 30%-35% 的变体代码（≈9,000-11,000 行）**，而不会伤到各风格的视觉差异。
3. **顺序**：先做 §6 的 KsuCli 拆分（影响正确性），再做组件抽象（影响可维护性）。两者不要同时进行。

---

### P2-03 分层倒置：`data/` 反向 import `ui/`，共 28 处

```
data/repository/SuperUserRepositoryImpl.kt:24  import org.musu.next.ui.KsuService
data/repository/SuperUserRepositoryImpl.kt:25  import org.musu.next.ui.util.KsuCli
data/repository/SnapshotRepository.kt:7-14     import org.musu.next.ui.screen.snapshot.*   (7 个)
data/repository/EnvCheckRepository.kt:7-10     import org.musu.next.ui.screen.envcheck.*   (4 个)
data/repository/SettingsRepositoryImpl.kt:14-19 import org.musu.next.ui.UiMode / ui.util.* (6 个)
data/repository/ModuleRepositoryImpl.kt:8-10   import org.musu.next.ui.util.*
data/repository/TemplateRepositoryImpl.kt:8-10 import org.musu.next.ui.util.*
data/script/ScriptRepository.kt:24             import org.musu.next.ui.util.removeAsRoot
```

**为什么是屎山**：`data` 层本该是「不依赖任何 UI 概念」的最底层，现在它 import 了 `ui.screen.snapshot` 里的 DTO（`SnapshotInfo` 等）。后果是：改一个页面的数据类，会牵动仓储层；把这套代码复用到第二个入口（如 widget/快捷方式/CLI）时，`data` 层拖着一整个 Compose 依赖树。

`SnapshotRepository` 依赖 `ui.screen.snapshot.SnapshotInfo` 是最典型的 —— 响应模型定义在页面包里，仓储层反过来依赖页面包，方向完全反了。

**建议怎么拆（值得拆，中等成本）**：把各页面 `*Models.kt` / `*UiState.kt` 里的 DTO 下移到 `data/model/`（`SnapshotInfo`、`EnvCheckResult`、`RepoSort` 等）；`KsuCli` 与 `KsuService` 属于「基础设施」，应移到 `core/`（`core/` 目录已存在且已被 `KernelVersion`/`ExtractImage` 使用，是现成的正确位置）。移动后 `data → ui` 的 import 应当归零。

---

### P2-04 死代码

| 位置 | 性质 |
|------|------|
| `KsuCli.kt:182-188` `getModuleCount()` | 全项目**零引用**（grep 仅命中定义本身），保留一个会 `JSONArray(result)` 解析的旧接口 |
| `SuperUserUiState.kt:34` `val error: Throwable? = null` | 被 `SuperUserViewModel.kt:381` 写入，**四个变体一个都没读**（superuser 目录内 grep 只命中定义行）。这是"看起来有错误处理，实际没有"的典型：写了一半的 UI 状态 |

`error` 这个死字段的杀伤力不止于死代码 —— 它让 `SuperUserViewModel` 在未安装态把失败存进一个没人看的地方，于是用户看到的是**永久空白列表且无任何解释**（详见 §4 第 2 行）。

---

### P2-05 命名误导：`KsuCli` 这个名字盖不住它的实际职责

名字叫 "Ksu **Cli**"（命令行封装），实际内容包含：

| 真实职责 | 行区间 |
|---------|--------|
| 镜像下载与 HTTP 客户端构造 | 471-596（含 `newDownloadClient`、`readMagic`、payload 解包） |
| KMI 探测与兜底清单 | 616-697 |
| 刷机流程编排（boot-patch/restore/uninstall） | 357-564 |
| 应用管理（force-stop/launch/restart） | 759-779 |
| selinux/sepolicy | 706-732 |
| 模板 CRUD | 734-757 |

下游开发者按名字找"命令行封装"会一头雾水。`install()`（`:167-172`）和 `installBoot()`（`:402-469`）的命名也容易混淆：前者是"安装 ksud"，后者是"刷 boot 镜像"，两者在不看实现时无法区分。

**建议**：拆成 §6 的 5 个文件并改名（`KsuShell` / `BootImageFlasher` / `KmiProbe` / `AppOps` / `ProfileCli`），`install()` → `installKsud()`。

---

### P2-06 硬编码英文串直接进 UI

```
ui/viewmodel/SnapshotViewModel.kt:30  errorMessage = error.message ?: "snapshot list failed"
ui/viewmodel/SnapshotViewModel.kt:48  errorMessage = error.message ?: "snapshot create failed"
ui/viewmodel/SnapshotViewModel.kt:66  errorMessage = error.message ?: "snapshot restore failed"
ui/viewmodel/SnapshotViewModel.kt:84  errorMessage = error.message ?: "snapshot delete failed"
ui/viewmodel/EnvCheckViewModel.kt:33  errorMessage = error.message ?: "envcheck failed"
data/repository/SuperUserRepositoryImpl.kt:38  IllegalStateException("Root access is required")
ui/screen/flash/FlashUtils.kt:190  currentText += "Error code: $code.\n $err Please save and check the log.\n"
ui/screen/flash/FlashUtils.kt:224  showMessage("Log saved to ${file.absolutePath}")
```

前 5 条**确认会显示给用户**：`SnapshotMaterial.kt:166` / `SnapshotMiuix.kt:202` / `SnapshotLife.kt:137` / `SnapshotCoui.kt:106` 都直接渲染 `state.errorMessage`。一个中文界面弹出 "snapshot list failed"。刷机日志里的 `Error code:` / `Please save and check the log` 同样会出现在用户眼前的日志框里。

**建议**：错误文案改为 `@StringRes Int` + 参数，或至少 `ksuApp.getString(R.string.xxx)`。仓储层不该产出 UI 文案，应产出错误码。

---

### P2-07 `Natives.kt` 把 JNI 绑定和数据模型焊死，导致模板解析也要 `System.loadLibrary`

`Natives.kt` 一个文件里同时有：`external` 声明（38-101）、业务逻辑（`setDefaultUmountModules` 106-115、`isFullFeatured` 129-131）、以及数据模型（`Profile` 137-177，带 `@Parcelize @Serializable @Keep`）。

后果是 `data/model/TemplateInfo.kt` 里 14 处 `Natives.xxx` 引用（`:22-24,27,30,42,44,53,56-57,69,71,128,164`）—— 这些**不是 JNI 调用**，只是取常量和枚举（`Natives.ROOT_UID`、`Natives.Profile.Namespace`），但因为都挂在 `object Natives` 上，**解析一个 JSON 模板会触发 `object Natives` 类初始化 → `System.loadLibrary("kernelsu")`**（`Natives.kt:34-36`，无 try 保护）。

这一段必须说明白：`TemplateInfo` 的 14 处 Natives 引用**不是**性能或崩溃风险点，因为 JNI 库必然存在（见 §0.2 修正 1）。真正的问题是**耦合方向**：模板数据模型不该依赖 JNI 单例。

**建议**：把 `Profile` / `Namespace` / `RootProfileFlag` / 各常量移到 `data/model/KsuProfile.kt`，`Natives` 只留 `external` 声明。这样 `loadLibrary` 只在真正需要 native 时触发。

---

### P2-08 需要人工同步的硬编码配置

```
KsuCli.kt:622-639
/**
 * 与 `.github/workflows/build-lkm.yml` 的 matrix 保持一致的兜底清单。
 * ...
 */
val BUNDLED_KMIS: List<String> = listOf(
    "android12-5.10", ... "android17-6.18",
)
```

注释自己承认了：这份列表必须和 CI workflow 的 matrix 手工保持一致。漏一次就是发版时 KMI 选项少一个（`getSupportedKmis()` 在 ksud 返回空时用这份兜底，`KsuCli.kt:663`）。

**建议**：构建期由 CI 生成 `BUNDLED_KMIS`（Gradle task 读 workflow 的 matrix 写 `BuildConfig` 或生成 Kotlin 文件），而不是靠注释提醒人。

---

### P2-09 `SuperUserViewModel` 把可变静态状态藏在 `companion` 里

```
SuperUserViewModel.kt:92-98
private val appsLock = Any()
private var cachedApps: List<AppInfo> = emptyList()
private var appListScan: Deferred<...>? = null
private val scanScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
private var cachedGroupedApps: List<GroupedApps> = emptyList()
```

一个 `ViewModel` 拥有**进程级单例状态**，而且 `scanScope` 永远不被 cancel。当前有两个 VM 实例（`MuSuNextApplication.kt:54` + `MainActivity.kt:353`），同时读写这套静态字段，靠 `synchronized` 维持一致。

**为什么是屎山**：这个"跨 VM 共享的应用列表缓存"本质是一个 `object AppListCache`，被塞进了 ViewModel 的伴生对象。它既享受不到 VM 的生命周期管理，又让 ViewModel 无法被单测（静态状态跨用例泄漏）。

**建议**：抽成 `object AppListCache`（或注入单例），`scanScope` 挂在 Application 生命周期上并暴露 `close()`。`ViewModel` 只保留 UI 状态。

---

### P2-10 `CallbackList` 匿名样板在 `KsuCli` 内复制 8 次

```
KsuCli.kt:225-235  flashWithIO        — stdout + stderr 两个匿名 CallbackList
KsuCli.kt:304-314  runModuleAction    — 同上
KsuCli.kt:333-343  runOneshotScript   — 同上
KsuCli.kt:549-558  downloadBoot       — 同上
```

四处完全相同的 `object : CallbackList<String?>() { override fun onAddElement(s: String?) { onXxx(s ?: "") } }`。

**建议**：抽 `private inline fun ioCallbacks(onStdout, onStderr): Pair<CallbackList<String?>, CallbackList<String?>>`，4 处共用。这一条本身只省 40 行，但它和 §6 的拆分一起做才有意义。

---


## 4. 专项 A — 未安装态安全矩阵（19 页）

### 4.1 前提：为什么"不会崩"比"会崩"更难修

先把结论摆前面，因为它决定发版判断：

**未安装 KernelSU 时，19 个页面没有一页会崩溃。** 原因是 §0.2 修正 1 说的：JNI 库随 APK 打包，无内核时所有 native 函数退化为返回 `false`/`0`，`SuperUserRepositoryImpl.getAppList()` 还有 `runCatching` + `isRoot` 前置判断（`:35-40`）。

真正的风险因此换了一种形态：**不是崩溃，是假状态**。用户滑到一个页面，看到的是"没有模块""没有应用""开关是关的""列表是空的"，而不是"未安装 KernelSU"。这类问题在崩溃统计里一条都不会出现，但它是本次发版最大的口碑风险 —— 用户会认为"新版本把我的模块弄丢了"。

`KsuIsValid` 这个门控组件（`KsuValidCheck.kt:12-21`）本来就是为这件事写的，注释说得很清楚："未安装态直接隐藏该 section，不渲染假状态、不伪造成功回执（AC-17）"。**但它只被用在 Settings 页和 rebootlistpopup 组件里 —— 19 个页面中只有 1 个（Settings）用了，其余 18 个没用。**

### 4.2 逐页矩阵

风险等级定义：`崩溃` = 必现 crash；`假状态` = 无解释的错误数据；`可用` = 有明确不可用提示或与 root 无关。

| # | 页面 | 未安装态表现 | 风险 | 依据 |
|---|------|-------------|------|------|
| 1 | **Home**（页 0） | 版本卡片显示空值，`isManager=false` 分支已处理 null（`ksuVersion=null`）；首页不崩，但冷启动会触发 `KsuCli` 类初始化（3 次 shell spawn） | 启动重 / 假状态（轻） | `HomeViewModel.kt:80-102`；`KsuCli.kt:86-108` |
| 2 | **SuperUser**（页 1，0.0.14 新可达） | `getAppList` 返回 `Result.failure("Root access is required")`，写进 `SuperUserUiState.error`，但**该字段四个变体都没读** → 永久空白列表，零解释 | **假状态（最严重）** | `SuperUserRepositoryImpl.kt:36-40`；`SuperUserViewModel.kt:376-384`；`SuperUserUiState.kt:34` |
| 3 | **Safety**（页 2，0.0.14 新可达） | 组合 Sulog + EnvCheck 两个 VM，二者都有 `errorMessage` 且会渲染 → 会显示错误串（英文硬编码） | 假状态（有提示但文案不可读） | `SafetyScreen.kt:84-94`；`SulogViewModel.kt:116`；`EnvCheckViewModel.kt:33` |
| 4 | **Module**（页 3，0.0.14 新可达） | `getModules().getOrElse { Log.e; emptyList() }` → 空列表 + 无 error 字段 → 显示"暂无模块" | **假状态（最严重）** | `ModuleViewModel.kt:249-251` |
| 5 | **Settings**（页 4） | 唯一做对了的页面：8 处 `KsuIsValid` 包裹 root 相关 section，外观/主题/关于/发日志未安装也可用 | **可用（样板）** | `SettingsCoui.kt:107-117`；`SettingsMiuix.kt:135,193,216` |
| 6 | About | 纯静态信息，无数据加载 | 可用 | `AboutScreen.kt`（无 LaunchedEffect / VM） |
| 7 | ColorPalette | 纯调色 UI，无 native | 可用 | `ColorPaletteScreen.kt` |
| 8 | AppProfile | 入口在 SuperUser 列表（未安装时为空 → 无入口）；若经深链进入，`remember` 里同步跑 shell（P1-11）；写入失败无反馈 | 启动重 / 假状态 | `AppProfileScreen.kt:62-70` |
| 9 | Builtin | `repo.list()` 返回 `Result`，失败置 `loadFailed` 并渲染"不可用/重试" | **可用（样板）** | `BuiltinViewModel.kt:37-43`；`BuiltinScreen.kt:49-57` |
| 10 | Snapshot | `Result.fold` + `errorMessage` 四变体全渲染（文案为英文） | 可用（文案待修） | `SnapshotViewModel.kt:26-33`；`SnapshotMiuix.kt:202` |
| 11 | EnvCheck | `errorMessage` 渲染 | 可用（文案待修） | `EnvCheckViewModel.kt:33` |
| 12 | Sulog | `runCatching` + `errorMessage` 渲染 | 可用（文案待修） | `SulogViewModel.kt:76-119`；`SulogScreen.kt:47` |
| 13 | ModuleRepo | 列表靠网络（GitHub/registry），不依赖 native → 可正常浏览；点安装才会失败 | 可用（浏览）/ 失败（安装） | `ModuleRepoScreen.kt`；安装走 `KsuCli.flashModule` |
| 14 | Flash | 手动触发；`installBoot` 有空镜像 P0-04；异常路径会崩或卡 FLASHING 且禁用返回 | **崩溃 / 死锁** | `KsuCli.kt:415-424`、`:460-461`；`FlashScreen.kt:50`；`FlashUtils.kt:174-207` |
| 15 | Install | 未安装时的**主入口，必须可用**。全部走 `installBoot`；`getDefaultPartition` 是唯一有非 root 兜底的地方（`Os.uname()`） | 部分可用（有 P0-04 共性风险） | `KsuCli.kt:672-680`（兜底，值得表扬）；`:402-469` |
| 16 | ScriptRun | `runOneshotScript` 以 app uid 执行脚本，返回 exit code；UI 无法区分"脚本失败"与"没有 root" | 假状态 | `KsuCli.kt:330-350`；`ScriptRunScreen.kt:59` |
| 17 | Template | `getTemplates` 返回 `Result`，`error` 字段存在 | 可用（待确认渲染） | `TemplateViewModel.kt:34-52` |
| 18 | TemplateEditor | `getAppProfileTemplate` 失败返回 `""` → `JSONObject("")` 抛 `JSONException` | **崩溃（需运行验证是否被 catch）** | `KsuCli.kt:740-744`；`TemplateViewModel.kt:85`；`TemplateEditorUtils.kt:60` |
| 19 | ExecuteModuleAction | `runModuleAction` 返回 `false`，UI 提示失败 | 可用（提示笼统） | `KsuCli.kt:297-324` |

**统计**：可用/样板 8 页（#6,7,9,10,11,12,13,19）+ Settings 1 页（#5，亦为样板）= 9 页；假状态 6 页（#1,2,3,4,8,16）；崩溃/死锁 2 页（#14,18）；部分可用 2 页（#15,17）。合计 9+6+2+2 = 19。

### 4.3 未安装态结论

**能发版，但必须先修 3 个点，否则"滑得动"这件事会把问题放大成事故。**

0.0.14 把 `userScrollEnabled` 放开（`MainActivity.kt:346`），等于把 `SuperUser / Safety / Module` 三个"假状态"页面**从不可达变成默认可达**。之前它们被 `if (!isFullFeatured) return` 掐掉，用户永远看不到；现在用户手指一滑就看到了一个空列表。

发版前必须做的最小改动（按性价比排序）：

1. **`ModuleViewModel.kt:249` 与 `SuperUserUiState.error` 二选一都要修**：前者别把异常吞成 `emptyList()`，后者别让 `error` 成为死字段。这两条改完，最刺眼的两个假状态消失。工作量：约 2 小时。
2. **给页 1/2/3 加统一门控**：在 `MainActivity.kt:461-465` 的 `when (page)` 外层各包一个 `KsuIsValid`，或在这三个 Pager 入口加 `if (!Natives.isManager) { UnavailablePlaceholder() }`。`KsuIsValid` 是现成的，工作量约 1 小时。
3. **`installBoot` 的空镜像判空**（P0-04）。工作量：约 30 分钟。

上面三条加起来不到半天，就能把"发版最大风险"从 P0 降到 P1。**不修就发，等于明知三个页面在未安装机器上撒谎。**

---

## 5. 专项 B — 四套风格重复度评估

### 5.1 量化结论

| 指标 | 数值 | 占比 |
|------|------|------|
| `ui/screen` 总行数 | 36,568 行 | 100% |
| 变体文件（97 个） | 31,243 行 | **85.4%** |
| 公共层文件（50 个：`*Screen` / `*UiState` / `*Utils` / `*Models`） | 5,325 行 | 14.6% |

变体文件数量不是 19×4=76，而是 **97 个** —— 因为部分页面把 `*Sections` / `*Dialogs` / `*Menus` 又拆了一层（如 `SettingsLifeSections`、`SuperUserLifeMenus`、`SnapshotLifeDialog`、`ColorPaletteLifeSlider`）。

逐字重复度（去 import/缩进/注释后取交集行）：

| 对比 | 重复度 |
|------|--------|
| HomeMiuix vs HomeMaterial | **53%** |
| ModuleRepoMiuix vs ModuleRepoMaterial | 45% |
| ModuleMiuix vs ModuleMaterial | 42% |
| SulogMiuix vs SulogMaterial | 37% |
| SuperUserMiuix vs SuperUserMaterial | 34% |
| ModuleMiuix vs ModuleCoui | 20% |

Miuix/Material 之间 34%-53%（同为组件库风格，结构最接近）；COUI 是自绘，与 Miuix 只重合 20%（说明 COUI 确实"自绘"，不是换皮）。

### 5.2 现有架构其实是对的，别推翻

必须先肯定一个事实：**`*Screen.kt` 的抽象方向是正确的**。以 `ModuleScreen.kt:200-230` 为例，它把 `uiState` / `actions`（15 个回调）/ `confirmDialogState` 三个参数交给四个变体，业务逻辑与 UI 完全分离，`viewModel` 只在 `*Screen.kt` 里出现一次。这比市面上大量"每个风格各自持有一个 ViewModel"的写法干净得多。

**所以不要做「合并四套为一套 + 主题参数化」**：

- 31k 行重写，风险高于收益；
- 四套风格的圆角、间距、动效、字号层级差异是产品卖点，参数化必然做出四不像；
- COUI 与 Miuix 只重合 20%，证明它不是"同一套代码换个色"，强行合并会把 COUI 拉平成 Miuix 的变体。

### 5.3 真正该抽的是「组件级」，不是「页面级」

那 34%-53% 的相同行，绝大部分集中在**行级可见组件**上：

- 模块卡片 / 模块行
- 标签 badge（`MiuixTag`、`RepoBadgesMiuix` 这类）
- 空状态 / 错误状态占位
- Section 卡片容器
- 列表项右侧的状态文案

这些在四套里的**结构完全相同，只有颜色/圆角/字体不同**。项目里已经有成功先例：`FloatingBottomBar` / `BottomBar` / `SideRail` 就是按"底层组件内 `when (LocalUiMode.current)` 分发"做的。

**可抽比例估算**：以 42%（Module）为中位、45%（ModuleRepo）为上界，扣掉抽象本身的开销，**可压缩约 30%-35% 的变体代码 ≈ 9,000-11,000 行**，且不改变任何一套的视觉。

### 5.4 明确建议

| 事项 | 建议 | 时机 |
|------|------|------|
| 合并四套为一体 + 主题参数化 | **不做** | 永久 |
| 抽组件级公共层（ModuleRow/TagBadge/EmptyState/ErrorState/SectionCard） | **做**，预计省 9k-11k 行 | **发版后**，分 3-4 个 PR 逐页推进 |
| 按路由拆巨型文件（P2-01） | **做**，纯 move 零风险 | 发版后，与组件抽象同批 |
| 现在就重构 | **不建议** | 本次发版窗口内不做结构性重构 |

理由：本次发版的真实风险是 §4 的假状态与 P0-04 的刷机路径，不是代码行数。**重构不解决发版风险，只增加发版风险。** 先发版，再还债。

---

## 6. 专项 C — KsuCli.kt 是否需要拆分

**需要，且这是本报告里性价比最高的一项结构性改动。**

### 6.1 为什么必须拆

779 行里塞了 7 类互不相关的职责，其中三类根本不属于"CLI 封装"：

| 现有职责 | 行区间 | 是否属于"命令行封装" |
|---------|--------|---------------------|
| root shell 建立与命令执行 | 44-165 | 是 |
| 模块操作 | 174-324 | 是 |
| **镜像下载 + HTTP 客户端 + payload 解包** | 471-596 | **不是**（网络 + 解包） |
| **KMI 探测 + 硬编码兜底清单** | 616-697 | **不是**（设备能力探测） |
| 刷机流程编排 | 357-564 | 不是（流程编排） |
| selinux / 模板 CRUD | 706-757 | 是（profile 子命令） |
| 应用管理 + 重启 | 598-614, 759-779 | 不是（系统操作） |

一个直接后果：**任何模块想只用"读一个 feature 值"，也会把这个文件连同 OkHttp、ZipFile、ExtractImage、DataSourceChannel 一起编进来**。当前 `SettingsRepositoryImpl` 只需要 6 个函数，却依赖了整个 779 行的文件（`SettingsRepositoryImpl.kt:16-19`）。

### 6.2 建议拆成 7 块

| 新文件 | 承载内容 | 预估行数 | 依赖 |
|--------|---------|---------|------|
| `core/shell/KsuShell.kt` | `SHELL`/`GLOBAL_MNT_SHELL`（改 `by lazy`）、`createRootShell`、`getRootShell`、`withNewRootShell`、`execKsud`、`execKsudForResult`、**新增 `ShellTier` 枚举** | ~140 | libsu |
| `core/shell/ModuleCli.kt` | `listModules`、`getModuleCount`（删除）、`toggleModule`、`uninstallModule`、`undoUninstallModule`、`moduleNeedsReboot`、`runModuleAction`、`flashModule` | ~110 | KsuShell |
| `core/shell/ProfileCli.kt` | `isSepolicyValid`、`getSepolicy`、`setSepolicy`、模板 4 个 CRUD、`getFeatureStatus`/`getFeatureValue`/`getFeaturePersistValue`（**改返回 `Result`**） | ~110 | KsuShell |
| `core/boot/BootImageFlasher.kt` | `installBoot`、`downloadBoot`、`restoreBoot`、`uninstallPermanently`、`flashWithIO`、`LkmSelection`、`writeLkmFile`、`bootPatchFlags`、`newDownloadClient`、`readMagic` | ~300 | KsuShell + ExtractImage |
| `core/boot/KmiProbe.kt` | `getCurrentKmi`、`BUNDLED_KMIS`、`kmiSortKey`、`KMI_PATTERN`、`getSupportedKmis`、`isAbDevice`、`getDefaultPartition`、`getSlotSuffix`、`getAvailablePartitions` | ~90 | KsuShell |
| `core/shell/AppOps.kt` | `forceStopApp`、`launchApp`、`restartApp`、`reboot`、`rootAvailable` | ~45 | KsuShell |
| `core/shell/ShellUtils.kt` | `getKsuDaemonPath`、`String.shellQuote()`、`Uri.getFileName`、`ioCallbacks`（P2-10 抽出的样板） | ~30 | - |

合计约 825 行（略多于 779，因为新增了 `ShellTier` 与类型声明），但每个文件都在 300 行以内，符合项目自己的代码组织规范（单文件 ≤300 行）。

### 6.3 拆分必须与两处行为修正同步做

否则只是"把大文件切成小文件"，问题搬到新文件里：

1. **`ShellTier`**（对应 P1-01）：`KsuShell` 暴露 `tier`，所有读操作在 `tier == NONE` 时返回 `Result.failure`，不再返回 `"[]"` / `""`。这是修 §4 假状态的地基。
2. **统一超时**（对应 P1-02）：给 `execKsud` / `execKsudForResult` 加默认 `timeoutMillis = 5_000`，超时即 `Result.failure(TimeoutException)`。这样全项目的 root 操作一次性获得超时保护，不必逐处改。

### 6.4 顺序建议

**先做 P0 修复（§4.3 那三条），再做 KsuCli 拆分，最后做组件抽象。** 三者不要并行 —— 拆分 KsuCli 会同时动到 `SuperUserRepositoryImpl`、`SettingsRepositoryImpl`、`ModuleRepositoryImpl`、`TemplateRepositoryImpl` 四个仓储，此时若同时改 UI，冲突面积不可控。

---

## 7. 三点补充观察（不属于上面三类，但值得知道）

### 7.1 有一处做对了的降级，可以作为全项目的模板

```
KsuCli.kt:672-680  getDefaultPartition()
suspend fun getDefaultPartition(): String = withContext(Dispatchers.IO) {
    val shell = getRootShell()
    if (shell.isRoot) {
        ShellUtils.fastCmd(shell, "${getKsuDaemonPath()} boot-info default-partition").trim()
    } else {
        if (!Os.uname().release.contains("android12-")) "init_boot" else "boot"   // ← 非 root 兜底
    }
}
```

这是全项目 779 行 `KsuCli` 里**唯一一处显式的"没有 root 时怎么办"**：不是返回空串，而是用 `Os.uname()` 给出一个真实可用的值。`getSupportedKmis()`（`:653-664`）的 `BUNDLED_KMIS` 兜底是第二处，注释里把"为什么必须有兜底"写清楚了（`:622-628`）。

这两处证明了团队知道正确做法是什么 —— 问题是这套做法只用在 2 个函数上，其余 30 多个函数没有。

### 7.2 安全边界做得比预期好（明确不列为问题）

按"每条都要给证据"的纪律，这几处经核查**成立**，不应误伤：

- **无 `GlobalScope`**（0 处）、**无裸 `Thread`**（0 处）—— 协程纪律良好；
- **`!!` 仅 14 处**，且集中在 `PackageInfo.applicationInfo`，均有构造期保证；
- **`DownloadService`** 在 `onDestroy` 里 `serviceScope.cancel()` + `activeCalls.cancel()`（`:493-497`），无泄漏；
- **`WebViewInterface`** 有显式 `destroy()` 且 `WebUIState.kt:78-84` 会调用，无泄漏；
- **命令注入**：`getSepolicy` / `setSepolicy` / 模板 CRUD 全部走 `shellQuote()`（`KsuCli.kt:49`），`runModuleAction` 有 `MODULE_ID_REGEX` 白名单（`:279,300-303`）；KMI 来自 `ChooseKmiDialog` 的固定列表（四变体均无 `TextField`），**未发现注入点**。

### 7.3 编译绿但运行时红，说明 CI 缺一层

`compileReleaseKotlin` BUILD SUCCESSFUL 与本次 P0 全部共存，因为 Kotlin 编译器看不见：

- `Natives.kt:66` 的 nullable 参数喂给不做判空的 JNI（P0-05）；
- `KsuCli.kt:415-424` 的 null 流被 `?.` 静默吞掉（P0-04）；
- `SuperUserUiState.error` 写入但无人读取（P2-04）。

这三类都能被 lint 规则逮住：`UnsafeOptInUsageError` 不算，但 `@Nullable` 传播（Kotlin 的 platform type 检查）、"写入但从不读取的 state 字段"（自定义 detekt 规则）、"`?.let` 无 else 分支的可空副作用"（detekt `IgnoredReturnValue` 变体）。**建议发版后补 detekt 规则集**，把这三类挡在编译期。

---

## 8. 问题统计与处置建议

| 等级 | 条数 | 其中发版前必修 | 工时估算 |
|------|------|---------------|---------|
| **P0** | 5（含 1 条潜在） | 4 条（P0-01/02/03/04） | 约 6 小时 |
| **P1** | 11 | 3 条（P1-01/02/04） | 约 10 小时 |
| **P2** | 10 | 0 条 | 发版后，约 5 人日 |

**发版路径建议**

1. **必须做**（半天）：§4.3 的三条 + P0-01 的 `by lazy` + P0-03 的 `if` 补全。这五处改完，未安装态从"撒谎"变成"明确告知不可用"，刷机路径的风险收口。
2. **建议做**（再加一天）：P1-01 的 `ShellTier` + P1-02 的超时统一 + P1-04 的写操作反馈。这三条是同一类问题的根治，且改动集中在 `KsuCli` + `SettingsViewModel`。
3. **发版后**：P2 全部 + §5 组件抽象 + §6 KsuCli 拆分，按 §6.4 的顺序分 4-6 个 PR。

**一句话结论**：这不是一个"屎山"项目 —— 分层方向对、协程纪律好、WebView/Service 生命周期管得比多数项目干净。它的问题是**"错误路径"整体欠账**：全项目只有 2 个函数认真处理了"没有 root 时怎么办"，其余 30 多个函数把失败抹成空值，然后 UI 把空值当成事实展示。0.0.14 放开滑动，只是把这笔欠账从"看不见"变成了"用户一眼就能看见"。

