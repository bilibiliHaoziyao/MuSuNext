# MuSu Next 管理器代码全面审查 — 总览

> 审查日期：2026-12-01
> 范围：`manager/app/src/main/java/org/musu/next`，384 个 Kotlin 文件 / 68,818 行
> 方法：三路专家并行审查（架构 / 设计 / QA），各维独立取证，每条问题必须给 `文件:行`
> 原始报告：`01-architecture.md`（854 行）、`02-ux.md`（519 行）、`03-qa.md`（444 行）、`04-verify.md`（367 行）

---

## 一句话结论

**查出 67 条问题（P0 22 / P1 34 / P2 11），其中 20 条 P0/P1 已在 0.0.14 发版前修复并通过独立复验（20/20 ✅）；剩余 47 条记录在案，发版后按优先级处理。**

---

## 三条被审查推翻的预判（方法论修正）

审查的第一价值不是确认已知，而是**纠正错的前提**。三路专家独立指出同一件事：

| 我们的预判 | 实际情况 | 为什么重要 |
|---|---|---|
| 未安装时调 JNI 会抛 `UnsatisfiedLinkError` | `libkernelsu.so` 随 APK 打包，无内核时 `ioctl` 返回 -1，native 函数退化为 `false`/`0`/`""` | 不存在"未安装必崩"，真正危险的是**静默错误值被当成真实状态去做刷机决策** |
| 19 个页面 | `Routes.kt` 实际定义 **21 个** destination（4 个路由复用同一 pager 入口） | 覆盖矩阵按 21 页做，不抽样 |
| `BuiltinViewModel` 缺兜底 | 它是全项目**唯一带超时**的 ViewModel（`withTimeoutOrNull` + `fold` + `mapCatching`） | 避免误伤，也说明"哪里该补兜底"有现成范本 |

---

## 已修复（20 条，全部通过独立复验）

### 崩溃与卡死（8）

| # | 问题 | 位置 | 后果 |
|---|---|---|---|
| 1 | 刷机主流程全程无 try，失败态缺失 | `FlashUtils.kt` | 刷机中途闪退 + 用户被锁死在刷机页（返回键被吃） |
| 2 | 旋转屏幕永久停在"刷机中" | `FlashUtils.kt` | 协程不再重启，无法退出 |
| 3 | RootService binder null 强转 | `SuperUserRepositoryImpl.kt` | 进超级用户页直接 NPE 闪退 |
| 4 | RootService 绑定无超时 | `SuperUserRepositoryImpl.kt` | 永久转圈，且拖死首页预加载 |
| 5 | 冷启动主线程建 root shell | `KsuCli.kt` + `MainActivity.kt` | 已装未授权设备上 su 弹框等待 → ANR |
| 6 | `HomeViewModel` 构造函数跑 shell | `HomeViewModel.kt` | 冷启动主线程被 3 类 shell 命令堵住 |
| 7 | 开机广播同步建 shell | `BootCompletedReceiver.java` | 广播超时 + 可能 ANR |
| 8 | 保存日志主线程写磁盘 | `FlashUtils.kt` | 无存储权限时点"保存日志"闪退 |

### 数据安全（4）

| # | 问题 | 位置 | 后果 |
|---|---|---|---|
| 9 | 镜像流读取失败生成 0 字节 `boot.img` 仍传给 ksud | `KsuCli.kt` | 用户以为刷了自己的镜像，实际传空文件 |
| 10 | `isAbDevice()` 空输出被当 `false` | `KsuCli.kt` | A/B 设备被判非 A/B → 可能写错槽 → 刷完不进系统 |
| 11 | `getDefaultPartition()` 空串拼进命令 | `KsuCli.kt` | `--partition ` 空参数，行为不可预判 |
| 12 | `getSlotSuffix()` 空串当合法槽位 | `KsuCli.kt` | 同上 |

### 状态正确性与体验（8）

| # | 问题 | 位置 | 后果 |
|---|---|---|---|
| 13 | SELinux 隐藏开关失败仍显示"已开启"并持久化未生效配置 | `SettingsViewModel.kt` | 谎报安全状态 |
| 14 | 模块列表读取失败显示"暂无模块" | `ModuleViewModel.kt` | 用户以为模块全没了，可能去重刷系统 |
| 15 | 未安装态 5 个 root 页白屏 / 显示"暂无审计记录" | 5 个 Screen | 未安装用户看到的是"坏掉的 App"而非"需要安装内核" |
| 16 | Life/COUI/Material 收不到操作提示（Snackbar 宿主未渲染） | `InstallScreen.kt` / `TemplateScreen.kt` | 安装失败、保存日志全部静默 |
| 17 | Life/COUI 顶栏压状态栏 | `LifeTopBar.kt` / `CouiTopBar.kt` | 标题与时钟/挖孔重叠（全仓 `statusBars` 零命中） |
| 18 | 四套左右留白 12/16/16/24 不一致 | 四套 token | 连点四次风格切换，内容横向跳 8-12dp |
| 19 | 首页首帧显示"不受支持" | `HomeUiState.kt` + 四套 Home | 慢设备上持续数秒的假状态 |
| 20 | `RootRequiredHint` 返回键缺 `contentDescription` | 新增文件 | 读屏用户听到"按钮"但不知是什么 |

### 修复方式的两处关键判断（值得记录）

