# 04 QA 复验报告：0.0.14 修复项独立复验与发版裁决

复验对象：`/workspace/MuSuNext/manager/app/src/main/java/org/musu/next`
复验角色：测试工程师（严过关）
复验方式：独立全量编译 + 逐条读源码 + `git diff` 反转检查 + P0 静态扫描 + 门禁实跑
上一轮结论：`docs/review/03-qa.md`（444 行）判 fail，列阻断 8 条
本报告纪律：只写跑过的命令与读过的行，不写"应该没问题"；不确定处标「需运行验证」；不编造行号

---

## 0. 口径校正（先说清楚，不按数字凑）

任务书写"16 条修复"，但正文实际枚举了 **20 条**：A 组 10 条（1-10）、B 组 5 条（11-15）、C 组 4 条（16-19），外加补充 1 条（20）。

**本报告按枚举的 20 条逐条验，不按"16"这个数字去合并或跳过任何一条。** 若任务方原意是"16 条"，请以本表的 20 行为准——漏验比多验危险。

上一轮 8 条阻断项与本轮 20 条的对应关系：

| 上轮 8 条 | 本轮条目 |
|---|---|
| 1 刷机异常落 FAILED、2 刷机页返回键 | A1 |
| 3 binder 判空、4 绑定超时 + isRefreshing 复位 | A2、A3 |
| 5 首页 VM 构造函数 IO、6 冷启动 install() 挪出主线程 | A6、A5 |
| 7 三个"空值即错误"解析区分未知 | B12、B13、B14、B15 |
| 8 开机接收器不许同步建 shell | A7 |

上轮"建议同批修"6 条中落地情况：`installBoot` 空流（B11，✅）、`saveLog` 移 IO（A1 内，✅）、`okhttpClient` 延迟初始化（不在本轮 20 条内）、`downloadBoot` 用 root shell（不在本轮 20 条内）、组合期 shell 移出（不在本轮 20 条内）、`TemplateConfig*` 加 remember（不在本轮 20 条内）。

---

## 1. 独立全量编译（自己的退出码，不是别人的）

跑了两遍，两次都是 `--rerun-tasks` 全量重编（非增量缓存），两次都通过：

```
第 1 遍（后台任务，日志 /tmp/compile_verify.log）
$ cd /workspace/MuSuNext/manager
$ ./gradlew :app:compileReleaseKotlin :app:compileReleaseJavaWithJavac --offline --rerun-tasks
BUILD SUCCESSFUL in 22s
REAL_EXIT_CODE=0

第 2 遍（前台复跑，日志 /tmp/compile2.log）
BUILD SUCCESSFUL in 21s
REAL_EXIT_CODE=0
```

- **两次退出码均为 0**。写两遍的原因：这次会话中途沙箱重置过一次，后台任务的输出文件一度取不到；为避免"只凭一次成功的印象"下结论，我在前台上又完整重跑了一遍，结果一致才写进报告。
- 两次编译警告均为 4 条，逐条判读见 §5.4：

```
w: ColorPaletteCoui.kt:159:50  Icons.Rounded.MenuOpen 已废弃（建议 AutoMirrored）
w: ColorPaletteScreenLife.kt:116:46  同上
w: ModuleCoui.kt:178:21  Expression under 'when' is never equal to null
w: ModuleLife.kt:135:21  同上
```

- 无 "non-exhaustive when" 警告 → 31 处 `when (LocalUiMode.current)` 在编译期均被判为穷举（Kotlin 对枚举 when 不穷举会报警告，本工程 0 条）。这是"四套风格已覆盖"的机器证据，不是我说覆盖了就覆盖了。

---

## 2. P0 静态扫描（自己跑，不信声明）

| 扫描 | 命令 | 结果 | 判定 |
|---|---|---|:--:|
| emoji 作为功能图标 | `grep -rlP "[\x{1F300}-\x{1FAFF}\x{2600}-\x{27BF}]" --include=*.kt .` | **0 个文件** | 通过 |
| 裸 hex 色值（Coui 组件与 `*Coui*.kt`） | `grep -rn "Color(0x" ui/component/coui/ ui/screen/*/*Coui*.kt \| grep -v CouiTokens` | **0 处** | 通过 |
| 空 catch | `grep -rn "catch ([^)]*) *{ *}" --include=*.kt .` | **0 处** | 通过 |
| when 穷举 | `when (LocalUiMode.current)` = **31**；`UiMode.Material ->` = 51、`UiMode.Miuix ->` = 50、`UiMode.Life ->` = 53、`UiMode.Coui ->` = **53** | 分支数 53 ≥ when 数 31 | 通过 |

补充说明（避免数字被误读）：

- 分支计数 53 ≠ "53 处 when 都有 Coui 分支"——`UiMode.Coui ->` 也出现在 `when (uiMode)` 这类带参 when 里，所以 53 只能证明"总量足够"，**不能证明每一个 when 都四分支**。真正证明穷举的是编译期 0 条 non-exhaustive 警告，两者合用才成立。
- emoji 扫描只覆盖 `.kt`（按任务书给的命令）。`.java` 侧我另跑了全仓 `grep -rlP` 未列入本表，理由是 manager 的 Java 侧仅 `magica/`、`ui/webui/` 两类，均为无 UI 文案的进程/处理器代码。

---

## 3. 逐条复验结果（20/20）

判定口径：**✅ = 我自己在源码里读到了那个写法，并且它能产生修复声称的效果**；不是"作者说修了"。

