# MuSu Next 0.1.3 发布说明

本版本修复模块页在 COUI 下的按钮、标签与分割线色彩异常，并将残留的“换皮没换骨”自绘控件全面替换为官方 COUI 2.3.0 组件。签名与 0.1.2 一致，可直接覆盖安装；内核、UAPI 与 ksud 保持上游 KernelSU v3.3.2。

## 一、模块页色彩异常修复

### 根因
1. **预乘透明度色槽被 `.copy(alpha = ...)` 覆盖**：COUI 的 `secondaryContainer` 是 8% 黑（`0x14000000`）、`secondary` 是 15% 蓝（`0x260080FF`）、`outline` 是 15% 黑。Compose 的 `Color.copy(alpha = x)` 会**直接替换** alpha 而不是在原 alpha 上相乘，于是 `secondaryContainer.copy(alpha = 0.8f)` 变成 80% 深炭黑底，`secondary.copy(alpha = 0.6f)` 变成 60% 蓝底配蓝字，`outline.copy(alpha = 0.5f)` 变成深黑分割线。
2. **`IconButton` 默认材质玻璃层**：官方 `IconButton` 默认开启材质玻璃效果（`ColorDodge` / `Luminosity` 混合），在卡片内缺少离屏背景提供者时，圆形 WebUI / 卸载按钮会画出黑炭色玻璃块。

### 修复方式
- 模块卡片：「卸载 / 执行」使用官方不透明按钮槽 `secondaryButton` + 图标 `labelPrimary`（并设 `material = false`）；「更新」按钮使用 `primary` 蓝底 + `onPrimary` 白字白图标（`material = false`）；META 标签使用 `secondary` 浅蓝底 + `primaryText` 主题蓝字；分割线恢复官方默认 `HorizontalDivider`。
- 同步排查并修复同类问题：模块仓库徽章与详情页按钮、超级用户标签、模板、App 配置 UID/USER 标签、安全中心、调色板强调卡、主页状态卡与 LKM 标签、SELinux 输入框错误边框、警告卡片（红/橙官方容器色）。

## 二、伪 COUI 控件“换皮换骨”

删除 3 个自绘伪组件文件（共约 590 行）：
- **`SuperSearchBar.kt`（`SearchBox` / `SearchPager` / `SearchBarFake`）**：模块、模块仓库、SU 日志、超级用户四页全部迁移至官方 `TopAppBarSearchBar` + `TopAppBar.searchState` + `topAppBarSearchContent` / `topAppBarSearchResults`；空搜索时显示官方提示文字（中简/中繁港/中繁台/英/日五语言新增 `search_hint`）。
- **`EditText.kt`**：App 配置名称、脚本参数、模板编辑器输入改用官方 `InputPreference`（含官方 `errorMessage` 错误提示）。
- **`DropdownItem.kt`**：App 配置、模板、重启菜单下拉项改用官方 `DropdownImpl`。
- 数值输入弹窗（媒体音量百分比 `ScaleDialog`、整数编辑 `SuperEditArrow`）改用官方 `OverlayInputDialog` + `DialogButtonBarAction`。

## 三、搜索交互缺陷修复（测试实测捕获）

在 Robolectric 真渲染点击测试中发现官方 `InputField` 在我们的受控 `SearchStatus` 下有两个交互问题，已在封装层 `CouiTopSearchBar` 内修复：
1. **取消后被焦点回弹重新展开**：收起时 `focusManager.clearFocus()` 触发 Android `View.clearFocus()` 的根焦点重分配，焦点回到仍处于 `enabled` 的搜索输入框，`onFocusChanged` 再次回调 `onExpandedChange(true)`。
2. **收起后再点胶囊打不开**：上述焦点回弹使输入框残留焦点，API 28+ 下重复点击已聚焦的 `BasicTextField` 不再产生焦点变化回调。

修复后保证：取消 / 系统返回立即收起且不重展开，用户真实触摸胶囊立即展开并弹出键盘。

## 四、验证与产物说明

- 单元测试：`CouiSmokeTest` 9 项 + 新增 `CouiV013RegressionTest` 5 项（浅色/深色主题下模块按钮 WCAG 对比度 ≥ 7.0 断言与真实点击回调、搜索展开/输入/取消/触摸重展开/系统返回、官方下拉与输入项、两个数值弹窗）共 **14/14 通过**。
- 本地完成 `assembleRelease` 正式签名构建与 `apksigner` 证书一致性校验；不发布任何 debug APK。
- GitHub Actions `release.yml` 在 tag `v0.1.3` 上执行全流程构建并签名，Release 内所有 APK 均为同一正式签名、非草稿、非预发布。