- **`EAGAIN` 不是失败**：SELinux 隐藏写入返回 `-EAGAIN` 的真实语义是「配置有效，开机时由 `ksu_feature_apply_forced()` 重试」（内核 `selinux_hide.c:522`）。所以该分支**要落盘、要回显**，只是提示"需重启"，不能按失败处理。
- **非 root 设备答不出分区是常态**：不能因为 `getDefaultPartition()` 返回 null 就堵死"选文件安装"这条正常路径。只有「有 root 但 ksud 答不出」才拦截。

---

## 未修复（47 条，按优先级）

### P1 逻辑缺陷（待跟进，影响正确性但不崩）

| 问题 | 位置 | 说明 |
|---|---|---|
| root shell 三级回退到非 root `sh`，调用方不检查 `isRoot` | `KsuCli.kt` | 静默降权：以为在用 root 执行，实际是普通用户 |
| root 命令全程无超时 | `KsuCli.kt` | 建议统一 5s 超时 + `ShellTier` 抽象，是性价比最高的结构改动 |
| 设置页 6 个写操作失败零反馈 | `SettingsViewModel.kt` | 开关点了没反应 |
| 特性开关读取不检查命令成败 | `SettingsViewModel.kt` | 读失败被当成"未启用" |
| `downloadBoot` 用 `Shell.getShell()` 而非 `getRootShell()` | `KsuCli.kt` | 下载刷机走非 root shell |
| 模板读取失败返回空串喂 `JSONObject` | `TemplateViewModel.kt` | 抛 JSONException |
| `KsuIsValid` 在 Compose 函数体直接调 JNI | `KsuValidCheck.kt` | 每次重组都执行 |
| `Application.onCreate` 冷启动主线程重活 | `Application.kt` | 未安装态也照跑 |
| 首页 `buildState()` 一处抛异常丢整份状态 | `HomeViewModel.kt` | 建议分字段容错 |
| 解锁前启动的进程里 `okhttpClient` 未初始化 | `ModuleRepoViewModel.kt` | 用户解锁后首次进仓库页可能失败 |
| 一次进安装页并发 6 个 root shell 请求 | `InstallScreen.kt` | 串行 6 次往返，未安装时全返回空值 |

### P1 视觉缺陷（观感，不阻塞功能）

| 问题 | 位置 |
|---|---|
| COUI 与 Life 浅色下可分性弱（结构同序，只差主色与圆角） | `HomeCoui.kt` 等 |
| 四套图标族混用（Filled/Rounded/Outlined），COUI 契约要求 Outlined 达标率 11% | 全 19 页 |
| 设置页约 188 处非 4/8 刻度值（`13.dp`、`6.dp`） | 四套 Settings |
| 首页长文案溢出（指纹行在 375dp 下切两行再省略） | 四套 Home |
| Life 的四态选择器装不下「（Beta）」被截断 | `SettingsLifeSections.kt` |

### P2 屎山代码（结构性，建议发版后评估）

| 问题 | 规模 | 建议 |
|---|---|---|
| 巨型文件 | `ModuleRepoMiuix.kt` 1439 行、`ModuleRepoMaterial.kt` 1126、`ModuleMiuix.kt` 1073、`ModuleMaterial.kt` 1040、`KsuCli.kt` 779 | `KsuCli` 按职责拆 7 个文件（性价比最高）；页面巨型文件优先抽"列表 + 详情 + 对话框"三段 |
| 四套变体重复 | `ui/screen` 85% 代码是四套变体，Miuix/Material 之间逐字重复 34-53% | **不建议**参数化合并（会做出四不像）；建议抽"数据/动作层"共享，视觉层保持独立 |
| 死字段 | `SuperUserUiState.error` 写入但四套 UI 一个都没读 | 要么接上渲染，要么删掉 |
| 硬编码颜色/尺寸 | 散落各处 | 逐步收敛到 token |

---

## 审查方法说明（可信度依据）

- **每条问题都有 `文件:行`**，引用前都读过上下文（三份报告共 156+ 处行号引用）。
- **误报主动剔除**：UX 报告初稿有 3 处误判（`RebootListPopup`、`rememberConfirmDialog`、`UninstallDialog` 实际都是四分支分发器），核实后已删除，未留在报告里；QA 报告有 14 条误报排除表。
- **明确写了"没发现什么"**：如无 `GlobalScope`、无无上限重试、无无界 `while(true)` 轮询、所有网络 client 都有超时（`KsuCli.kt:583-589`）。避免过度报告。
- **复验不看声明只看命令**：QA 复验跑了**两遍独立全量编译**（`--rerun-tasks`，22s / 21s，两次 exit 0），静态扫描自己跑，随机挑 3 条已修项用 `git diff` 反转检查。

---

## 发版后建议的下一步

1. `KsuCli` 引入 `ShellTier`（root / 非 root 显式区分）+ 统一 5s 超时 —— 一次性消除"失败被抹成空值"的总根源。
2. 图标族统一（COUI/Life 用 Outlined，Miuix 用 Rounded，Material 用 Filled），加 CI 校验。
3. `SuperUserUiState.error` 接上渲染（现在写进去没人读）。
4. 巨型文件拆分，优先 `ModuleRepoMiuix.kt`（1439 行）与 `KsuCli.kt`（779 行）。
5. 四套变体的"数据/动作层"抽公共层，视觉层保持独立。