### A 组：崩溃 / 卡死

| # | 条目 | 判定 | 我读到的证据 | 备注 |
|:-:|---|:--:|---|---|
| 1 | 刷机主流程 runCatching / 必回调 FAILED / finally 不残留 FLASHING / 旋转不卡 / 保存日志移 IO | ✅ | `FlashUtils.kt:204` `var outcome = FlashingStatus.FAILED`；`:207` `runCatching {`；`:222` `getOrElse { e ->`（`CancellationException` 重抛，其余转 `FlashResult(-1, …)`）；`:244` 按 code 判定；`:245-248` `finally` 里 `mainHandler.post { onFlashingStatusChange(finalStatus) }`；`:188-195` 旋转恢复且 `text` 非空时直接报 FAILED；`:257-283` `saveLog` 先主线程快照、再 `withContext(IO)` + `runCatching`，成功/失败都有 `showMessage` | `FlashScreen.kt:45` `backEnabled = flashingStatus != FLASHING` → FAILED 后可返回。四段链路我逐段对过，不是只看一处 |
| 2 | binder null 走 `resumeWithException`；connect 有 `withTimeoutOrNull(8_000)` | ✅ | `SuperUserRepositoryImpl.kt:157-166` `if (binder == null) cont.resumeWithException(IllegalStateException(...))`；`:146` `withTimeoutOrNull(CONNECT_TIMEOUT_MS)`；`:37` `CONNECT_TIMEOUT_MS = 8_000L`；`:190-192` 超时抛 `IllegalStateException`；`:169-176` `invokeOnCancellation` 里按线程 post `unbind`（不再主线程直调） | 超时后协程被取消 → 触发 unbind，连接不会泄漏 |
| 3 | `fetchAppList` try/finally 复位 `isRefreshing`；`refreshAppList` 有 onFailure | ✅ | `SuperUserViewModel.kt:366` `try {`、`:386-392` `finally { _uiState.update { it.copy(isRefreshing = false, hasLoaded = true) } }`；`:426-432` `refreshAppList` 的 `onFailure` 里同样复位并写 `error` | `hasLoaded = true` 一起置位，避免 MainActivity 的 `uiState.first { hasLoaded }` 挂死 |
| 4 | `SHELL`/`GLOBAL_MNT_SHELL` 改 `by lazy`；`rootAvailable()` 只读缓存；有 `ensureShell()` | ✅ | `KsuCli.kt:64-65` 两个 `by lazy(SYNCHRONIZED)`；`:69-71` `suspend fun ensureShell(...) = withContext(IO) { …SHELL }`；`:655-661` `@Volatile cachedRootAvailable` + `fun rootAvailable() = cachedRootAvailable`；`:670-677` `queryRootAvailable()` 才真正探测并写缓存 | 顺带解决了老写法更阴的一层：`object KsuCli` 的 `<clinit>` 现在不含任何 spawn 进程的调用，静态初始化失败污染（`NoClassDefFoundError`）这条路被消除了 |
| 5 | `isFullFeatured` 不在 Compose 函数体裸调；`install()` 挪 IO | ✅ | `MainActivity.kt:361-367` `produceState(initialValue = false) { value = withContext(IO) { if (Natives.isManager) queryRootAvailable(); Natives.isFullFeatured() } }`；`:167-174` `lifecycleScope.launch(Dispatchers.IO) { runCatching { queryRootAvailable() } …; runCatching { install() } … }` | 但首页 4 处仍在组合体内裸调 `Natives.isFullFeatured()`，见 §5.2 的 P2-2 |
| 6 | 初值不再跑 `buildState()` | ✅ | `HomeViewModel.kt:46` `MutableStateFlow(HomeUiState())`；`:51` `runCatching { withContext(IO) { buildState() } }`；`:98-99` `buildState()` 的 KDoc 明确"只能在后台线程调用" | 副作用见 §5.2 的 P1-1 |
| 7 | `BootCompletedReceiver` 用 `goAsync()` + 后台线程 | ✅ | `BootCompletedReceiver.java:28` `final var pending = goAsync()`；`:29-39` 新线程内 `try { if (KsuCliKt.queryRootAvailable()) return; startService } catch (Throwable) { log } finally { pending.finish() }` | 旧代码的 `rootAvailable()` 在 `try` 之外，现在是线程内且被 `catch (Throwable)` 包住，两条都改了 |
| 8 | `SulogViewModel` 复位 `isLoading` | ✅ | `SulogViewModel.kt:135-140` `runCatching {…}`；`:150-160` `onFailure` 里 `isLoading = false` 并写 `errorMessage`；`:82`/`:103`/`:121` 三条路径都落到 false | 用的是 runCatching+onFailure 而非字面 `finally`，效果等价（成功路径由 `refresh()` 复位），我按效果判不按关键字判 |
| 9 | `SettingsViewModel.refresh()` 有 try | ✅ | `SettingsViewModel.kt:49` `viewModelScope.launch(Dispatchers.IO)`；`:50` `runCatching {`；`:155-170` `loaded.onFailure` 记日志 + 主线程 Toast | 顺带把整个 `refresh()` 从主线程移到 IO——上轮 3.8 的主线程问题一并解决 |
| 10 | `ModuleViewModel.refreshEnvironmentState()` 有 try | ✅ | `ModuleViewModel.kt:132-134` `runCatching { withContext(IO) { hasMagisk() } }`；`:135` `runCatching { Natives.isSafeMode }` | 两个裸点都包了，不是只包一个 |

