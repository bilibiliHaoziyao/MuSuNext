## MuSu Next 0.1.1

正式版。**移除 Life Design 与旧版自绘 COUI（Beta）**，原 Miuix 界面分支全量迁移至官方 [COUI](https://github.com/suqi8/coui) **2.3.0**——现在「界面风格」只剩 **COUI（默认）** 与 **Material** 两套，COUI 为纯正官方实现。

### 重点变化

- **接入官方 COUI 2.3.0**：`top.yukonga.miuix.kmp` 全量替换为 `io.github.suqi8.coui.kmp`（`coui-ui` / `coui-preference` / `coui-icons` / `coui-nav` / `coui-blur`），主题、色槽、文本样式、图标权重、导航与角标均按 COUI 2.x 官方契约对齐。
- **移除 Life Design 与旧版自绘 COUI（Beta）**：删除两套设计语言的全部专属页面、组件、主题与入口（共 113 个文件），设置项与界面分发收敛为 COUI + Material。
- **官方规范落地**：Scaffold 承载内容、颜色走 `COUITheme.colorScheme`、文字走 `COUITheme.textStyles`、设置页按 `PreferenceCategory + Card + CardListGroup`、材质模糊与 WebUI 配色同步对接 COUI 色槽。
- **Pager 手势工具本地化**：将 COUI 未包含的 `pagerGestureOverride` / `PagerNavigationSpringSpec` / `PagerGestureNestedScrollConnection` 从 Miuix 0.9.4（Apache-2.0）移植到项目内 `org.musu.next.ui.util`，保持侧滑返回与页面切换手感。

### 从旧版本升级须知

1. **不会丢设置**：旧 `ui_mode` 值为 `miuix`、`life` 或旧 `coui` 时，读取后自动归一到官方 COUI（`coui`）并回写；选过 Material 的用户保持不变。COUI 深色 / 浅色 / AMOLED 与 Monet 取色继续生效。
2. **内核模块无需更新**：本版只改管理器界面，UAPI、ioctl 与内核侧与 0.1.0 一致，沿用 0.1.0 的内核模块即可。
3. **安装包**：正式签名与历史版本一致，可直接覆盖安装；不出 debug 包。

### 版本与校验

- versionName：`0.1.1`，versionCode：`21`
- 包名：`org.musu.next`，签名证书与历史正式版一致，可直接覆盖安装
