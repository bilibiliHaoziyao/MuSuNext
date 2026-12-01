# MuSu Next 0.0.14 · COUI 设计语言技术 Spec（规格即契约）

> 状态：已定案（交付总监裁决 2026-11-30）| 架构决策留痕见 §1
> 基于：PRD `docs/specs/coui-prd.md` + COUI 官方文档 `https://suqi8.github.io/coui/zh_CN/` + 项目现行代码
> 版本锚定：0.0.14（versionCode 15）| 视觉契约由设计师落 `.design/coui/`

---

## 1. 架构决策（ADR：COUI 落地路径）

**Context**：0.0.14 需新增第四套设计语言 COUI（ColorOS 17 风格）。COUI 官方提供真实 Compose 组件库。

**Decision**：**自绘 COUI 视觉语言（Foundation 自建组件 + 官方 token），不引入真实 COUI 依赖库。**

**候选方案与证据**：

| 方案 | 证据 | 结论 |
|---|---|---|
| 甲：引入真实 `coui-ui-android:2.1.0` | Maven Central `repo1.maven.org/.../coui-ui-android/maven-metadata.xml` 确认 latest=2.1.0（2026-11-20）。但 COUI **基于 Miuix、改包名** `io.github.suqi8.coui.kmp.*`，项目已用 `top.yukonga.miuix.kmp:0.9.4`；COUI 需 `COUITheme` 包裹 + COUI Scaffold 重建 19 页，blur 需 minSdk 33（项目 minSdk 26） | 弃用 |
| 乙：自绘 COUI 视觉 | 与 0.0.13 已验收的 Life 风格同构（`LifeTokens` + Foundation 组件 + `when(LocalUiMode.current)` 分发）；官方 token 完整可精确复刻；零新依赖 | **采用** |

**Consequences**：
- 正面：零新依赖、构建链不变、沙箱重置下可恢复、19 页可批量复刻、与三套存量风格零冲突。
- 负面：非 COUI 官方组件；材质模糊/squircle 超椭圆用 Foundation 近似（`RoundedCornerShape` + 大圆角），高级模糊效果在不支持 RuntimeShader 的设备降级为不透明——与官方"fall back to opaque"一致，可接受。
- 换回方案甲的代价：中——需重做 19 页组件 + 解决 Miuix 共存冲突。

**Related ADRs**：0.0.13 Life Design 自绘决策（同构先例）。

---

## 2. 版本升级（锁定）

| 项 | 旧值 | 新值 | 位置 |
|---|---|---|---|
| versionCode | 14 | **15** | `manager/build.gradle.kts:21` `getVersionCode()` |
| versionName | 0.0.13 | **0.0.14** | `manager/build.gradle.kts:25` `getVersionName()` |

---

## 3. COUI 视觉 Token 交接（设计 → 前端）

以 `.design/coui/design-tokens.json` 为唯一数据源；前端 import 后生成 `Color(0xFF…)`，不得手写裸 hex。官方来源：`https://suqi8.github.io/coui/zh_CN/guide/colors`、`guide/theme`。

| token | 浅色 | 深色 | 用途 |
|---|---|---|---|
| primary | `#0080FF` | `#1A8CFF` | 主色/按钮/强调 |
| onPrimary | `#FFFFFF` | `#FFFFFF` | 主色上文字 |
| pageBg (backgroundWithCard) | `#F0F1F2` | `#000000` | 页面底 |
| surface | `#FFFFFF` | `#1E1E1E` | 卡片/对话框/面板 |
| bar | `#FAFAFA` | `#1E1E1E` | 顶/底栏 |
| labelPrimary | `#E6000000` | `#E6FFFFFF` | 主文字（≈90% 黑/白） |
| labelSecondary | `#8A000000` | `#8AFFFFFF` | 次文字（≈54%） |
| labelTertiary | `#42000000` | `#4DFFFFFF` | 三级文字（≈26–30%） |
| success | `#00BD13` | `#24B232` | 成功 |
| error | `#DB382C` | `#FF6C61` | 错误 |
| divider | `#1F000000` | `#33FFFFFF` | 分割线 |
| cardPressed | `#E6E6E6` | `#33FFFFFF` | 按压态 |
| focus | `#1F0080FF` | `#331A8CFF` | 焦点蒙层 |