### B 组：数据安全（刷错分区类）

| # | 条目 | 判定 | 我读到的证据 | 备注 |
|:-:|---|:--:|---|---|
| 11 | `installBoot` 三种失败都 `return FlashResult(-1,…)`；临时文件 finally 清理 | ✅ | `KsuCli.kt:433-440` 流为 null → `FlashResult(-1, "Cannot read the selected image", false)`；`:441-449` `IOException` → 删目标文件 + `-1`；`:450-455` `length() <= 0L` → 删文件 + `-1`；`KsuCli.kt:502-505` `finally { bootFile?.delete(); lkmFile?.delete() }` | 关键点：三处都在拼 `cmd` **之前**返回，`-b` 分支不可能拿到空文件。`lkmFile` 声明在 `try` 之外（`:473`），`finally` 可见 |
| 12 | `isAbDevice()` 返回 `Boolean?`，空串给 null | ✅ | `KsuCli.kt:734` 返回类型 `Boolean?`；`:736` `if (!shell.isRoot) return@withContext null`；`:743-751` `when { raw.isEmpty() -> null; "true" -> true; "false" -> false; else -> null }` | 非 `true`/`false` 的任意输出（如 `1`/`yes`）也归 null，不会静默当 false |
| 13 | `getDefaultPartition()` 返回 `String?`，空值 null | ✅ | `KsuCli.kt:755` `String?`；`:759-763` `takeIf { it.isNotEmpty() }`；`:764-766` 非 root 时仍走 `Os.uname()` 推断（保持原行为） | 非 root 分支刻意保留非空回落，这是 §4 不误伤的关键 |
| 14 | `getSlotSuffix()` 返回 `String?`，空值 null | ✅ | `KsuCli.kt:770` `String?`；`:777-781` `takeIf { it.isNotEmpty() }` | — |
| 15 | 调用方遇 null 阻止刷机/安装，且不误伤非 root 的"选文件安装" | ✅ | `InstallScreen.kt:100` `val partitionSchemeUnknown = rootAvailable && partitionScheme == PartitionScheme.Unknown`；`:157-161` `onInstall` 首行拦截；`:283-296` `onSelectMethod`/`onDownloadFile` 拦截；`:318-319` `onNext` 拦 `partitionSchemeUnknown` 与 `isOta && slotSuffix == null` | **"不误伤"是本条的关键**：判据用 `rootAvailable &&`，非 root 设备 `rootAvailable=false` → 永不进 Unknown 拦截；且 `isOta` 只有在 `rootAvailable && isGkiDevice`（`:110`）时才会出现，非 root 根本选不到 OTA 路径 |

### C 组：体验 / 状态

| # | 条目 | 判定 | 我读到的证据 | 备注 |
|:-:|---|:--:|---|---|
| 16 | `setSelinuxHideEnabled` 失败不 update、不 save | ✅ | `SettingsViewModel.kt:354-379`：`status >= 0` → save + update；`status == -EAGAIN` → save + update + "需重启" Toast；`else`（真失败）→ 只 Toast，**不 save、不 update** | EAGAIN 分支是**有意**落盘（配置有效、下次开机由内核重试），并配了重启提示。属设计取舍不是漏判，见 §5.2 的 P2-3 |
| 17 | `ModuleUiState` 有 `error`；四套模块页渲染错误态 + 重试 | ✅ | `ModuleUiState.kt:56` `val error: String? = null`；`ModuleViewModel.kt:254-259` 把 `getModules()` 的异常写进 `error`；`:272-277` 成功时 `error = loadError`（=null，**会清空**，不会残留）；四套渲染：`ModuleMaterial.kt:444/451`、`ModuleMiuix.kt:513`、`ModuleLife.kt:218/225`、`ModuleCoui.kt:264/271`，重试都指向 `actions.onRefresh()` | 我特意查了"error 成功后会不会残留"——会清空，否则列表永远显示错误页 |
| 18 | `RootRequiredHint` 四态穷举；5 页顶层有未安装门控 | ✅ | `RootRequiredHint.kt:95-101` 四分支无 `else`（编译期穷举）；`:69-73` `isKernelSuAvailable()`；5 个门控点：`SuperUserScreen.kt:33`、`SafetyScreen.kt:89`、`SnapshotScreen.kt:32`、`SulogScreen.kt:34`、`BuiltinScreen.kt:41` | 门控都在 `viewModel()` 与数据加载**之前**（如 `SafetyScreen.kt:89-95` 先 return 再取 VM），所以未安装态不会发起特权调用 |
| 19 | Install/Template 的 Life/COUI 能收到 Snackbar，Material 不重复 | ✅ | 安装页：`InstallScreen.kt:144-152` 按 UiMode 分发到 Miuix 宿主或共用宿主；`:363-371` 仅 `Life`/`Coui` 在外层补挂 `SnackbarHost`（注释注明 Material 已自渲染故不重复）；实测 `InstallLife.kt`/`InstallCoui.kt` 内 `SnackbarHost(` 命中 **0**。模板页同构：`TemplateScreen.kt:67-76`、`:194-196`，`TemplateLife.kt`/`TemplateCoui.kt` 命中 **0** | "不重复"是靠 `uiMode == Life \|\| Coui` 这个条件保证的，我核了条件本身，不是只核有多余宿主 |
| 20 | `pageGutter` 16dp；两个顶栏有 statusBars insets 且 `heightIn(min=56.dp)` | ✅ | `CouiTokens.kt:232` `val pageGutter: Dp = 16.dp`；`CouiTopBar.kt:50-51` `.windowInsetsPadding(WindowInsets.statusBars.only(Top))` + `.heightIn(min = 56.dp)`；`LifeTopBar.kt:53-54` 同 | 顺序也正确：insets 在前、`heightIn` 在后，内容不会被状态栏压住 |

