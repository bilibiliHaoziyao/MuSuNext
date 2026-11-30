# MuSu Next 管理器 0.0.13 · 第三种界面风格 Life Design 技术规格契约

> 状态：设计契约（可供工程直接实施；骨架三决策已由用户拍板，见 §1.2）
> 范围：**只定义改动契约**——点名文件、接口、状态机、行号、验收与验证。本文不改任何业务代码。
> 读者：主理人（验收）、Kotlin/Compose 前端（按 §6 逐文件落地）、QA（按 §9 矩阵验收）
> 版本锚定：`managerVersionName = 0.0.13` / `managerVersionCode = 14`（见 §7）
> 活规格（living-spec）：实现与本契约冲突时**先改本文件再改代码**；决策留痕见 §11 §13。

---

## 0. 契约基线：`spec-as-contract` 对照

本文件按 `references/10-standards/spec-as-contract.md` 逐节锁死以下条目（可直接对账）：

| spec-as-contract 条目 | 本文件落点 | 锁死内容 |
|---|---|---|
| §2 目标与背景 | §1 | 为什么加第三种风格、成功长什么样 |
| §2 **点名文件/模块** | §6 | 骨架 6 处 + 19 个 Screen + 19 个新增 Life 文件 + 4 语言资源，全部点名到文件名/行号 |
| §2 **点名接口** | §3/§4/§5 | `UiMode`、`fromValue()`、`MuSuNextTheme()`、`setUiMode()`、`getAppSettings()`、`LifeMuSuNextTheme()` 的真实签名与数据形状 |
| §2 验收标准 | §9 | EARS 五句式，覆盖崩溃/状态/文案/P0 |
| §2 **明确不做** | §1.3 | Out-of-Scope 四条，杜绝镀金 |
| §2 **版本锚定** | §7 + §2.8 | 0.0.13 / 14 / Gradle & Compose 依赖版本按现有 `libs.versions.toml` 不新增 |
| §2 **内嵌已知坑** | §12 | 8 条历史坑（含 when 非穷尽不报错、多 when 漏改、选择器二元硬编码） |
| §2 依赖与影响面 | §2/§5 | prefs 监听 → ViewModel → CompositionLocal → 19 页分发的完整影响链 |
| §2/§4 **端到端验证** | §10 | 可执行命令 + 人工冒烟路径，覆盖成功流 + 边界流 |
| §3 三个最常被略过 | §1.3 / §7 / §12 | out-of-scope、版本锚定、已知坑三节全部独立成节 |
| §5 活规格 | 文首 + §13 | 可寻址产物、冲突先改规格、决策留痕 |

辅以：`change-safety.md` §四影响面三问 → §2/§5；§五回归基线 → §10.1；§八回滚纪律 → §10.4；`code-organization.md` §4 硬规则 → §4.2（单文件 ≤300 行、单一职责、token 独立文件）；`mvp-stack.md` → §2.8（矩阵仅覆盖 Web/跨端栈，本项目为原生 Android，按"团队熟悉度 + 最小改动"沿用既定 Kotlin + Compose，不引入新框架）。

---

## 1. 产品定义 + MVP 范围

### 1.1 一句话定义

给用户**第三种界面风格 Life Design**：官网科技深蓝视觉（深墨蓝底 + 青绿点缀 + 等宽数字 + 克制发光），以独立自绘组件实现，与现有 Miuix / Material 完全对等，可在设置里随时切换且切换过程无撕裂。

### 1.2 已拍板骨架决策（不可推翻，本契约据此展开）

| # | 决策 | 来源 |
|---|---|---|
| D1 | 视觉基调 = 官网科技深蓝，色板取自 `website/landing/index.html:11-19` 的 `:root` | 用户 |
| D2 | 视觉独立 + AndroidX Compose Foundation 基础组件复用；**不基于 Miuix 组件库，不复用 Material3 外观组件**；仅可用 Material3 的 Color 数据类型与动画等无外观 API | 用户 |
| D3 | 全量 19 页覆盖，与 Miuix/Material 完全对等 | 用户 |

### 1.3 MVP 必做（In-Scope）

- **P0-1** 新增 `UiMode.Life("life")` 三态，切换入口扩展到 3 项（`index 2 = Life`），19 页全覆盖，无空白页/无回退到 Miuix。
- **P0-2** 切换无撕裂：单 prefs key 驱动一次重组，主题/骨架/19 页/状态栏图标色同时生效，无中间态、无需重启 Activity、无 ViewModel 状态丢失。
- **P0-3** 四语言文案齐全（实际仓库为 5 个语言目录，见 §8，按实际目录验收）。
- **P0-4** P0 规则：零 emoji 图标/文案、零紫→粉渐变、零散落硬编码颜色（全走 token）。
- **P1** 版本与 CHANGELOG 同步到 0.0.13 / 14。

### 1.4 Out-of-Scope（本次明确不做，写死）

| 不做 | 说明 |
|---|---|
| 改 Miuix / Material 现有视觉 | 两风格组件、配色、圆角、动效一律不动；仅动其设置页 `selectedIndex` 的**三态映射**（功能修复，非视觉改动） |
| 新增第三方图标库依赖 | 复用现有 `libs.androidx.compose.material.icons.extended` 矢量图标；Life 只用现有矢量、靠 token 着色区分 |
| 改 WebUI 内核 | `MonetColorsProvider` 仅传 Life token 色值调用，不改内核/CSS 注入协议 |
| 改 ColorMode 枚举（7 态不变） | 不新增第 8 态；Monet/AMOLED 语义保持 |
| 新增字体文件依赖 | mono 用系统 `FontFamily.Monospace` 映射官网 `--mono` |
| 做 Life 专属主题页取色器 | Life 主题页（ColorPalette）能进、不崩即达标；取色选项对 Life 视觉无效属**预期行为**（§5.4） |

---

