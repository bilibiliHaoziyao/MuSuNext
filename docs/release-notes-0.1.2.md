# MuSu Next 0.1.2

正式版。**撤回存在严重界面缺陷的 0.1.1**，修复「界面风格出现两个 COUI」「切换 Material 即闪退」以及多处弹窗、取色页闪退问题，并将关于页与自定义管理器名称弹窗真正按官方 COUI 组件重做。

### 问题修复

- **界面风格出现两个 COUI**：设置页风格列表原硬编码了 3 项 `[COUI, Material, COUI]`，现严格收敛为 **COUI（默认）** 与 **Material** 两项，顺序与 `UiMode` 索引一致。
- **点击 Material 立即闪退**：根因是 COUI 2.3.0 传递依赖 `material-color-utilities:6.1.0`，而 `material-kolor:5.0.1` 在运行期仍引用 5.0.1 的旧 `DynamicScheme` 类（6.1.0 已将 `DynamicScheme` 移至 `dynamiccolor` 包），触发 `NoClassDefFoundError`。本版彻底移除已停更的 `material-kolor`，直接基于 6.1.0 取色 API 构建 Material `ColorScheme`，同时修复主题取色页（COUI 分支）内同样的崩溃调用。
- **多处弹窗点击异常/闪退**：移除 11 个 COUI 页面里的空弹窗宿主 `popupHost = { }`，恢复官方 COUI `Scaffold` 默认弹窗宿主；修正模块、模块仓库、SuLog、超级用户 4 个页面把自绘 `SearchPager` 塞进 `popupHost` 参数导致官方弹窗宿主被顶替的问题（`SearchPager` 移至外层顶层浮层）。

### 官方 COUI 化完善

- **关于页重做**：移除旧版视差背景、自绘模糊与硬编码色值，改用官方 `Scaffold` + `SmallTopAppBar` + `AppInfoPreference` + `Card` + `CardListGroup` + `ArrowPreference`，链接跳转走 `COUITheme` 色槽与官方交互。
- **自定义管理器名称弹窗**：COUI 模式下不再弹 Material3 `AlertDialog`，改用官方 `OverlayInputDialog` 与 `DialogButtonBarAction`；Material 模式保留 Material3 对话框。
- **配色偏好兼容**：自建同名 `PaletteStyle` 枚举与 6.1.0 `ColorSpec.SpecVersion` 对接，已保存的主题风格与取色规格字符串保持不变，升级不丢设置。

### 验证与升级须知

- 新增 Robolectric 界面冒烟回归测试 9 项（真实设置页风格下拉展开与切换、Material↔COUI 主题切换、关于页渲染与链接点击、COUI/Material 双模式自定义标题弹窗、调色板取色页渲染等），全部通过；正式包已在模拟器实测安装与启动。
- **撤回 0.1.1**：GitHub 上的 v0.1.1 Release 与远端标签已撤下，请勿继续使用 0.1.1。
- **安装包**：versionCode `22`，versionName `0.1.2`，正式签名与历史版本一致，可直接覆盖安装；不提供 debug 包。
- **内核模块**：本次仅修改管理器界面与主题取色，内核侧、UAPI 与 ioctl 与 0.1.0 / 0.1.1 一致，沿用已有内核模块即可。