**小计：20/20 判 ✅。** 其中 4 条（1、11、15、17）我额外查了"修复是否只是把危险换成另一个默认值"，结论是没有——它们改的是**控制流**（提前 return / 抛异常 / 清空字段），不是改默认值。

---

## 4. 回归风险专项（任务点 3）：门控会不会误伤已安装用户

### 4.1 `isKernelSuAvailable()` 的判据对不对

判据（`RootRequiredHint.kt:69-73`）：

```kotlin
val isManager = Natives.isManager
val ksuVersion = if (isManager) Natives.version else null
return ksuVersion != null
```

即 `isManager && version != 0`。我下到 JNI 侧核了语义，不是看变量名：

- `cpp/jni.cc:74-75` `isManager` → `ksu.cc:136-141` `get_info()` 的 `KSU_GET_INFO_FLAG_MANAGER` 位；旧内核回落 `legacy_get_info().first > 0`。
- `cpp/jni.cc:17-23` `version` → `get_version()`，读不到回落 `legacy_get_info().first`，未安装时为 **0**。

结论分三种设备状态：

| 设备状态 | isManager | version | 门控结果 | 是否正确 |
|---|:--:|:--:|:--:|---|
| 未装内核 | false | 0 | 拦住 | 正确 |
| 已装内核 + 管理器身份已确立 + 已授权 root | true | >0 | 放行 | 正确 |
| 已装内核 + **未授权 root** | **取决于内核 MANAGER 位**（与该 app 是否被 su 授权不是同一件事） | >0 | 放行 | 正确（"未授权 root"不应等同于"未安装"） |
| 已装内核 + 管理器身份**尚未确立**（如刚从别的 KSU 系管理器转过来、首次打开） | false | 0 | **拦住 → 显示"KernelSU required"** | 判为"不理想但不算误伤"：此时 app 确实读不到任何内核数据，若放行只会显示全空假象 |

- 这条判据与工程里已有的 `KsuIsValid`（`KsuValidCheck.kt:12-21`）**完全一致**，而 `KsuIsValid` 在本轮只加注释、判据未变（`git diff` 已核）。所以第 18 条不是新造了一套标准，是复用同一处真相——这点符合上轮报告"同一处真相"的要求。
- 全仓 **不存在** `becomeManager` / `become_manager` 调用（grep 0 命中），所以"管理器身份确立"完全依赖内核侧既有状态。
- **需运行验证**：在"已装内核、从未授予 root"的实机上，`Natives.isManager` 是否为 true。若为 false，用户会看到"KernelSU required"而不是"去授权"，属于文案误导（P1，见 §5.3）。这一条我在静态层面无法定论，不写成结论。

### 4.2 `rootAvailable()` 改缓存后，已安装用户会不会看到"未安装"闪烁

分三个层次，结论不同，必须分开说：

| 现象 | 成因 | 判定 |
|---|---|---|
| 首页冷启动前几帧显示 `home_unsupported`（"Unsupported"）卡片 | **不是** `rootAvailable` 造成的，是 `HomeUiState()` 默认值 `ksuVersion = null` 走了 `HomeMiuix.kt:393` 的 `else ->` 分支 | **真实存在，P1**，见 §5.2 |
| 底部导航角标首帧不显示 | `isFullFeatured` 初值 false（`MainActivity.kt:361`） | 可接受（P3，探测完成后置位） |
| 首页底部内边距首帧多算一个导航栏高度 | 首页 4 处在组合体内裸调 `Natives.isFullFeatured()`（`HomeMiuix.kt:172`、`HomeCoui.kt:109`、`HomeMaterial.kt:132`、`HomeLife.kt:101`），读的是 `@Volatile` 缓存而不是 Snapshot 状态 | P2：缓存变了不会触发重组，padding 要等下一次别的原因重组才纠正 |

补充一个"防了但没接上"的证据：`KsuCli.kt:664` 加了 `isRootStateProbed()`，全仓**无任何消费者**（grep 只有定义与 KDoc）。也就是说"首帧未探测"这件事本来就设计了开关，但没人用。

### 4.3 观测到的顺序

`MainActivity.kt:167-174` 在 `onCreate` 的 `lifecycleScope.launch(IO)` 里先 `queryRootAvailable()`，再按需 `install()`。首页 `refresh()` 由 `HomeScreen.kt:34-38` 的 `LaunchedEffect(isCurrentPage)` 触发。两条都在 IO，谁先完成取决于 su 授权耗时——**首次冷启动、su 弹窗尚未点击时，首页会停在 `HomeUiState()` 默认态**（显示"Unsupported"）直到用户处理弹窗。这正是"已安装用户看到未安装"的可复现窗口。判 P1 不判 P0 的理由：它是**显示态错误且可自愈**（授权完成后 `refresh()` 成功即纠正），不阻塞操作、不写数据、不崩。

---

## 5. 新引入的问题（任务点 4）

### 5.1 新增文件本身的合规性