## 2. 现状基线（已读代码核实，后文全部沿用）

> 行号取自 `/workspace/MuSuNext` 当前工作树。带【核实】为本次核实新增发现（与交付总监给的背景有出入，已按事实处理）。

### 2.1 唯一开关 `ui/UiMode.kt`

```
L5-7   enum class UiMode(val value: String) { Miuix("miuix"), Material("material"); }
L10-13 fun fromValue(value: String): UiMode = when (value) { Material.value -> Material; else -> Miuix }
L15    val DEFAULT_VALUE = Miuix.value
L19    val LocalUiMode = staticCompositionLocalOf { UiMode.Miuix }
```

### 2.2 主题层 `ui/theme/Theme.kt`

```
L14-21 ColorMode 7 态: SYSTEM(0) LIGHT(1) DARK(2) MONET_SYSTEM(3) MONET_LIGHT(4) MONET_DARK(5) DARK_AMOLED(6)
L27-30 isSystem(0,3) / isDark(2,5,6) / isAmoled(6) / isMonet(>=3)
L32-44 toNonMonetMode() / toMonetMode()
L47-52 AppSettings(colorMode, keyColor, paletteStyle, colorSpec)
L68-99 ThemeController.getAppSettings(repo): 仅 uiMode=="miuix" 时做 miuixMonet 派生；其余 uiMode 原样透传 repo.themeMode
L103-121 MuSuNextTheme(appSettings=..., uiMode=LocalUiMode.current, content): when(uiMode) 两分支
L125-131 isInDarkTheme() 用 LocalColorMode.current
L133    LocalColorMode = staticCompositionLocalOf { 0 }
```

### 2.3 骨架层 `ui/MainActivity.kt`（4 处 when + 分发 + 系统栏）

```
L149-153 MainActivityViewModel → uiState.appSettings / uiState.uiMode
L156-171 DisposableEffect(darkMode): enableEdgeToEdge(statusBar/navigationBar auto, transparent); Q+ navigationBarContrastEnforced=false
L193    LocalColorMode provides appSettings.colorMode.value
L199    LocalUiMode provides uiMode
L201    MuSuNextTheme(appSettings, uiMode)
L287-293 when#1 根 Scaffold: Material→material3.Scaffold(surfaceContainer) / Miuix→Scaffold
L387-391 when#2 surfaceColor: Material→MaterialTheme.colorScheme.surface(placeholder) / Miuix→MiuixTheme.colorScheme.surface
L459-487 when#3 导航侧栏 Scaffold (useNavigationRail)
L502-513 when#4 底部栏 Scaffold
```

### 2.4 状态桥 `ui/viewmodel/MainActivityViewModel.kt`

```
L23-27  SharedPreferences listener: key==null || key in observedKeys → _uiState.value = readUiState()
L45-58  readUiState(): appSettings=ThemeController.getAppSettings(); uiMode=UiMode.fromValue(settingRepo.uiMode)
L61-75  observedKeys 含 "ui_mode" / "color_mode" / "key_color" / "color_style" / "color_spec"
```

**⇒ 切换链路结论**：设置页写 prefs `"ui_mode"` → listener 触发 → `readUiState()` 重算 → `LocalUiMode` + `MuSuNextTheme` 更新 → 全树重组。**纯 Compose 重组即可，无需重启 Activity**；`SavedStateHandle` 保页面栈不丢。

### 2.5 设置链路

```
ui/screen/settings/SettingsScreen.kt
  L50-52 onSetUiModeIndex = { index -> setUiMode(if (index==0) Miuix.value else Material.value) }
  L70-73 when(LocalUiMode.current) → SettingPagerMiuix / SettingPagerMaterial
ui/screen/settings/SettingsMiuix.kt
  L161  items = UiMode.entries.map { it.name }
  L170  selectedIndex = if (uiState.uiMode == UiMode.Material.value) 1 else 0   ← 二元硬编码
  L171  onSelectedIndexChange = actions.onSetUiModeIndex
ui/screen/settings/SettingsMaterial.kt
  L136  items = UiMode.entries.map { it.name }
  L137  selectedIndex = if (uiState.uiMode == UiMode.Material.value) 1 else 0   ← 二元硬编码
  L138  onItemSelected = actions.onSetUiModeIndex
ui/viewmodel/SettingsViewModel.kt
  L154-182 setUiMode(mode): oldMode/currentThemeMode → when(oldMode) 两条迁移边 → 写 repo.uiMode + repo.themeMode + _uiState.update
  L189-198 setThemeMode: currentUiMode=="miuix" && miuixMonet → mode+3
  L200-203 setColorMode(mode): repo.themeMode = mode.value
data/repository/SettingsRepositoryImpl.kt
  L41-42 uiMode get() = prefs.getString("ui_mode", UiMode.DEFAULT_VALUE) ?: UiMode.DEFAULT_VALUE
```

### 2.6 现有两主题的系统栏/外观边界

- `MiuixTheme.kt` L73-79 / `MaterialTheme.kt` L33-39：均用 `WindowInsetsControllerCompat`，`isAppearanceLightStatusBars = !darkTheme`（导航条同理）。Life 必须同构（§4.4）。
- `MaterialTheme.kt` L43-51 用 `MaterialExpressiveTheme(...)`；`MiuixTheme.kt` L70-87 用 `MiuixTheme(...)` + `MonetColorsProvider.UpdateCss()` + `LocalContentColor`——**Life 一律不复用这两套外观壳**（D2），仅保留系统栏写法与 `UpdateCss()` 调用。

### 2.7 页面层清单（find/Glob 核实计数）

```
find manager/app/src/main/java/org/musu/next/ui/screen -name '*Material.kt' | wc -l  → 19
find .../ui/screen -name '*Miuix.kt'   | wc -l  → 19
find .../ui/screen -name '*Screen.kt'  | wc -l  → 19
```

三套一一对应 ⇒ **page_count = 19**。逐页见 §6.1。

