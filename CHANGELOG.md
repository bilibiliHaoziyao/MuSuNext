# Changelog

All notable changes to MuSu Next will be documented in this file.

## [0.1.4] - 2026-12-26

### Added
- **安全页新增「安全总览」卡片**：一屏汇总 SELinux 状态（Enforcing / Permissive / 被禁用 / 未知，Permissive 或被禁用高亮橙色警告并提示策略未强制执行）、Root 授权应用数量（`getSuperuserCount`）、Root 审计开启状态与内核 `dropped` 日志丢弃累计条数、环境暴露面最近检测结果（点击直达环境检测），附「防护状态良好 / 存在风险项」风险横幅与手动刷新按钮
- **安全页新增「防护开关速控」卡片（6 个高敏感开关就地控制）**：内核卸载模块、SELinux 隐藏、默认卸载模块、ADB Root、限制 Shell Root 仅限 ADB（`shell_su_adb_only`）、自动提权（`auto_jailbreak`）。完全复用设置页同一套 `SettingsViewModel` / `SettingsRepository` 读写与落盘逻辑（保留 `supported` / `unsupported` / `managed` / `forced` 状态门控与 `SELinux hide` 的 `-EAGAIN` 需重启语义），与设置页双向一致
- **自动提权安全警示与二次确认**：开启自动提权前弹出风险确认对话框，关闭则立即生效；开启状态下显示橙色风险警示卡（说明 Permissive SELinux 下开机经 Magica 自动提权的风险）；非 late-load 模式下开关禁用并明确提示「仅 late-load 模式可用」
- COUI 与 Material 两套界面同步实现上述总览与开关卡片，新增 17 个多语言词条（英 / 简中 / 繁中台 / 繁中港 / 日）；版本升级至 `0.1.4`（`versionCode 24`）

## [0.1.3] - 2026-12-26

### Fixed
- **修复模块页色彩异常（黑炭按钮 / 蓝底蓝字 / 发黑分割线）**：根因为 COUI 预置低透明度色槽（`secondaryContainer` 8% 黑、`secondary` 15% 蓝、`outline` 15% 黑）被 `.copy(alpha = ...)` 直接替换透明度（变成 80% 黑、60% 蓝、50% 黑）。统一改用官方不透明槽位 `secondaryButton` / `secondary` / `primaryText` / `primary` / `onPrimary` 与默认 `HorizontalDivider`；模块卡片「执行 / 卸载」胶囊与圆形图标按钮关闭 `IconButton` 默认玻璃材质层（`material = false`），消除无离屏背景提供者时的黑炭色混合块
- **同类配色问题全量排查修复**：模块仓库徽章与详情按钮、超级用户标签（Root / 卸载 / 普通）、模板、App 配置 UID/USER 标签、安全中心、调色板强调卡、主页工作正常卡片与 LKM 标签、SELinux 输入错误边框、警告卡片（`containerRed` / `containerOrange` + 高对比文字）统一使用官方色槽
- **修复搜索取消后被自动焦点回弹重新展开、收起后点胶囊无响应**：`focusManager.clearFocus()` 触发 Android 根焦点重分配使焦点回到输入框（`onFocusChanged` 重发 `onExpandedChange(true)`），同时焦点残留导致再次点击不触发焦点变化；新增收起防回弹保护与收起态点击胶囊直接展开（不影响真实触摸与键盘）

### Changed
- **“换皮没换骨”伪 COUI 组件全面替换为官方组件并删除自绘实现**：
  - 删除自绘 `SuperSearchBar.kt`（`SearchBox` / `SearchPager` / `SearchBarFake`），模块、模块仓库、SU 日志、超级用户四页迁移至官方 `TopAppBarSearchBar` + `TopAppBar.searchState` + `topAppBarSearchContent` / `topAppBarSearchResults`，搜索提示文字补全五语言资源
  - 删除自绘 `EditText.kt`，App 配置名称、脚本参数、模板编辑器输入项改用官方 `InputPreference`（错误提示走官方 `errorMessage` 槽位）
  - 删除自绘 `DropdownItem.kt`，App 配置、模板、重启菜单下拉项改用官方 `DropdownImpl`
  - `ScaleDialog` / `SuperEditArrow` 数值弹窗改用官方 `OverlayInputDialog` + `DialogButtonBarAction`（含范围与整数校验）