| 检查 | `RootRequiredHint.kt`（457 行） | `ModuleLoadError.kt`（~250 行） |
|---|---|---|
| 硬编码字符串 | **0 处**（字符串字面量 grep 为空，全部 `stringResource`） | **0 处** |
| 字符串资源是否齐备 | `root_required_title/desc/action` 在 `values` + `zh-rCN/zh-rTW/zh-rHK/ja` 共 **5 套**均存在（逐个数过） | `module_load_failed` / `module_load_failed_detail` 同 5 套 |
| 四套是否各走各的 token | Material→`MaterialTheme`；Miuix→`MiuixTheme`；Life→`LocalLifePalette` + `LifeSpace`/`LifeType`；Coui→`LocalCouiPalette` + `CouiSpace`/`CouiType`。**四套互不串用**（我逐行看了 4 个分支） | 同上（4 个分支逐个读过），按钮分别用 `Button`/`MiuixTextButton`/`LifeButton`/`CouiButton`。**一处不一致**：Miuix 分支字号是字面量 `17.sp`/`14.sp`（Miuix 侧无字号 token），另三套走类型刻度，判 P3 |
| 裸色值 | 0（`Color(0x` 扫描 0） | 0 |
| 无障碍 | **有缺口**：四套返回键 `contentDescription = null` 且包在无 `role` 的 `Box.clickable` 里，TalkBack 读不出"返回" | 图标 `contentDescription = null` 但旁边有同义文字，属装饰性，**可接受**；重试按钮有文字 |

无障碍那一条必须单独点名，因为它与同仓既有写法不一致：`CouiTopBar.kt:110`、`LifeTopBar.kt:79` 都是把 `navigationIconContentDescription` 传给图标，`RootRequiredHint` 却没有这个参数、直接给 null。这是**新文件引入的、可对照的**回归，不是历史遗留。

影响边界（决定严重度）：返回键失效不影响系统返回手势（这些是 push 进来的路由，系统返回可用），所以判 **P1**，不给 P0。

### 5.2 修复本身带来的新风险（按严重度）

| 编号 | 级别 | 位置 | 问题 | 为什么会发生 |
|---|:--:|---|---|---|
| P1-1 | P1 | `HomeViewModel.kt:51-56` + `HomeMiuix.kt:242/393` | 冷启动首帧首页显示"Unsupported/未安装"；且 `buildState()` 任一异常 → 整份状态丢弃（`getOrNull() ?: return@launch`），首页**长期**停在错误态 | 初值改成空壳是对的，但字段是"全有或全无"：`buildState()` 里 `getManagerVersion()`（`HomeUtils.kt:24,27` 两处 `!!`）、`getSELinuxStatusRaw()`（`SELinuxChecker.kt:10` 起 `sh` 进程）、`Os.uname()` 任一处抛 → 全部丢弃 |
| P1-2 | P1 | `RootRequiredHint.kt:129/209/298/399` | 四套返回键无 `contentDescription`、无 `role` | 见 §5.1 |
| P2-1 | P2 | `HomeMiuix.kt:172`、`HomeCoui.kt:109`、`HomeMaterial.kt:132`、`HomeLife.kt:101` | 组合体内裸调 `Natives.isFullFeatured()`，读非 Snapshot 缓存 → padding 不随探测结果刷新 | 与 A5 同类问题，A5 只改了 `MainActivity`，这 4 处漏改 |
| P2-2 | P2 | `ModuleLife.kt:135`、`ModuleCoui.kt:178` | `when (val request = dialogState.request) { … null -> Unit }` 的 null 分支是死代码（编译警告原文） | 防御性写法写在了已被 `?.let` 收窄的作用域里，无害但是噪音，会掩盖未来真需要 null 分支的地方 |
| P2-3 | P2 | `SettingsViewModel.kt:364-371` | SELinux hide 的 `-EAGAIN` 分支会 save + update 开关为"已开启"，但实际未生效（只靠 Toast 提示需重启） | 有意设计，理由写在注释里（配置有效、下次开机内核重试）。风险是用户忽略 Toast 后以为已生效。需运行验证 EAGAIN 的实际出现频率 |
| P2-4 | P2 | `ModuleMiuix.kt:513` vs 其余三套 `:444/218/264` | Miuix 判据是 `error != null`，另三套是 `error != null && moduleList.isEmpty()` | 实际等价（`error` 与 `modules` 同时被赋值），但四套判据不一致，后续改动容易分叉 |
| P3-1 | P3 | `KsuCli.kt:664` | `isRootStateProbed()` 无消费者（死导出） | §4.2 |
| P3-2 | P3 | `HomeUtils.kt:24,27` | `getPackageInfo(...)!!`、`versionName!!` | 自家包必然存在，风险极低，但 `!!` 是 P1-1 的放大因素 |

### 5.3 我特意去证伪但没证成的三条

1. "`isKernelSuAvailable` 会把未授权 root 判成未安装" → **不成立**：判据只问内核 MANAGER 位与版本号，与 su 授权状态无关（§4.1）。但"管理器身份未确立"这一子情形会误显示，标了 **需运行验证**。
2. "门控会把已安装用户挡在外面" → **不成立**：5 页门控在 `viewModel()` 之前 return，但判据为真时直接走原逻辑，未改动已安装路径（逐页对比了 `if` 之后的第一行）。
3. "`error = loadError` 会让错误态永久粘住列表" → **不成立**：成功路径 `loadError` 为 null，会覆盖清空（`ModuleViewModel.kt:272-277`）。

### 5.4 编译 4 条警告的判读