### 2.8 版本与构建（核实修正背景）

- 版本变量不在 `manager/app/build.gradle.kts`，而在 **`manager/build.gradle.kts`**：L15-16 取 `rootProject.extra`，L20-23 `getVersionCode()` 当前 `return 13`，L25-27 `getVersionName()` 当前 `return "0.0.12"`。
- `manager/app/build.gradle.kts` L147-148 消费 `versionCode/versionName`；L191-233 是依赖清单（Compose BOM + Material3 + Miuix + material-kolor 已在，**Life 不新增依赖**）。
- `lint`: `abortOnError = true` / `checkReleaseBuilds = false`（L167-170）——release 不跑 lint，故需显式 `lintDebug`（§10.2）。
- `justfile` L7-9 `build_manager` = `cd manager && ./gradlew aDebug`（先 cp ksud.so）。
- `mvp-stack.md` 的技术栈矩阵不含原生 Android；按矩阵"团队熟悉度 + 学习成本"权重，**沿用项目既定 Kotlin + Jetpack Compose**，选型无新增。

### 2.9 语言资源（核实修正背景）

实际语言目录 5 个（+ `values-night` 为深色限定符，非语言）：
`values/`（英）、`values-zh-rCN/`、`values-zh-rTW/`、`values-ja/`、`values-zh-rHK/`。

`settings_ui_mode` / `settings_ui_mode_summary` 现状：

| key | values | zh-rCN | zh-rHK | zh-rTW | ja |
|---|:-:|:-:|:-:|:-:|:-:|
| `settings_ui_mode` | L265 有 | L240 有 | L217 有 | **缺失** | **缺失** |
| `settings_ui_mode_summary` | L266 有 | L241 有 | L218 有 | **缺失** | **缺失** |

**⇒ 与背景"已有四语言"不符**：`zh-rTW` 与 `ja` 实际缺失。补齐方案见 §8（这是"四语言文案齐全"验收的必要条件）。

### 2.10 Life 色板源（`website/landing/index.html:11-19`）

```
--ink #0a0f1c   --ink2 #111a2e   --ink3 #16223a
--paper #f6f9fc  --white #fff    --text #1e293b   --muted #5b6b82   --line #e2e8f0
--accent #0d9488  --accent-lt #14b8a6  --sky #38bdf8
--mono ui-monospace,SFMono-Regular,Menlo,Consolas,"Liberation Mono",monospace
```

---

## 3. UiMode 三态扩展方案

### 3.1 `ui/UiMode.kt`（唯一改动文件）

```kotlin
enum class UiMode(val value: String) {
    Miuix("miuix"),
    Material("material"),
    Life("life");                       // 新增：追加在末尾， ordinal 2

    companion object {
        fun fromValue(value: String): UiMode = when (value) {
            Material.value -> Material
            Life.value -> Life           // 新增
            else -> Miuix                // 非法值兜底保持 Miuix，不变
        }
        val DEFAULT_VALUE = Miuix.value  // 保持不变（老用户 + 非法值）
    }
}
val LocalUiMode = staticCompositionLocalOf { UiMode.Miuix }  // 保持不变
```

### 3.2 迁移兼容（存量数据零迁移）

| 存量 `prefs["ui_mode"]` | `fromValue` 结果 | 处理 |
|---|---|---|
| `"miuix"`（默认） | Miuix | 不变 |
| `"material"` | Material | 不变 |
| `"life"`（新写入） | Life | 新值 |
| `null` / `""` / 非法值（如 `"miuix2"`） | Miuix | `SettingsRepositoryImpl.L42` 用 `DEFAULT_VALUE` 兜底 + `fromValue else` 双保险 |

**不写数据库迁移脚本**：单 SharedPreferences 字符串 key，无 schema 变化；`change-safety.md` §四"数据模型/契约"高危信号未触发。

### 3.3 顺序契约

- 枚举顺序固定 `Miuix(0) / Material(1) / Life(2)` —— 设置选择器直接用 `UiMode.entries[index]`，故 **`index 2 = Life`** 由枚举顺序保证，禁止插入中间位置。
- 选择器 `items = UiMode.entries.map { it.name }` 在新增枚举后**自动变成 3 项**（显示 `Miuix/Material/Life` 专有名，不翻译），无需改 items 逻辑；只需修 selectedIndex（§6.3）。

---

## 4. LifeTheme 主题架构

### 4.1 文件组织（新增 2 文件，遵循 `code-organization.md` §4）

| 文件 | 单一职责 | 硬约束 |
|---|---|---|
| `ui/theme/LifeTokens.kt` | **唯一**颜色/字体/间距/圆角/发光 token 定义 | 全项目**仅此文件**可出现 `Color(0xFF...)`；其余 Life 文件只引用 token（P0） |
| `ui/theme/LifeTheme.kt` | `LifeMuSuNextTheme(appSettings, content)` + 明暗解析 + 系统栏 + WebUI 色注入 + `LocalContentColor` 等价物 | 单文件 ≤300 行；不引入 Miuix/Material3 外观组件 |

### 4.2 Token 表（唯一色值出处；从官网 `:root` 映射）

| Token | 值 | 官网源 | 用途 |
|---|---|---|---|
| `Ink` | `#0a0f1c` | `--ink` | 深色底 |
| `Ink2` | `#111a2e` | `--ink2` | 深色 surface |
| `Ink3` | `#16223a` | `--ink3` | 深色 surfaceVariant / 分隔 |
| `Accent` | `#0d9488` | `--accent` | 主点缀、选中态 |
| `AccentLight` | `#14b8a6` | `--accent-lt` | 高亮点缀、发光核心 |
| `Sky` | `#38bdf8` | `--sky` | 次级信息色 |
| `Paper` | `#f6f9fc` | `--paper` | 浅色底 |
| `Text` | `#1e293b` | `--text` | 浅色前景 |
| `Muted` | `#93a4bb` | 官网 `.lang` 色 | 次要文字（深底） |
| `Line` | `rgba(255,255,255,.08)` → `#1f2b44` | 官网 `.nav` 边框 | 深色描边 |
| `AmoledBlack` | `#000000` | 新增（AMOLED 态） | `DARK_AMOLED` 底 |
| `MonoFont` | `FontFamily.Monospace` | `--mono` | 数字/关键指标/标签 |