- 版本号升级至 `0.1.3`（`versionCode 23`），0.1.2 正式版正常保留

## [0.1.2] - 2026-12-26

### Fixed
- **修复「界面风格」下拉出现两个 COUI**：选项列表由误写的 3 项改为严格 2 项（COUI / Material），索引与 `UiMode` 对齐
- **修复点击 Material 立即闪退（`NoClassDefFoundError: DynamicScheme$Platform`）**：彻底移除停更的 `material-kolor:5.0.1`，显式使用 `material-color-utilities:6.1.0` 直接构建 Material3 `ColorScheme`；同步修复 COUI 主题取色页内残留的 `rememberDynamicColorScheme` 崩溃调用
- **修复多处弹窗宿主被破坏导致的弹窗异常**：删除 11 个 `*Coui.kt` 中的空 `popupHost = { }`；Module / ModuleRepo / Sulog / SuperUser 四页不再将 `SearchPager` 占用 Scaffold `popupHost` 参数，改为外层 `Box` 顶层浮层

### Changed
- **关于页按官方 COUI 重做**：`Scaffold` + `SmallTopAppBar` + `AppInfoPreference` + `Card` + `CardListGroup` + `ArrowPreference`，移除旧视差/自绘模糊与硬编码色值
- **自定义管理器名称弹窗 COUI 化**：COUI 模式使用官方 `OverlayInputDialog` + `DialogButtonBarAction`，Material 模式保留 M3 AlertDialog
- `PaletteStyle` 改为项目内枚举（名称与顺序保持持久化兼容），撤下 v0.1.1 正式包

## [0.1.1] - 2026-12-26（已撤回，请使用 0.1.2）

### Removed
- **移除 Life Design 与旧版自绘 COUI（Beta）设计语言**：删除两套分支的全部页面、组件、主题与入口（113 个专属文件），清理 38 处界面分发器；设置页「界面风格」由四选一收敛为二选一
- 移除 Miuix 品牌标识与 `top.yukonga.miuix.kmp` 依赖

### Changed
- **原 Miuix 分支全量迁移至官方 COUI 2.3.0**：`io.github.suqi8.coui.kmp`（`coui-ui` / `coui-preference` / `coui-icons` / `coui-nav` / `coui-blur`）；按官方 AI 指南对齐 `COUITheme` 色槽与文本样式、`Scaffold` + `Overlay*`、设置页 `PreferenceCategory + Card + CardListGroup`、材质模糊与 WebUI 配色
- `UiMode` 收敛为 `Coui` / `Material`，`fromValue()` 将旧 `miuix` / `life` / 旧 `coui` 归一到官方 COUI，`SettingsRepositoryImpl` 读取后自动回写，老用户升级无感
- 角标与导航适配 COUI 2.3 API（`badge: Int?`、`BadgeBox`、`NavigationRailDisplayMode`）；`rememberLayerBackdrop(backgroundColor = ...)` 与 `rememberContentReady()` 适配 2.x 行为差异
- Pager 手势工具从 Miuix 0.9.4（Apache-2.0）本地移植至 `org.musu.next.ui.util`，移除对库内 internal API 的调用
- 官网四语言界面风格文档、首页与 FAQ 同步更新；新增 `docs/release-notes-0.1.1.md`

## [0.1.0] - 2026-12-26

### Added
- **同步上游 KernelSU v3.3.2**（内核、UAPI 与 ksud）：
  - UAPI 版本升级至 **v7**：新增 UID policy 快照与变更通知接口（`GET_UID_POLICY_SNAPSHOT`、`GET_UID_POLICY_EVENT_FD`）
  - 音量上键触发 **fastbootd 救援**（动态分区设备开机可经 fastbootd 恢复）
  - late-load 模式切入 init 挂载命名空间；late-load 下禁用 ksud execve 钩子
  - 内核 `sepolicy` 补丁强制校验 SELinux `LOAD_POLICY` 权限；非导出 SELinux 符号经 kallsyms 解析
  - 修复 `android17-6.18` KMI 的 `ANDROID_GKI_VFS_internal` 命名空间导入