- 2 条 `Icons.Rounded.MenuOpen` 废弃：`ColorPaletteCoui.kt:159`、`ColorPaletteScreenLife.kt:116`。不影响功能，P3，随下次改动顺手改 `AutoMirrored` 版。
- 2 条 "never equal to null"：即 P2-2，死分支。

---

## 6. 反转检查（任务点 5）：随机挑 3 条"已修"，看 diff 是否真解决

| 抽查 | `git diff` 看到的 | 是"真解决"还是"换了个默认值" |
|---|---|---|
| A6 `HomeViewModel` | `- private val _uiState = MutableStateFlow(buildState())` → `+ MutableStateFlow(HomeUiState())`，`refresh()` 里 `+ runCatching { withContext(IO) { buildState() } }` | **真解决**：主线程 IO 这件事从构造期移走了。副作用是新引入 P1-1（全有或全无），已在 §5.2 登记 |
| A7 `BootCompletedReceiver` | 旧：`if (KsuCliKt.rootAvailable()) return;` 在 `try` 外 + 主线程；新：`goAsync()` + `new Thread` + `catch (Throwable)` + `finally { pending.finish() }` | **真解决**：主线程阻塞与"静态初始化失败"两条都改了。注意新代码把 `rootAvailable()` 换成了 `queryRootAvailable()`（会真探测），语义上是"用真值替代缓存初值 false"，方向正确 |
| B12-14 `KsuCli` 三个解析 | 返回类型 `Boolean`→`Boolean?`、`String`→`String?`，各自加 `runCatching` + `takeIf { isNotEmpty() }` + `!shell.isRoot → null`，调用方 `InstallScreen` 从"取默认值"改为"三处拦截 + `rootAvailable &&` 限定" | **真解决**：改的是类型与控制流，`"".toBoolean()` 那条路径已不存在。**不是**把 `false` 换成另一个默认值——调用点会真的阻断刷机 |

结论：3 条抽查全部为真实修复，未发现"改默认值凑绿"。

---

## 7. 门禁实跑记录（原始输出）

```
$ python3 $PKG/scripts/gates/gates.py emoji --root /workspace/MuSuNext
G01 emoji 作为图标                       PASS                    1/1 通过

$ python3 $PKG/scripts/gates/gates.py color --root /workspace/MuSuNext
G02 硬编码颜色                            FAIL  109

$ python3 $PKG/scripts/gates/gates.py filesize --root /workspace/MuSuNext
G03 单文件行数                            FAIL  9

$ python3 $PKG/scripts/gates/gates.py fontsize --root /workspace/MuSuNext
G06 字号种类（单文件）                        FAIL  2

$ python3 $PKG/scripts/gates/gates.py radius --root /workspace/MuSuNext
G07 圆角越界                             FAIL  26

$ python3 $PKG/scripts/gates/gates.py testdishonest --root /workspace/MuSuNext
G10 测试反作弊                            PASS                    1/1 通过

$ python3 $PKG/scripts/gates/gates_engineering.py --root /workspace/MuSuNext
合计：P0 62 · P1 5 · 命中门禁 6/32
```

### 7.1 判读（不许把 FAIL 写成"已知问题不阻塞"）

先做一次交叉验证，避免"数字大就是烂"的误判：

```
$ for g in color filesize fontsize radius; do python3 gates.py $g --root … | grep -E "\.kt:"; done
（无输出）
```

**G02/G03/G06/G07 的 146 处命中里，落在 `org/musu/next` 的 Kotlin 源码中是 0 处。** 全部落在：`manager/app/src/main/assets/webview/*.css`（代码高亮主题的固定色板与字号）、`muzygisk/webroot/*`、`website/landing/*`、`dirtyfrag/upstream/tools/trace_icon.py`。这些是**代码高亮/第三方 webroot/静态站点**，属于"渲染源码必须用固定色"的合理场景，且与本轮 20 条修复无交集。

| 规则 | 命中 | 落点 | 裁决 | 依据 |
|---|:--:|---|---|---|
| G02 硬编码颜色 | 109 | webview CSS 高亮主题 + dirtyfrag python + website | **不阻断本轮**，转视觉 owner 复核 | 已核实 0 处 `.kt`；上轮报告 §9.3 同一判定 |
| G03 单文件行数 | 9 | `markdown.css`/`markdown.js`/`repack_apk.py`/`website` 等，非 Kotlin | **不阻断**，登记 | 同批文件上轮已在案 |
| G06 字号种类 | 2 | `markdown.css`（9 种）、`website/landing/index.html`（15 种） | **不阻断**，转视觉 | 与 Coui 设计的 `CouiType` 无关，`.kt` 内 0 命中 |
| G07 圆角越界 | 26 | webview/webroot/website CSS | **不阻断**，转视觉 | `.kt` 内 0 命中；Coui 圆角走 `CouiRadius` |
| E21 上传未限大小/类型 | 7 | `dirtyfrag/upstream/*` 6 处 + `magica/AppZygotePreload.java:19`、`ui/webui/MimeUtil.java:70` | **判为误报**（保留上轮理由并复核）：`MimeUtil` 是 MIME 嗅探工具类本身，`SuFilePathHandler` 已做 canonical 前缀比对（`:115-123`）且 `E22 PASS` 互证 | 未删规则、未加全局 ignore |
| E29 敏感端点无限流 | 15 | 全部 `dirtyfrag/upstream/*` + webview 处理器 | **判为误报**：本地 App 的 WebView 资源处理器，不存在登录/短信/支付端点 | 同上 |
| E30 危险 HTML 注入 | 40 | `assets/webview/markdown.js`（`content.innerHTML = html`）、`muzygisk/webroot/js/**` | **不判为安全，也不计入本轮阻断**：见 §7.2 | 上轮已记录同一结论 |
| E32 跨文件重复代码 | 3（P1） | — | 登记 P2 | 四套风格同构必然重复，属设计选择 |

