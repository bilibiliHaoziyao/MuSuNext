# MuSu Next 0.1.4 发布说明

本版本在「安全」页新增 **安全总览** 与 **防护开关速控**，把原本散落在设置页深处的高敏感防护开关集中呈现并可直接控制。签名与 0.1.3 / 0.1.2 一致，可直接覆盖安装；内核、UAPI 与 ksud 保持上游 KernelSU v3.3.2。

## 一、新增「安全总览」卡片

打开「安全」页即可一眼看清当前设备防护态势，并提供手动刷新按钮（同时刷新开关配置、SELinux 状态、授权应用数与环境检测）：

- **整体风险横幅**：无风险项时显示官方绿底「当前防护状态良好」；存在任一风险项时切换为橙底「存在需要关注的安全风险项」。
- **四项核心指标（2×2 网格）**：
  1. **SELinux 状态**：Enforcing（强制执行）/ Permissive（宽容模式）/ 被禁用 / 未知；Permissive 或被禁用时该指标块高亮橙色并提示「SELinux 策略未强制执行」。
  2. **Root 授权应用数**：通过 `Natives.getSuperuserCount()` 读取当前拥有 Root 授权的应用数量（读取失败安全显示 `—`，不会崩溃）。
  3. **Root 审计状态与丢弃日志**：显示审计已启用 / 未启用，并汇总 sulog 中 `dropped` 事件的内核日志丢弃累计条数；丢弃数大于 0 时高亮橙色提醒。
  4. **环境暴露面结果**：直接复用环境检测的最新结论，点击该指标块即可跳转到环境检测详情。

## 二、新增「防护开关速控」（6 个高敏感开关）

在安全页直接控制以下开关，**与设置页共享同一个 `SettingsViewModel` / `SettingsRepository` 数据源**，因此两边状态实时一致、落盘方式完全一致：

| 开关 | 门控条件（与设置页一致） | 说明 |
|---|---|---|
| 内核卸载模块 | `kernelUmountStatus == "supported"` | `unsupported` / `managed` / `forced` 时禁用并显示对应原因 |
| SELinux 隐藏 | `selinuxHideStatus == "supported"` | 完整保留 `-EAGAIN` 返回时落盘并提示需重启生效的原语义 |
| 默认卸载模块 | 始终可用 | 应用画像「卸载模块」的全局默认值 |
| ADB Root | `adbRootStatus == "supported"` | 让 adbd 守护进程以 Root 权限运行 |
| 限制 Shell Root 仅限 ADB | `shellSuAdbOnlyStatus == "supported"` | 防止应用拿到 shell 权限后借 Shell 提权至 root |
| 自动提权（Auto jailbreak） | `isLateLoadMode`（仅 late-load 模式可开启） | 非 late-load 模式显示「仅 late-load 模式可用」，禁用点击不触发写入 |

## 三、自动提权风险保护

自动提权会在开机检测到 Permissive SELinux 时自动通过 Magica 提权，风险极高，因此做了专门保护：
- **开启前二次确认**：在「安全」页打开该开关会弹出确认对话框（说明提权机制、极高权限与自启动要求），用户确认后才写入；**关闭**则立即生效无需确认。
- **开启态常驻警示**：只要该开关处于开启状态，下方持续显示橙色风险警示卡（COUI 官方 `WarningCard` Notice 级配色）。

## 四、实现与验证说明

- **主题与组件规范**：COUI 分支使用官方 `Card` / `SmallTitle` / `SwitchPreference` / `WarningCard`，颜色全部走官方槽位（`secondaryButton` / `containerGreen` / `containerOrange` / `labelPrimary` / `labelSecondaryVariant` / `primary`），无 `.copy(alpha)` 覆盖预置透明度色槽，无玻璃材质黑块按钮；Material 分支同步提供 `TonalCard` + `SegmentedSwitchItem` 对应实现。
- **数据安全**：新增 `SafetyOverviewViewModel` + 可注入 `SafetyOverviewProvider`（复用项目现有 `getSELinuxStatusRaw()` 与 `Natives.getSuperuserCount()`），IO 协程内执行并捕获所有异常，SELinux 读取失败回退「未知」、授权数失败回退 `null` 不影响页面渲染。
- **测试验证**：新增 `CouiV014SafetyOverviewTest` 4 项 Robolectric 测试（纯函数与丢弃计数统计、ViewModel 正常与抛错容错、COUI 下 6 开关真实滚动与点击回调、门控禁用项点击零触发与风险态文案、Material 分支开关点击与 `forced` 禁用）；连同仓库原有测试全量 **125/125 全绿**，`compileReleaseKotlin` 通过。
- **构建与产物**：本地完成正式签名 `assembleRelease` 与 `apksigner` 证书一致性核验（不发布任何 debug APK）；GitHub Actions `release.yml` 产出全部正式 Release 附件。
- 版本信息：`versionCode 24`，`versionName 0.1.4`。0.1.3 与 0.1.2 正式版正常保留。