### Removed
- **移除内建 MuMount 和 MuZygisk**：删除 ksud `builtin` 子命令、管理器「内置组件」页面与设置入口、内嵌 payload 及冲突阻塞逻辑。挂载与 Zygisk 改由用户按需安装外部 metamodule / Zygisk 模块（模块机制与通用冲突提示保留），APK 体积随之缩小

### Changed
- 安全加固：安全模式下禁止安装模块；`disable_module` 与 `clear_config` 校验模块 ID 合法性
- ksud 开机释放二进制时，目标文件已存在则跳过解压；升级 `zip`（8→9）与 `prop-rs-android`
- 动态管理器 ioctl 号因上游新增 `CHECK_FASTBOOTD`（23）而迁移至 **26**（需内核模块与 ksud 同步更新到 0.1.0）
- 官网迁移至「慕苏.慕寒.cn」，同步 0.1.0 文档与移除内建说明

## [0.0.14] - 2026-12-01

### Added
- 新增第四种界面风格 **COUI（Beta）**：ColorOS 17 视觉，亮蓝主色 `#0080FF` + 24dp 大圆角成组卡片 +
  三级标签灰阶，全量 19 页覆盖（含对话框、底部导航、WebUI），与 Miuix / Material / Life Design
  同级独立。COUI 由 Compose Foundation 自绘，不引入第三方组件库，配色全部走 `CouiTokens` 单一来源；
  切换风格不改写主题模式，四套风格互切不会丢 ColorMode 状态
- 新增「即使未安装 MuSu Next 也能进入设置页」：界面风格切换、主题、语言、关于、发送日志等
  无需 root 的选项在未安装态照常可用；需要 root 的分区（模板、内置组件、快照、高级）隐藏，
  不显示假状态、不伪造成功回执
- 五个需要内核的页面（超级用户、安全审计、快照、Sulog、内置组件）在未安装时显示「未安装 MuSu Next」
  说明与安装入口，替代此前的空白页与误导性空态

### Changed
- 设置页界面风格选择器由三段改为四段
- COUI 页面左右留白统一为 16dp（与 Life/Material 对齐），四套风格互切时内容不再横向跳动
- Life Design 与 COUI 顶栏适配状态栏，标题不再与系统时钟、挖孔重叠

### Fixed
- 刷机流程补异常兜底：镜像读取失败、临时文件创建失败等不再导致进程闪退；失败时正确回到可返回状态，
  不再把用户锁死在刷机页
- 修复旋转屏幕后刷机状态永久停在「刷机中」
- 修复超级用户页 RootService 绑定失败时的空指针闪退，以及无超时导致的永久转圈
- 修复冷启动在主线程创建 root shell 可能触发的 ANR（shell 改为延迟初始化 + IO 预热缓存）
- 修复镜像流读取失败时生成 0 字节 `boot.img` 仍传给 ksud 的问题
- 修复 A/B 设备判定、默认分区、槽位后缀在 ksud 无响应时返回空值被当作合法值的问题，现改为「未知」
  并阻止继续，避免把 boot 镜像写到错误槽位
- 修复 SELinux 隐藏开关写入失败时仍显示「已开启」并持久化未生效配置
- 修复模块列表读取失败被显示为「暂无模块」，现渲染具体原因与重试入口
- 修复 Life / COUI / Material 下安装页与模板页的操作提示静默（Snackbar 宿主未渲染）
- 修复 Life Design 与 COUI 风格下进入二级页面（关于、安装、快照、模板等）时页面背景透明，
  下层设置页内容直接透出、两层界面叠在一起的问题；导航层统一补齐页面底色，后续新增页面不会再漏

## [0.0.13] - 2026-11-30

### Added
- 新增第三种界面风格 **Life Design（Beta）**：官网科技深蓝视觉，深墨蓝底 + 青绿点缀 + 等宽数字，
  全量 19 页覆盖（含对话框、底部导航、WebUI），与 Miuix / Material 同级独立，设置内三段选择器随时切换