> 误报理由按纪律写在此表留档。规则代码归框架所有，本角色只判读，**未修改规则、未加全局 ignore**。

### 7.2 E30 的诚实结论（不糊弄过去）

- 真实存在的攻击面：模块描述（可来自远程 registry）→ `MarkdownContent` → `GithubMarkdown` → `markdown.js:172` `content.innerHTML = html`，**无 DOMPurify、无 sanitize**（`grep -rc "DOMPurify\|sanitize"` 全目录 0）。
- 但影响被两件事限住：`grep addJavascriptInterface` 全仓仅 3 处——`GithubMarkdown.kt:177`（只暴露滚动代理 `AndroidScroll`）、`WebViewHelper.kt:214-215`（模块 WebUI 的 `ksu` 桥，加载的是模块作者提供的 HTML，本身即 root 级代码）。**markdown 渲染页没有 root 桥**，XSS 后果限于界面伪造，不能直接提权。
- 它是 **0.0.13 既存**、本轮 20 条未触碰该文件（`git status` 里 `assets/webview/` 无改动）。
- 结论：**不计入 0.0.14 的阻断项，但必须单独立项**（§9 第 1 条）。是否愿意带着它发版，属于产品决策，不在我这一票否决的范围内——我的否决权只针对"本轮修的没修好"和"修出新 P0"。

---

## 8. 发版裁决

### 8.1 判定

| 裁决条件 | 结论 |
|---|---|
| 有任一 P0 未真正修好 | **无**（20/20 逐条读码确认，关键 4 条另做了"是否换默认值"的反转检查） |
| 有任一修复引入新 P0（误伤已安装用户 / 新崩溃点） | **无**。误伤方向我专门查了三条（§5.3），唯一真实缺口是"首页首帧显示 Unsupported"（P1-1），可自愈、不阻塞操作、不写数据 |
| 独立全量编译 | 连跑两遍 `--rerun-tasks`，**两次 `REAL_EXIT_CODE=0`**，BUILD SUCCESSFUL（22s / 21s），4 条警告均为 P2/P3 |
| P0 静态扫描 | emoji 0 / 裸 hex 0 / 空 catch 0 / when 穷举由编译期 0 条 non-exhaustive 警告兜底 |
| 工程门禁 | E 系列 P0 命中 62 处，**全部落在 dirtyfrag 第三方与 webview 资产**，判读见 §7.1，无一处是本轮 20 条的代码 |

**verdict: pass — 可以发版 0.0.14。**

### 8.2 为什么这次给 pass（与上轮 fail 的差别，一句话说清）

上轮 fail 的三类组合——刷机链路中途死且锁死页面、未安装态拿"看起来正常的错误值"去刷机、开机路径进程级污染——本轮**全部被改成了控制流层面的阻断**，而不是加日志、加提示。我用 `git diff` 抽查的 3 条都能看到这个性质。

### 8.3 发版后必须跟进（P1，修完才能发 0.0.15）

| # | 级别 | 位置 | 要改成什么 |
|:-:|:--:|---|---|
| 1 | P1 | `assets/webview/markdown.js:172` | 给 markdown 渲染加消毒（DOMPurify 或改用 restricted renderer），并单独立项审 `muzygisk/webroot/js/**` 的 40 处 innerHTML |
| 2 | P1 | `HomeViewModel.kt:51-56` | `buildState()` 拆成逐字段独立降级（或保留上次成功值），别让一处异常丢掉整份状态；同时给 `HomeUiState` 加 `hasLoaded`，首帧渲染骨架而不是"Unsupported" |
| 3 | P1 | `RootRequiredHint.kt:129/209/298/399` | 返回键给 `contentDescription`（或直接复用 `CouiTopBar` 的 `navigationIconContentDescription` 参数），并补 `role = Role.Button` |
| 4 | P1 | 需运行验证 | 实机确认"已装内核、管理器身份未确立"时是否显示"KernelSU required"；若是，应改为"去授权/切换管理器"引导，而不是"去安装" |

### 8.4 可带入 next（P2/P3，不阻断）

1. `HomeMiuix.kt:172` / `HomeCoui.kt:109` / `HomeMaterial.kt:132` / `HomeLife.kt:101`：组合体内裸调 `Natives.isFullFeatured()`，改为 `produceState`/`remember` 并把值往下传。
2. `KsuCli.kt:664` `isRootStateProbed()` 无消费者：要么接上（首帧不解锁 padding），要么删掉。
3. `ModuleLife.kt:135` / `ModuleCoui.kt:178` 的 `null -> Unit` 死分支；`ColorPaletteCoui.kt:159` / `ColorPaletteScreenLife.kt:116` 的废弃图标。
4. 四套模块页错误态判据统一（`ModuleMiuix.kt:513` 与另三套不一致）。
5. `HomeUtils.kt:24,27` 两处 `!!` 去掉。
6. `SettingsViewModel.kt:364-371` 的 EAGAIN 分支：若实测常发，建议把开关显示为"待重启生效"的第三态，而不是直接回显为开启。
7. 老问题仍在案：C-1/C-2 的 `remember`→`rememberSaveable`、C-4 的 stale profile 覆盖、`KsuCli.kt:317` 手写单引号统一成 `shellQuote()`。