- **克制发光**：仅用 `AccentLight` 的低 alpha（0.08–0.18）做一层柔和外发光；**禁止紫→粉渐变**（P0），发光不引入渐变色阶。
- **等宽数字**：所有数值型文本统一 `fontFamily = MonoFont`。

### 4.3 ColorMode 7 态 → Life 映射（关键）

Life **固定用 token 板，不消费 `keyColor / paletteStyle / colorSpec / Monet`**（D2 的必然结果）；但**尊重明暗语义**，映射如下（在 `LifeMuSuNextTheme` 内 `resolve`）：

| ColorMode | value | Life 渲染 |
|---|---|---|
| SYSTEM | 0 | 随系统 → 深/浅 Life |
| LIGHT | 1 | 浅色 Life（Paper 底 / Text 前景 / Accent 不变） |
| DARK | 2 | 深色 Life（Ink 底） |
| MONET_SYSTEM | 3 | 同 SYSTEM（**屏蔽 Monet 取色**，明暗随系统） |
| MONET_LIGHT | 4 | 同 LIGHT（屏蔽 Monet） |
| MONET_DARK | 5 | 同 DARK（屏蔽 Monet） |
| DARK_AMOLED | 6 | 深色 Life，底用 `AmoledBlack`，发光关闭 |

- `isDark = cm.isDark || (cm.isSystem && isSystemInDarkTheme())`；`amoled = cm.isAmoled`。
- Monet 态在 Life 下**视觉退化但状态不丢**：`repo.themeMode` 原值保留（§5.2），切回 Miuix/Material 时 Monet 恢复。
- 这是显式 `resolve(...) : LifePalette` 步骤（默认值与取值集中解析，不散落在 Composable 里）。

### 4.4 系统栏与内容包裹

```
@Composable
fun LifeMuSuNextTheme(appSettings: AppSettings, content: @Composable () -> Unit)

内部：
  1) val palette = resolve(appSettings.colorMode, isSystemInDarkTheme())   // §4.3
  2) LaunchedEffect(palette.isDark) {
       WindowInsetsControllerCompat(window, decorView).apply {
         isAppearanceLightStatusBars = !palette.isDark
         isAppearanceLightNavigationBars = !palette.isDark
       }
     }                                                                    // 与两主题同构
  3) MonetColorsProvider.UpdateCss(palette.toLifeWebColors())             // 只用 token 色，不改内核
  4) CompositionLocalProvider(LocalLifePalette provides palette) { content() }
```

- `MuSuNextTheme`（`Theme.kt` L110-120）新增分支：`UiMode.Life -> LifeMuSuNextTheme(appSettings, content)`。
- **不引入**：`MaterialExpressiveTheme`、`MiuixTheme`、`top.yukonga.miuix.kmp.*` 外观、`androidx.compose.material3.Scaffold/Card/Button/...`。允许：`androidx.compose.foundation.*`（Box/Row/Column/Card/clickable）、`androidx.compose.ui.graphics.Color`、`androidx.compose.animation.*`、`Icons.*` 矢量。

---

## 5. 切换无撕裂契约（重点）

### 5.1 撕裂的定义（验收口径）

切换 `ui_mode` 的一次 prefs 写入后，同一次重组内必须同时满足：主题 token 切换（§4）、骨架 4 处 when 切换（§6.2）、当前可见页走 Life 分支（§6.1）、系统栏图标色与明暗一致（§4.4）。**不允许**出现：Life token + Miuix 骨架、Life 骨架 + 空白页、明暗与图标色不一致、需重启才生效。

### 5.2 `setUiMode()` 三态迁移矩阵（`SettingsViewModel.kt` L154-182）

**两条不变量**：
- **I1 无损往返**：凡涉及 Life 的边（进/出 Life），**不改写 `repo.themeMode`**——Life 只在渲染层屏蔽 Monet/keyColor，存储原值不动。
- **I2 现有行为冻结**：`Miuix↔Material` 两条边**原样保留**（L159-174 代码不动），Out-of-Scope 不改现有视觉。

全 3×3 有向矩阵（行=from，列=to）：

| from ↓ / to → | Miuix | Material | Life |
|---|---|---|---|
| **Miuix** | 不变 | 现有：Monet→非Monet（L169-174，保留） | **不改写**（I1） |
| **Material** | 现有：AMOLED→DARK + miuixMonet 对齐（L159-167，保留） | 不变 | **不改写**（I1） |
| **Life** | **不改写**（I1；AMOLED 交由 Miuix 渲染层按 `MiuixTheme.kt L62` 处理，不持久化降级） | **不改写**（I1） | 不变 |

代码形态（在现有 `when(oldMode)` 中补 Life 为源、补 Life 为目标，目标为 Life 时直接走 `else -> currentThemeMode`）：

```kotlin
fun setUiMode(mode: String) {
    val oldMode = repo.uiMode
    val currentThemeMode = repo.themeMode
    val newThemeMode = when {
        // 目标 Life：I1 原样透传
        mode == UiMode.Life.value -> currentThemeMode
        // 以下两条为现有行为，逐字保留（I2）
        oldMode == UiMode.Material.value && mode == UiMode.Miuix.value -> { /* L160-167 原样 */ }
        oldMode == UiMode.Miuix.value && mode == UiMode.Material.value -> { /* L170-174 原样 */ }
        else -> currentThemeMode   // 含 Life→Miuix / Life→Material：I1
    }
    repo.uiMode = mode
    repo.themeMode = newThemeMode
    _uiState.update { it.copy(uiMode = mode, themeMode = newThemeMode) }
}
```