- Life Design 不基于 Miuix 或 Material3 外观组件，由 Compose Foundation 自绘，配色全部走
  `LifeTokens` 单一来源；切换风格不改写主题模式，三种风格互切不会丢 ColorMode 状态
- MuZygisk、MuMount 名称后加 **（Beta）** 标记，App 内置组件页标题与官网特色功能文档同步

### Changed
- 设置页界面风格选择器由两段改为三段，标签改用字符串资源（随语言本地化）
- 补齐繁体中文、日文缺失的 `settings_ui_mode` 相关文案

## [0.0.12] - 2026-11-27

### Hotfix · build 13（2026-11-30）

- 修复「禁用冲突模块并重启后，MuZygisk / MuMount 开关仍打不开」：冲突探测此前把带 `disable` 标记的模块
  也算作占用方，模块文件留在盘上就一直报冲突。现在禁用或待删除的模块不再参与 Zygisk 实现方与元模块判定，
  指向已禁用模块的 `/data/adb/metamodule` 软链也不再拦截
- 新增 S6 冲突态「强制开启」逃生口：开关下方出现按钮，先弹警告确认框（写明冲突模块名与版本、可能导致
  无法开机或模块失效），确认后执行 `ksud builtin enable <id> --force`。强制状态写进 `state.json`，
  重启后仍常驻警告卡；`ui_state` 不再因旧冲突返回 `blocked`，保证开关随时可以关回去
- `--force` 不越过 safe mode 与环境不支持检查；退出码与 JSON 错误码保持原有契约

### Fixed
- 移除首页"内嵌 LKM 有可用更新"提示：该判定用内核版本与管理器版本号比较，二者恒不相等导致提示
  常驻，且点击只跳到安装页并无真正的 LKM 更新流程，属误导提示，直接移除
- 修复 MuZygisk 实现方误判：`zygisk/<abi>.so` 是所有 Zygisk 模块（LSPosed 等使用方）的通用约定，
  此前被当作"另一个 Zygisk 实现"而拦截/灰显。现仅当模块使用已知 provider id（zygisksu、
  rezygisk）或自带 daemon 二进制（zygiskd*/zygisk-ptrace*）才算实现方并拦截；使用方模块放行
  - 拦截/灰显/安装检查三处判据统一收敛，A3 运行进程判据保留
- 修复禁用 Zygisk 模块无效（须卸载才生效）：zygiskd 仅在开机读一次模块列表，运行期写入的
  `disable` 不会被反映。现于 zygote 重启时按 `disable` 剔除模块并重建索引，软重启/zygote 重建后
  禁用即生效，无需卸载；完整重启路径本就读取 disable，行为不变

## [0.0.11] - 2026-11-27

### Fixed
- 修复"直接安装"从其他 KernelSU 系管理器（如 BakaSU）转换后设备无法开机：boot-patch 此前把
  已被旧方案 patch 过镜像里的 `/init` 盲目改名为 `/init.real`，覆盖掉原厂 init——刷入后开机
  会先加载 musu.ko 再 exec 旧方案 ksuinit，后者再次 insmod 旧方案内核模块，两套内核态 root
  共存导致 panic 变砖。现改为原位转换：保留 `/init.real`（原厂 init）、覆盖 `/init` 为本
  ksuinit、清除旧方案注入的 ramdisk 根目录内核模块与 ksu_config，确保开机只有 musu.ko 一套
  内核态

### Removed
- 移除 Home 一键越狱按钮与 DirtyFrag 界面（此前要求回滚）：删除入口按钮、路由、界面及五语言
  dirtyfrag 文案；late-load 模式标签、软重启保持、安装警告等越狱模式相关行为不受影响

## [0.0.10] - 2026-11-27