---

## 9. 本轮复查的边界（必须写明，不许当成"已通过"）

**做了的**：独立全量编译（退出码 0）、6 条门禁命令 + E 系列实跑、4 项静态扫描、20 条逐条读码（读的是判断点上下游，不是只看关键字）、3 条 `git diff` 反转检查、JNI 侧核实 `isManager`/`version` 语义、新增文件字符串与 token 归属核对、5 套语言资源核对。

**没做的（不可当通过）**：

1. **没有真机/模拟器运行**。所有"会发生/不会发生"都是静态可判定项；§4.1 的 `isManager` 行为、EAGAIN 频率、ksud 空输出复现率均标「需运行验证」。
2. **没有截图**。375/834/1440 三断点、明暗两套、空/错/超长状态矩阵、暗色对比度——一个都没跑。**本轮 20 条里有 5 条（18/19/20 与四套风格相关）的最终观感必须靠人眼，静态通过不等于视觉通过。** 这条按纪律点名，不藏在附注里。
3. **没有跑 UI 门禁的浏览器侧部分**（`visual_metrics_check.py` / `dom_probe.py` 等面向 Web 产物的规则），本工程是 Compose，不适用，未执行。
4. **没有覆盖** `core/tasks/Payload.kt`（解析远程下载的任意 payload）、`profile/`、`dirtyfrag/upstream/**` 的深度审查，只做了模式扫描。上轮已把 `Payload.kt` 列为下一轮最该单独审的地方，本轮未推进。
5. **测试资产仍为 0 覆盖**：`ui/util/KsuCli.kt`、`ui/screen/flash/*`、`SuperUserRepositoryImpl`、`HomeViewModel`、`SettingsViewModel` 依旧没有测试。本轮 20 条修复**没有一条配了自动化用例**——这意味着这 20 条下次重构时可以被无声改回去，且没人会发现。这不是发版阻断项，但是 0.0.15 必须补的第一件事（最小三条回归见 §10）。

---

## 10. 本轮该沉淀的回归用例（规格来自本报告，不由开发自拟）

对着本轮修复写，谁改谁跑：

1. `FlashEffect` 在 `flashIt` 抛异常时必须回调 `FAILED`，且成功后不再回调第二次（对应 A1）。
2. `connectKsuService` 在 `onServiceConnected(null, null)` 时走失败分支不 NPE；不回调时 8s 内超时（对应 A2）。
3. `isAbDevice()` 返回空串 → `null`；`getDefaultPartition()`/`getSlotSuffix()` 空串 → `null`（对应 B12-14）。
4. `InstallScreen` 在 `rootAvailable=false` 且 `partitionScheme=Unknown` 时**不**拦截选文件安装（对应 B15 的"不误伤"那一半，比前半更容易被改坏）。
5. `ModuleViewModel.loadModuleList` 失败后 `error != null`，再次成功后 `error == null`（对应 C17 的残留问题）。

---

## 附：本报告涉及的关键行号索引（便于下一轮直接定位，不必重新搜）

| 主题 | 位置 |
|---|---|
| 刷机主流程 try/finally | `ui/screen/flash/FlashUtils.kt:204-248` |
| 旋转恢复报 FAILED | `ui/screen/flash/FlashUtils.kt:188-195` |
| 保存日志 IO + catch | `ui/screen/flash/FlashUtils.kt:257-283` |
| 刷机页返回键 | `ui/screen/flash/FlashScreen.kt:45-52` |
| RootService 超时与判空 | `data/repository/SuperUserRepositoryImpl.kt:37,146,157-176,190-192` |
| isRefreshing 复位 | `ui/viewmodel/SuperUserViewModel.kt:366,386-392,426-432` |
| shell lazy / 缓存 / ensureShell | `ui/util/KsuCli.kt:64-65,69-71,655-677` |
| installBoot 三处失败 + finally | `ui/util/KsuCli.kt:430-457,505-509` |
| 三个 null 语义解析 | `ui/util/KsuCli.kt:734-752,755-767,770-782` |
| 安装页拦截 | `ui/screen/install/InstallScreen.kt:100,157-161,283-296,318-319` |
| 首页 VM 初值与 refresh | `ui/viewmodel/HomeViewModel.kt:46,51-56,98-99` |
| 冷启动 install 挪 IO | `ui/MainActivity.kt:167-174` |
| isFullFeatured 状态化 | `ui/MainActivity.kt:361-367` |
| 开机接收器 | `magica/BootCompletedReceiver.java:28-41` |
| 未安装门控判据 + 四态 | `ui/component/RootRequiredHint.kt:69-73,95-101`（返回键 `contentDescription` 在 129/209/298/399） |
| 5 页门控 | `SuperUserScreen.kt:33`、`SafetyScreen.kt:89`、`SnapshotScreen.kt:32`、`SulogScreen.kt:34`、`BuiltinScreen.kt:41` |
| 模块错误态 | `ModuleUiState.kt:56`、`ModuleViewModel.kt:254-277`、`ModuleMaterial.kt:444`、`ModuleMiuix.kt:513`、`ModuleLife.kt:218`、`ModuleCoui.kt:264` |
| Snackbar 补挂 | `InstallScreen.kt:144-152,363-371`、`TemplateScreen.kt:67-76,194-196` |
| Coui 间距/顶栏 insets | `CouiTokens.kt:232`、`CouiTopBar.kt:50-51`、`LifeTopBar.kt:53-54` |