### 5.3 `ThemeController.getAppSettings()` 对 Life 的处理

- **结论：无需新增 life 分支**。现有 `Theme.kt` L72 `if (uiMode == "miuix")` 只服务 miuixMonet 派生；Life 走 else，`AppSettings.colorMode = repo.themeMode` 原值透传 → 由 `LifeMuSuNextTheme` 按 §4.3 解释。
- `MainActivityViewModel.readUiState()`（L45-58）无需改动：`UiMode.fromValue()` 三态已覆盖，`observedKeys` 已含 `"ui_mode"`。

### 5.4 遗留 blocked / 失效状态核查

- `grep -rn "blocked"` 命中均在 **builtin/module/download 业务域**，与 UI 风格无关；**Theme / UiMode / MainActivityViewModel / 设置链路中无 `blocked` 或失效状态**。
- 预期行为（非 bug，写入验收注释）：Life 下 ColorPalette 页的取色 / Monet 选项不产生视觉变化（§1.4、§4.3），因为 Life 固定 token；选项值仍正确存取，切回 Miuix/Material 恢复。

### 5.5 切换机制结论

**不需要重组 Activity / 不需要重启进程**。靠 prefs listener（`MainActivityViewModel` L23-27）+ `LocalUiMode`/`MuSuNextTheme` 参数重组即可。`SideEffect { contentReady = true }`（L294）保持原样，不重置。

---

## 6. 19 页改造清单（逐页 + 骨架精确改动点）

### 6.1 19 页逐页清单（`find` 核实，page_count = 19）

> 每个 Screen 在其 `when (LocalUiMode.current)` 内**新增一行** `UiMode.Life -> XxxLife(...)`，参数签名照抄同页 Material 分支；新增文件与同目录 Material 文件同名换后缀（`ColorPalette` 组保留 `Screen` 前缀）。

| # | 模块/路由 | Screen 文件（改） | when/分支行号 | 现有 Miuix / Material 分支 | 新增 Life 文件 |
|---|---|---|---|---|---|
| 1 | Home（主页 page0 / `Route.Home`） | `home/HomeScreen.kt` | when L57；M L58 / Mat L64 | `HomePagerMiuix` / `HomePagerMaterial` | `home/HomeLife.kt` |
| 2 | Builtin（`Route.Builtin`） | `builtin/BuiltinScreen.kt` | when L73；M L74 / Mat L75 | `BuiltinScreenMiuix` / `BuiltinScreenMaterial` | `builtin/BuiltinLife.kt` |
| 3 | Install（`Route.Install`） | `install/InstallScreen.kt` | when L291；M L292 / Mat L293 | `InstallScreenMiuix` / `InstallScreenMaterial` | `install/InstallLife.kt` |
| 4 | Flash（`Route.Flash`） | `flash/FlashScreen.kt` | when L98；M L99 / Mat L100 | `FlashScreenMiuix` / `FlashScreenMaterial` | `flash/FlashLife.kt` |
| 5 | Module（page3 / `Route.Module`） | `module/ModuleScreen.kt` | 分支 M L201 / Mat L209 | `ModulePagerMiuix` / `ModulePagerMaterial` | `module/ModuleLife.kt` |
| 6 | ModuleRepo（`Route.ModuleRepo`）+ 详情（`ModuleRepoDetail`） | `modulerepo/ModuleRepoScreen.kt` | **2 组**：when L101（M L102/Mat L103）、when L160（M L161/Mat L162） | `ModuleRepoScreenMiuix/Material` + `ModuleRepoDetailScreenMiuix/Material` | `modulerepo/ModuleRepoLife.kt`（含列表+详情两个 Composable） |
| 7 | Sulog（`Route.Sulog`） | `sulog/SulogScreen.kt` | 分支 Mat L60 / M L61 | `SulogScreenMiuix` / `SulogScreenMaterial` | `sulog/SulogLife.kt` |
| 8 | SuperUser（page1 / `Route.SuperUser`） | `superuser/SuperUserScreen.kt` | when L83；M L84 / Mat L90 | `SuperUserPagerMiuix` / `SuperUserPagerMaterial` | `superuser/SuperUserLife.kt` |
| 9 | Template / AppProfileTemplate（`Route.AppProfileTemplate`） | `template/TemplateScreen.kt` | **复杂**：导航分支 M L118/Mat L113、M L130/Mat L125；主 when M L138/Mat L144 | `navigateForResult` vs `push` + `AppProfileTemplateScreenMiuix/Material` | `template/TemplateLife.kt`（Life 用 `navigateForResult` 语义，与 Miuix 一致；见坑 2） |
| 10 | TemplateEditor（`Route.TemplateEditor`） | `templateeditor/TemplateEditorScreen.kt` | 分支 M L132 / Mat L137 | `TemplateEditorScreenMiuix` / `TemplateEditorScreenMaterial` | `templateeditor/TemplateEditorLife.kt` |
| 11 | ScriptRun（`Route.ScriptRun`）+ 内嵌 ExecuteAction | `scriptrun/ScriptRunScreen.kt` | **2 组**：L119/Mat L120（ExecuteModuleAction）；M L143/Mat L144（主） | `ExecuteModuleActionScreenMiuix/Material` + `ScriptRunScreenMiuix/Material` | `scriptrun/ScriptRunLife.kt`（复用 #12 的 Life 输出区） |
| 12 | ExecuteModuleAction（`Route.ExecuteModuleAction`） | `executemoduleaction/ExecuteModuleActionScreen.kt` | 分支 M L80 / Mat L81 | `ExecuteModuleActionScreenMiuix` / `ExecuteModuleActionScreenMaterial` | `executemoduleaction/ExecuteModuleActionLife.kt` |
| 13 | AppProfile（`Route.AppProfile`） | `appprofile/AppProfileScreen.kt` | 分支 M L144 / Mat L149 | `AppProfileScreenMiuix` / `AppProfileScreenMaterial` | `appprofile/AppProfileLife.kt` |
| 14 | ColorPalette（`Route.ColorPalette`） | `colorpalette/ColorPaletteScreen.kt` | when L65；M L66 / Mat L67 | `ColorPaletteScreenMiuix` / `ColorPaletteScreenMaterial` | `colorpalette/ColorPaletteScreenLife.kt` |
| 15 | About（`Route.About`） | `about/AboutScreen.kt` | when L36；M L37 / Mat L38 | `AboutScreenMiuix` / `AboutScreenMaterial` | `about/AboutLife.kt` |
| 16 | Settings（page4 / `Route.Settings`） | `settings/SettingsScreen.kt` | when L70；M L71 / Mat L72 | `SettingPagerMiuix` / `SettingPagerMaterial` | `settings/SettingsLife.kt` |
| 17 | Safety / SafetyAudit（page2） | `safety/SafetyScreen.kt` | **2 组**：分支 Mat L111/M L118（Entry）；when L145（Mat L146/M L147） | `SafetyEntryMiuix/Material` + `SafetyAuditMiuix/Material` | `safety/SafetyLife.kt`（含 Entry+Audit） |
| 18 | EnvCheck（`Route.EnvCheck`） | `envcheck/EnvCheckScreen.kt` | when L32；Mat L33 / M L34 | `EnvCheckScreenMiuix` / `EnvCheckScreenMaterial` | `envcheck/EnvCheckLife.kt` |
| 19 | Snapshot（`Route.Snapshot`） | `snapshot/SnapshotScreen.kt` | when L44；Mat L45 / M L46 | `SnapshotScreenMiuix` / `SnapshotScreenMaterial` | `snapshot/SnapshotLife.kt` |