### Added
- 管理器应用内自更新：更新提示从跳转浏览器改为应用内下载、SHA256 校验并拉起系统安装器
  - 复用现有模块更新的校验下载链路（URL 白名单 + size + SHA256），校验值直接取自 GitHub Release asset 的 `digest` 字段，无需改动 CI
  - 新增 `DownloadCompletionAction.INSTALL_APK`，完成后经 FileProvider 转 content Uri 拉起安装器
  - 校验失败或网络异常时自动回退浏览器手动下载
  - 补齐 `REQUEST_INSTALL_PACKAGES` 权限与 `files-path` FileProvider 配置

### Fixed
- 修复版本检测失效：原正则 `v(.+?)_(\d+)-` 匹配上游 APK 命名，与本仓库 `MuSu_Next_0.0.9_9-release.apk` 不符，`hasUpdate` 恒为 false、更新提示从不出现；改为兼容两种命名并提取 sha256/size

### Tests
- 新增 `ManagerAssetParserTest`（4 项），覆盖 MuSuNext/上游命名、digest 有效/无效

## [0.0.9] - 2026-11-26

### Added
- 恢复 GKI image-mode 支持（从 KernelSU 上游 v3.3.1 经本仓库 082c2b8 完整恢复，非重写）
  - ksud：加回 `--kernel`/replace-kernel 分支、`ensure_gki_kernel()` 门禁、`parse_kmi_from_kernel()`、`choose_boot_partition(kmi, is_replace_kernel, partition)` 三参签名、`replace_kernel` 调用链
  - `kernel/setup.sh`：整文件恢复 GKI 源码树集成脚本
  - manager：恢复 `isGKI()` 判定、GKI 模式警告卡、安装页 GKI 分支及五语言（简中/繁中/繁中HK/英/日）字符串
  - 官网：四语言恢复 GKI 安装章节与 non-GKI 集成指南
  - GKI 分支模块名统一为 `musu.ko`，与 0.0.8 现有 LKM 分支及 manager 检测保持一致
- 只恢复 GKI：被裁剪的其他十余种语言保持删除态，四语言范围不变

### Note
- 该 GKI 代码源于 MuSuNext 初始 fork（096152e）时的上游 v3.3.1 品牌化产物，与上游逐行仅差品牌文案

## [0.0.8] - 2026-11-25

### Added
- 内置 DirtyFrag 一键越狱（CVE-2026-43284 页面缓存漏洞，重启即失效的临时 root）
  - Home 越狱按钮改为常驻，点击进入原生 Compose 越狱界面，替换原 KernelSU late-load 入口
  - 界面含 KMI/内核兼容性检测、风险说明（重启即失效 / setenforce permissive / 重复点击内核冲突）、风险二次确认；仅兼容时可一键越狱，70 秒窗口防连点，不显示百分比进度
  - 锁定版 DirtyFrag 作为**独立 GPL-2.0-only APK** 内置于 assets，首次使用释放安装、无桌面图标，通过进程边界与管理器交互；SU 管理器锁定为 MuSu Next（org.musu.next），一键跑完整漏洞链
  - ksud 新增 `dirtyfrag stage/detect/run/status` 子命令，stdin/stdout 单 JSON；detect 为兼容性唯一数据源，run 以 client_request_id 去重，状态按 boot 生效
  - 真源码真载荷：fork 官方 v1.18（commit 3bad3cd6）到独立仓库 `MuSuNext-DirtyFrag`，构建真 APK + 8 个真 ko，SHA256 / ELF / 签名校验通过
  - GPL 合规：DirtyFrag 独立源码树 + LICENSE/NOTICE/SOURCE.txt/patches，与本体 GPL-3.0 为纯粹聚合，不混合源码（详见 docs/specs/dirtyfrag.md）

### Changed
- 版本号升至 0.0.8 (code 8)

## [0.0.7] - 2026-11-24

### Added
-快照备份与恢复：一键备份模块开关、Root 授权名单与内建组件状态，换机/刷机后可恢复
  - `ksud snapshot create/list/restore/delete`，tar.gz 归档存于 `/data/adb/ksu/snapshot/`
  - 恢复前自动创建 `.pre-restore` 快照，二次确认 + 提示完整重启