圆角（dp）：XS4/S8/M12/L16/XL20/XXL24/XXXL28/XXXXL32，Full72；**Card 默认 24dp**（COUI 身份）；按钮用 XL20/L16。间距（dp）：卡片横向16、页面默认24、gutter8/12、卡片特殊内距16、列表特殊内距24。主题色族：Blue（默认）/Green/Red/Orange/Yellow（COUIThemeColors 语义，自绘侧提供种子色选择）。

**一眼区分四套**：Miuix=胶囊柔和灰；Material=彩色 tonal 容器 + expressive；Life=深墨蓝 + 青绿等宽数字 + 发丝线；**COUI=ColorOS 17 蓝 `#0080FF` + 大圆角卡片组 + 层次化标签灰阶 + 平滑圆角感**。

---

## 4. 页面清单（19 页，全部新增 `XxxCoui.kt`）

首页 Home、超级用户 SuperUser、安全 Safety、模块 Module、设置 Settings、模块仓库 ModuleRepo、脚本 ScriptRun、刷入 Flash、安装 Install、关于 About、主题 ColorPalette、模板 Template、模板编辑 TemplateEditor、环境检测 EnvCheck、快照 Snapshot、日志 Sulog、内置组件 Builtin、执行动作 ExecuteModuleAction、内置 Zygisk/Metamodule（Builtin 子页）。

分发约定：每页 `when(LocalUiMode.current)` 增加 `UiMode.Coui -> XxxCoui(...)`；共享组件（BottomBar / SideRail / Dialog / StatusTag / RebootListPopup / UninstallDialog / ChooseKmiDialog / Markdown / ProfileConfig）同样加 COUI 分支，绝不允许 fallback 到 Miuix（P0：无空白页、无风格撕裂）。

---

## 5. 未安装进设置页（技术改法）

**根因**：`Natives.isFullFeatured()` 全局门——未安装时三套 BottomBar/SideRail 全部 `if (!fullFeatured) return`（不渲染导航），且 `MainActivity` 中 `userScrollEnabled = isFullFeatured`（禁滑动切页）。设置页内部另有 `KsuIsValid` 包裹需 root 的 section。

**改法**（分三层）：
1. 导航层：未安装时仍显示底部/侧边导航（至少"设置"入口可达），或提供等价入口（首页卡片按钮）。放开 `isFullFeatured` 对导航渲染的彻底阻断。
2. 页面层：设置页本身不被 `KsuIsValid` 整体拦截；`SettingPager*` 对所涉及风格（Miuix/Material/Life/**Coui**）均可选打开。
3. 选项层：保留 `KsuIsValid` 包裹需 root 的 section（ProfileTemplate/Feature/Builtin/Snapshot/Advanced/更新开关/重启菜单）；无需 root 的项（界面风格切换、主题、关于、发送日志、语言）在未安装时可见可点。

**不改**：`Natives` 内核接口、root 状态真实性（AC-17：不得伪造 root 成功提示）。

需改文件：`KsuValidCheck.kt`（语义增强）、`MainActivity.kt`（导航门）、`BottomBar*.kt` × 3 + COUI 新增、`NavigationRail*.kt` × 2 + COUI、`LifeBottomBar/LifeSideRail`、`Settings{Material,Miuix,Life,Coui}.kt`、`SettingsLifeSections.kt`。

---

## 6. EARS 验收标准（摘要，完整 17 条见 PRD）

- AC-01~10：COUI 作为第四态可选/持久化/19 页一致/Beta 标签/ColorMode 保留/`when` 分支穷举。
- AC-11~17：未安装态设置页可打开、只读项可见、root 项隐藏、点击不崩、导航可达、已安装回归、不伪造状态。

---

## 7. 边界与约束

- 不支持 Android < 26；COUI 视觉在不支持 RuntimeShader 时模糊降级为不透明（与官方一致）。
- 文案五语言目录（values / values-zh-rCN / values-zh-rHK / values-zh-rTW / values-ja）同步，COUI 风格名带（Beta）。
- 不引入新 Gradle 依赖（方案乙），构建链保持 0.0.13 现状。