**合计：19 个 Screen 改动 + 19 个新增 Life 文件**。多 when 页（#6/#9/#11/#17）必须**每组都加**，否则部分子页回退（坑 2）。

### 6.2 骨架层精确改动点（`ui/MainActivity.kt`）

| 位置 | 行号 | 改动 |
|---|---|---|
| 根 Scaffold when | L287-293 | 新增 `UiMode.Life -> LifeScaffold { navDisplay() }`（`LifeScaffold` 定义在 LifeTheme.kt 或 `ui/theme/LifeScaffold.kt`，用 Foundation `Box` 自绘，容器色取 Life token） |
| surfaceColor when | L387-391 | 新增 `UiMode.Life -> LifeTokens.surface`（去 `Ink2`/Light 变体，按当前明暗取）|
| 导航侧栏 Scaffold when | L459-487 | 新增 `UiMode.Life ->` 分支，Row 结构照抄但容器用 Life token / `SideRail` 用 Life 自绘 |
| 底部栏 Scaffold when | L502-513 | 新增 `UiMode.Life ->` 分支，`bottomBar` 复用但容器/图标色用 Life token |
| 主题分发 | `Theme.kt` L110-120 | 新增 `UiMode.Life -> LifeMuSuNextTheme(appSettings, content)` |
| 注入点 | `MainActivity.kt` L199/L201 | **不改**：`LocalUiMode provides uiMode` + `MuSuNextTheme(..., uiMode)` 已三态通用 |
| 系统栏 | `MainActivity.kt` L156-171 | **不改**：`darkMode` 由 `appSettings.colorMode` 派生，Life 明暗态已覆盖；LifeTheme L4.4 的 `WindowInsetsControllerCompat` 与之同构不冲突 |

### 6.3 设置选择器（两段→三段，`index 2 = Life`）

| 文件/行 | 改动 |
|---|---|
| `SettingsScreen.kt` L50-52 | `onSetUiModeIndex = { index -> viewModel.setUiMode((UiMode.entries.getOrNull(index) ?: UiMode.Miuix).value) }` —— 由 `index 2` 得 `Life.value` |
| `SettingsMiuix.kt` L170 | `selectedIndex = UiMode.entries.indexOfFirst { it.value == uiState.uiMode }.coerceAtLeast(0)`（替换二元 if） |
| `SettingsMaterial.kt` L137 | 同上 |
| 两文件 `items`（L161/L136） | **不改**：`UiMode.entries.map { it.name }` 自动变三项；风格名为专有名，保持不翻译 |

---

## 7. 版本契约

| 文件 | 位置 | 改动 |
|---|---|---|
| `manager/build.gradle.kts` | L20-23 `getVersionCode()` | `return 13` → `return 14` |
| `manager/build.gradle.kts` | L25-27 `getVersionName()` | `return "0.0.12"` → `return "0.0.13"` |
| `CHANGELOG.md` | 顶部（在 `[0.0.12]` 之前） | 新增 `## [0.0.13] - <发布日期>` + `### Added`：`- 新增第三种界面风格 Life Design：官网科技深蓝视觉，全量 19 页覆盖，可在设置中随时切换` |

`manager/app/build.gradle.kts` 不改动（已消费 root 变量）。基线注释 L21「0.0.12 热修构建」随版本更新改写或保留历史说明。

---

## 8. 四语言文案契约（按仓库实际 5 目录验收）

| 目录 | 现有 key | 改动 |
|---|---|---|
| `values/`（英） | 有 | 无需改（`UI Style` / `Choose the interface style.`） |
| `values-zh-rCN/` | 有 | 无需改 |
| `values-zh-rHK/` | 有 | 无需改 |
| `values-zh-rTW/` | **缺失** | **补齐** `settings_ui_mode` / `settings_ui_mode_summary`（繁中：`介面風格` / `選擇介面顯示風格`） |
| `values-ja/` | **缺失** | **补齐**（日文：`UI スタイル` / `インターフェースのスタイルを選択`）；风格名 `Life` 保持拉丁专名 |