- 环境检测（「安全」Tab）：以**未授权 UID 视角**探测检测方实际能看到的 root 痕迹
  - 降权 fork 探针，检查 su 二进制、/data/adb 可见性、模块挂载、进程、SELinux、property 等
  - 三态结果（已暴露/干净/未验证），降权失败明确报错，绝不返回伪造的"全部安全"
  - 只覆盖本地静态痕迹，不保证通过 Play Integrity 或服务端风控
- 「安全」Tab 重构为入口页，下设「Root 审计面板」与「环境检测」两个子页
- 官网新增快照备份、环境检测四语言文档

### Fixed
- 修复 ksud 交叉编译失败：snapshot/envcheck 的 Unix 系统 API（flock、fork/setuid、from_raw_fd 等）缺平台隔离，导致 Android/Windows 目标编译报错；现按 cfg(unix) 分流，非 Unix 平台保留子命令并返回结构化「不支持」错误
- 官网四语言文档修正过期表述：旧文沿用上游「MuSu Next 没有内置 Zygisk」「必须安装元模块才能挂载」的说法，与 0.0.6 起已内建 MuZygisk / MuMount 的事实矛盾；现统一改为「内建但默认禁用、在设置中开启、与第三方实现互斥」，涵盖 FAQ、模块/安装/元模块/与 Magisk 对比指南

### Changed
- 版本号升至 0.0.7 (code 7)

## [0.0.6] - 2026-11-24

### Added
- 内建 MuZygisk：基于 ReZygisk fork 的内建 Zygisk 实现，默认禁用
  - 不在模块列表显示，仅在「设置 → MuZygisk」中用原生界面（非 WebUI）管理，页面顶部为总开关
  - 与设备上的其他 Zygisk 实现硬互斥：已有其他实现时开关置灰并点名冲突对象；MuZygisk 开启后其他实现也无法启用
  - 开启后需完整重启生效；以 AGPL-3.0-or-later 单独授权，见 `muzygisk/`
- 内建 MuMount：基于 Hybrid Mount 的内建元模块，默认禁用
  - 同样不在模块列表显示，在「设置 → MuMount」中用原生界面管理，顶部总开关
  - 与其他元模块互斥，规则与 MuZygisk 一致；可与 MuZygisk 同时开启
  - 打包上游完整载荷（overlay / magic / vfs 三后端及内核模块），GPL-3.0-only
- ksud 新增 `builtin` 子系统与 `ksud builtin list/status/enable/disable/detect/reset/apply` 命令：状态唯一真源、幂等载荷解压、互斥探测、开机编排与失败降级
- 官网「特色功能」新增 MuZygisk 与 MuMount 四语言文档

## [0.0.5] - 2026-11-23

### Added
- 新增底部「安全」Tab（位于底部栏中间）：Root 访问审计面板
  - 审计状态卡片：显示 sulog 记录是否启用，未启用时一键开启
  - 按应用聚合统计：每个应用（comm/exe）的 Root 请求次数、最近调用时间，以及 root execve / sucompat / ioctl 授权三类事件的分类计数
  - 快捷入口跳转完整 SU 日志页查看逐条记录
  - Material 与 Miuix 双主题适配；桌面横屏侧边栏同步加入「安全」入口

## [0.0.4] - 2026-11-23

### Changed
- 应用图标换成新形象，图形内容按画布 75% 居中收边，主体更饱满、四周保留均匀留白
- 图标统一为圆角矩形：桌面图标、启动页、关于页三处形状一致
- 修复系统层把图标裁成圆形/方形的问题：桌面移除自适应图标遮罩，直接使用圆角矩形位图；启动页改用在圆形安全区内完整显示的圆角矩形图标，并去掉原来的圆形底色
- 启动页图标由原来的 KernelSU 方角描边矢量动画换成新形象的圆角矩形位图
- 关于页图标改用新形象；Miuix 主题不再把图标单色化，保留原本配色
- 官网同步换图标：`logo.png`（分享卡片 192px）与 `favicon.ico`（16/32/48 多尺寸），导航与浏览器标签一致

## [0.0.3] - 2026-11-23

### Fixed
- 「下载 boot 并修补」报 `write out new boot failed`：产物目录写不进去时整个修补白做。现在按顺序自动换位置——原路径 → `/data/media/0` 原始路径（绕开 FUSE 的 uid 限制）→ boot 镜像所在目录 → 临时目录，并把每次失败的路径和 errno 打进日志

### Changed
- 启动字符画由 `KernelSU` 换成 `MuHan`

## [0.0.2] - 2026-11-23

### Added
- 管理器内置全部 8 个 KMI 的 `musu.ko`：装完 APK 直接选 boot 修补，全程无需联网下载模块
- KMI 选择弹窗：显示内置模块数量，列表按 Android 版本排序，默认选中当前设备的 KMI
- `scripts/verify_apk_lkm.py`：从 APK 的 `libksud.so` 里检出实际内置的 `musu.ko`，发布前逐个 ABI 校验
- 官网新增两个在线工具：`/kmi` 内核模块匹配、`/verify` APK 签名校验（浏览器内解析 v2/v3 证书）

### Changed
- `ksud boot-info supported-kmis` 输出去重并按 Android 版本排序（原为资源遍历顺序）
- `getSupportedKmis()` 在内置清单读取失败时回退到编译期常量，弹窗不再空白
- CI 拦截半成品：ksud 打包时 ko 不足 8 个直接失败；repack 后再校验成品 APK
- 修复 `ddk-lkm.yml` 写死带空格的工作区路径，导致 `git config` 失败、Release 的 LKM 构建全红

## [1.1.0] - LKM-Only

### Removed（移除 GKI 支持）
- ksud：`boot-patch --kernel` 内核替换分支与 `ensure_gki_kernel` 门禁、`parse_kmi_from_kernel`
- kernel：`setup.sh`（GKI 内核源码树集成脚本）
- 管理器：GKI 工作模式警告卡与 `home_gki_warning`、`require_kernel_version_gki`、`select_file_tip_nogki` 字符串
- 文档：GKI 安装章节（installation 4 语言）、GKI 内核编译教程（how-to-build 重写为 LKM 指南）、非 GKI 集成教程（how-to-integrate-for-non-gki 整页下线）

### Changed
- 产品定位：主攻 LKM（可加载内核模块），不再提供 GKI boot 镜像安装方式
- `isGKI()` 更名 `isSupportedKernel()`；首页工作模式徽章内置模式显示 `Built-in`
- 应用语言精简为简体中文 / 繁体中文 / 英语 / 日语（README 与文档站同步）
- `boot_patch` 分区选择函数移除 `is_replace_kernel` 参数（LKM 注入恒为非替换路径）
- 修复误改的 4 处 git 依赖地址（`KernelSU2/*`）

### Preserved
- `ksud boot-patch`（LKM 注入主入口）、`boot-patch-v2`、`boot-restore` 及全部 CLI 命令
- `parse_kmi` / `get_current_kmi` / 分区选择等 LKM 公共设施
- `lkm_image.rs` 的 `GKI_ABI` 等 LKM 注入所需内核 ABI 常量
- CI 全部 LKM 构建链（`gki_defconfig` 为 LKM 编译必需步骤）

## [1.0.0] - Initial Fork

### Added
- 基于 KernelSU 的衍生版本：应用名、主题、图标文案为 MuSu Next
- 包名 `org.musu.next`（上游为 `me.weishu.kernelsu`）
- 签名证书 CN=MuSu Next（SHA256 `eeed9504…ead0`）
- 管理器关于页新增 B 站主页跳转（https://b23.tv/6UtmCB0）
- RELEASE.md：CLI 构建与发布指南

### Changed
- 内核签名校验值同步更新：`KSU_EXPECTED_HASH` / `KSU_EXPECTED_SIZE`
- AIDL 接口、JNI 函数名、Application 类名、资源名同步迁移到新包名
- 仓库外链统一指向 `bilibiliHaoziyao/MuSuNext`

### Preserved (compatibility contract)
- 保留 `/data/adb/ksu`、`ksud`、`KSU_*` IOCTL 等上游内核通信契约
- 保留上游公共服务地址（`modules.kernelsu.org` 等）
- 沿用上游 GPL-2.0 / GPL-3.0 双协议