- **不新增**任何文案 key（风格名走枚举专有名），避免未翻译 key 蔓延。
- 验收口径：`grep -rl 'settings_ui_mode"' .../res/values*/strings.xml` 必须命中 ≥5 个文件。

---

## 9. 验收标准（EARS 格式）

> 句式：Ubiquitous / Event-driven / State-driven / Unwanted / Optional（EARS 五类）。

| # | 类型 | 验收语句 |
|---|---|---|
| E1 | Event-driven | When 用户在设置中把界面风格切到 Life，系统 shall 在**同一次重组**内令 19 页全部走 `XxxLife` 分支，且无空白页、无回退到 Miuix/Material、无需重启 Activity。 |
| E2 | Ubiquitous | The 系统 shall 保证 `UiMode.entries` 顺序为 `Miuix(0)/Material(1)/Life(2)`，`DEFAULT_VALUE == "miuix"`，非法值经 `fromValue` 兜底为 Miuix。 |
| E3 | Event-driven | When 三风格两两切换（含往返 M↔Ma、M↔L、Ma↔L 各两向），系统 shall 满足 §5.2 矩阵：涉 Life 边 `repo.themeMode` 不变，M↔Ma 保持现有迁移行为。 |
| E4 | State-driven | While 处于 Life 且 ColorMode 为 `MONET_*`，系统 shall 固定使用 Life token 视觉且保留 `repo.themeMode` 原值；切回 Miuix/Material 后原 Monet 态恢复。 |
| E5 | State-driven | While 处于 Life 且 ColorMode 为 `DARK_AMOLED`，系统 shall 用纯黑底并关闭发光；系统栏图标色 shall 与明暗一致（`!darkTheme`）。 |
| E6 | Ubiquitous | The 设置选择器 shall 显示 3 项，`selectedIndex` 与 `uiState.uiMode` 一一对应（0/1/2），切到 Life 后回到设置页选中态仍为 index 2。 |
| E7 | Ubiquitous | The 系统 shall 在 `values/`、`values-zh-rCN/`、`values-zh-rTW/`、`values-ja/`、`values-zh-rHK/` 中均含 `settings_ui_mode` 与 `settings_ui_mode_summary`。 |
| E8 | Unwanted | If 任一 Life 组件出现 emoji 字符或紫→粉渐变色值，then 该改动 shall 被门禁判定为不通过（P0）。 |
| E9 | Unwanted | If 任一 Life 文件（除 `LifeTokens.kt`）出现 `Color(0xFF...)` 硬编码，then 该改动 shall 被判定为不通过（P0：颜色走 token）。 |
| E10 | Unwanted | If 切换过程中某页因漏加 Life 分支而未渲染内容，then E1 不通过且 shall 视为阻断缺陷。 |
| E11 | Optional | Where Life 的 ColorPalette 页取色/Monet 选项被操作，系统 shall 正常存取其值但不改变 Life 视觉（预期行为，非缺陷）。 |
| E12 | Ubiquitous | The 构建 shall 产出 `versionName=0.0.13`、`versionCode=14`，且 CHANGELOG 含 `[0.0.13]` 条目。 |
| E13 | State-driven | While 进程被杀后重启，系统 shall 从 `prefs["ui_mode"]="life"` 恢复 Life（无额外迁移），且所有页面仍走 Life 分支。 |
| E14 | Ubiquitous | The 每个新增 `XxxLife.kt` shall 单一职责且 ≤300 行（`code-organization.md` §4）。 |

---

## 10. 端到端验证步骤

### 10.1 基线（改之前，`change-safety.md` §五）

```bash
cd /workspace/MuSuNext/manager
./gradlew :app:compileDebugKotlin          # 记录基线：通过
find app/src/main/java/org/musu/next/ui/screen -name '*Material.kt' | wc -l   # 记录 19
```
无基线不许改；回滚点 = 当前 HEAD（§10.4）。

### 10.2 编译与门禁（改之后，可执行）

```bash
cd /workspace/MuSuNext/manager

# 1) 编译（Kotlin + Compose）
./gradlew :app:compileDebugKotlin

# 2) Release 组装（使用现有 sign.properties；release 不跑 lint）
./gradlew :app:assembleRelease

# 3) Lint（abortOnError=true，显式跑）
./gradlew :app:lintDebug

# 4) 页面覆盖门禁：应为 19
find app/src/main/java/org/musu/next/ui/screen -name '*Life.kt' | wc -l

# 5) 三态 when 覆盖门禁：UiMode.Life 应出现在 19 页 + 4 处骨架 + 主题分发（≥24 命中）
grep -rl 'UiMode.Life' app/src/main/java/org/musu/next/ui | wc -l

# 6) P0 无 emoji（命中即失败）
grep -rnP '[\x{1F000}-\x{1FAFF}\x{2600}-\x{27BF}]' \
  app/src/main/java/org/musu/next/ui/theme/Life* app/src/main/java/org/musu/next/ui/screen/**/*Life.kt

# 7) P0 无紫→粉渐变 / 无散落硬编码色（应仅 LifeTokens.kt 命中 Color 字面量）
grep -rn 'Color(0xFF' app/src/main/java/org/musu/next/ui/theme/Life* \
  app/src/main/java/org/musu/next/ui/screen --include='*Life.kt' | grep -v LifeTokens.kt

# 8) 四语言齐全（≥5 文件）
grep -rl 'name="settings_ui_mode"' app/src/main/res/values*/strings.xml | wc -l

# 9) 单文件 ≤300 行
find app/src/main/java/org/musu/next/ui -name '*Life.kt' -o -name 'LifeTokens.kt' \
  | xargs wc -l | awk '$1>300 {print "OVER:",$0}'
```

`just bm` 仅用于需要 ksud.so 的联调（会先 `cp target/.../libksud.so`）；纯 UI 改动用上面 `./gradlew` 即可。

### 10.3 人工冒烟路径（成功流 + 边界流）

1. 冷启动（默认 Miuix）→ 设置 → 界面风格选 **Life（第 3 项）**。
2. 断言：界面即时变深墨蓝 + 青绿点缀；数字等宽；**无需重启**、无闪白/半套 Miuix 骨架。
3. 逐页走 19 个路由（主页 5 页签 + About/Sulog/SafetyAudit/EnvCheck/Snapshot/ColorPalette/ModuleRepo+详情/Install/Flash/TemplateEditor/AppProfile/ExecuteModuleAction/ScriptRun/Builtin），每页断言：有内容、token 一致、无回退。
4. 边界流 A：Life → 设置 → ColorPalette 选 Monet → 返回，断言 Life 视觉不变；切回 Miuix，断言 Monet 恢复。
5. 边界流 B：把 ColorMode 设为 AMOLED（Life 下）→ 断言纯黑底、发光关闭、系统栏图标色正确。
6. 边界流 C：切到 Life 后杀进程重启 → 断言仍是 Life、19 页仍 Life。
7. 边界流 D：三风格来回切 6 条有向边各一次 → 对照 §5.2 矩阵核对 `themeMode`（可用 adb `dumpsys`/prefs 或日志）。
8. 四语言：系统语言依次切英/简中/繁中/日文/繁中(香港)，进设置断言界面风格标题与摘要齐全。

### 10.4 回滚（`change-safety.md` §八）

改动前确保工作树可回滚（commit / stash / 快照）。回归任一 E 条目失败 → 回退到基线 commit，不"边改边回滚"；回退后写原因。

---

## 11. 技术代劳表（架构层替用户做的决定）

| # | 决定 | 为什么 | 改的代价 |
|---|---|---|---|
| A1 | Life 固定 token 板、屏蔽 Monet/keyColor/paletteStyle/colorSpec | D2 视觉独立；否则等于复用 MaterialYou 取色 | 低：Life 下主题页取色不生效（已写入预期行为） |
| A2 | 涉 Life 切换边不改写 `themeMode`，M↔Ma 原样保留 | 无损往返 + 不触现有视觉（I1/I2） | 低：Life→Miuix 不主动降级 AMOLED，由 miuix 渲染层解释 |
| A3 | `ThemeController.getAppSettings()` 不加 life 分支 | Life 不需要 miuixMonet 派生，原值透传即可 | 低：未来若 Life 要动态色需回来加 |
| A4 | 不新增图标库，复用现有 `Icons.*` 矢量 | P0 禁 emoji + Out-of-Scope | 低：图标风格靠 token 着色与基础几何区分 |
| A5 | 选择器 items 用枚举专有名不翻译；仅修 selectedIndex；补齐 zh-rTW/ja 缺 key | 最小改动（`change-safety`），避免新增未翻译 key | 低：风格名显示 `Miuix/Material/Life` 拉丁名 |
| A6 | mono 用 `FontFamily.Monospace`，不引入字体文件 | 不新增依赖；映射官网 `--mono` | 低：不同 ROM 的 mono 字面略有差异 |
| A7 | 不重启 Activity，靠 prefs listener + CompositionLocal 重组 | 现有机制已支持，重启会丢页面栈 | 低：必须保证 19 页 + 骨架 when 全覆盖（靠 §10 门禁） |
| A8 | 明暗 7 态全尊重，AMOLED 用纯黑并关发光 | 不破坏 ColorMode 语义；OLED 友好 | 低：浅色 Life 是新增变体，需 token 表覆盖（§4.2） |

---

## 12. 内嵌已知坑（事前规避，勿重踩）

| # | 坑 | 规避 |
|---|---|---|
| K1 | **Kotlin `when` 作为语句不要求穷尽**：漏加 `UiMode.Life` 不报错，但运行时该处不渲染 → 空白/无主题 | 靠 §10.2 门禁 5 + E1/E10，不靠编译器 |
| K2 | **多 when 页**（ModuleRepo 2 组、Safety 2 组、ScriptRun 2 组、Template 导航+主）漏改一组 → 子页回退 | §6.1 表中标"2 组/复杂"处逐一加 |
| K3 | 选择器 `selectedIndex` 硬编码二元（`if==Material 1 else 0`），加 Life 后选中态错位 | §6.3 改 `indexOfFirst + coerceAtLeast` |
| K4 | `items = entries.map{it.name}` 顺带变 3 项，若 synced 到旧二元 icon/布局会挤 | 保持 items 原样，只改 selectedIndex；UI 验证第 3 项可见可点 |
| K5 | `Color(0xFF...)` 散落在 Life 组件 → 违反 P0 | 仅 `LifeTokens.kt` 可写色值（门禁 7） |
| K6 | 误把 Miuix/Material 外观组件带进 Life（`MaterialExpressiveTheme`/`MiuixTheme`/`Scaffold`） | D2 白名单（§4.4），review import |
| K7 | zh-rTW / ja 缺 `settings_ui_mode`，直接验收"四语言齐全"会失败 | §8 先补齐再验 |
| K8 | 版本改在 `app/build.gradle.kts` 找不到 | 改 `manager/build.gradle.kts` L20-27（§7） |

---

## 13. 决策留痕与回传

- 骨架三决策（D1/D2/D3）由用户拍板，本契约不推翻；技术代劳 8 项（§11）由架构师按"最小改动 + 视觉独立"定，可逆（代价均为低）。
- 回传主理人：按 `RoleVerdict` 结构（verdict / blocking / advisory / evidence / spec_path / page_count）。
- advisory 提示：① 背景称"四语言已有 key"，实测 zh-rTW/ja 缺失（§2.9/§8）；② 实际语言目录为 5 个（+zh-rHK）；③ 版本当前为 0.0.12/13，目标 0.0.13/14（§2.8）。
