---
name: Life Design
version: 0.0.13
mode: Operate
colors:
  bg: "#F6F9FC"
  surface: "#FFFFFF"
  surfaceAlt: "#EEF3F8"
  outline: "#E2E8F0"
  ink: "#1E293B"
  muted: "#5B6B82"
  accent: "#0F766E"
  on-accent: "#FFFFFF"
  primary: "#0F766E"
  danger: "#B91C1C"
  success: "#15803D"
  info: "#0369A1"
  warning: "#B45309"
typography:
  caption:
    fontsize: 12sp
    fontweight: 400
    lineheight: 1.4
    letterspacing: 0
  body:
    fontsize: 16sp
    fontweight: 400
    lineheight: 1.6
    letterspacing: 0
  title:
    fontsize: 20sp
    fontweight: 600
    lineheight: 1.3
    letterspacing: 0
  display:
    fontsize: 28sp
    fontweight: 600
    lineheight: 1.3
    letterspacing: 0
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  lg: 16px
  xl: 24px
  xxl: 32px
  xxxl: 48px
  xxxxl: 64px
rounded:
  r4: 4px
  r8: 8px
  r12: 12px
  r16: 16px
components:
  button:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.on-accent}"
    radius: 8px
  card:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    radius: 12px
  topBar:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
  listItem:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
  tag:
    backgroundColor: "{colors.surfaceAlt}"
    textColor: "{colors.accent}"
---

# MuSu Next · Life Design 视觉契约

> 说明：上方 YAML 契约头为 Light 主题（门禁按此机器校验）；Dark 主题全部对应值见 §3.2 与 `design-tokens.json`。

> 版本：0.0.13 新增第三种界面风格 | 设计师：颜好看
> 依据：`website/landing/index.html` 的 `:root` 色板、`breath-aesthetic/references/`（creed / rhythm / whitespace / light）、`ui/theme/{Colors,Type,MaterialTheme,MiuixTheme}.kt` 与 `ui/screen/home/HomeMaterial.kt`（反面参照）
> 页面模式：**Operate**（`design-direction` §一：工具/设置/后台，野心放在精度与克制，不争夺注意力）
> 三轴刻度：**Variance=3 / Motion=2 / Density=6**（`design-direction` §五写死；可预测对齐、近静态、标准偏紧凑，覆盖全量 19 页）
> 底层：AndroidX Compose 基础组件（Box / Row / Column / Text）自建视觉，**不继承 Material3 与 Miuix 的视觉结论**

---

## 0. 一句话设计主张

**Life Design 是一套把官网深墨蓝终端的克制翻译成移动端工具界面的视觉语言，所以每一屏只有一个主角、层级靠明度阶梯而非彩色容器、青绿只在关键处出现、所有数字用等宽字体对齐。**

它不比 Miuix 更"软"，也不比 Material 更" expressive"——它换了一套身份：深墨蓝底 + 青绿重音 + 等宽数字 + 克制发光（只用于状态指示，不用于装饰）。

---

## 1. 方向证据（先于风格）

### 1.1 主题清单（`design-direction` §二，只属于 MuSu 的事）

| # | 主题 | 来源 |
|---|---|---|
| 1 | 品牌符号：盾牌 + 对勾 | 官网 brand-mark SVG |
| 2 | 深墨蓝三级：ink / ink2 / ink3 | 官网 `--ink #0a0f1c`、`--ink2 #111a2e`、`--ink3 #16223a` |
| 3 | 青绿双档：accent / accent-lt | 官网 `--accent #0d9488`、`--accent-lt #14b8a6` |
| 4 | 天蓝：sky | 官网 `--sky #38bdf8` |
| 5 | 终端窗口：`musu — status` | 官网 `.terminal` / `.terminal-top .name` |
| 6 | 等宽数字：版本号、UAPI、fingerprint | 官网 `--mono` 栈与 `.stat .n` |
| 7 | 状态语汇：LKM / GKI / Enforcing / Permissive / Safe Mode | `HomeMaterial.kt` 的 `workingMode` 与状态标签 |
| 8 | 硬约束：内核级、不替换 GKI 镜像、独立签名 | 官网 meta description |
| 9 | 仪式：刷入 → 重启 → 验证状态 | 首页状态卡的安装/更新动作 |
| 10 | 纸白载体：paper / text / muted / line | 官网 `--paper #f6f9fc` 等浅色变量 |

### 1.2 一句话 idea + 竞品测试（`design-direction` §三）

> **在这个界面上，官网终端窗口的 `musu — status` 变成了首页唯一的状态主角，版本与 UAPI 用等宽数字对齐呈现。**

代入 KernelSU Manager / Magisk / APatch：它们的状态卡不使用终端命令语汇，也不用等宽数字做信息主结构 → 句子不成立（竞品测试通过）。这是 MuSu 的，不是品类的。

### 1.3 一个 live thing

首页 Root 状态卡：点按即从"未安装 / 不支持"切换到安装流程，状态、版本号、UAPI 与 LKM/GKI 标签实时更新。全 App 只此一个"活物"，不做第二处实时仪表（`design-direction` §四：只有一个）。

### 1.4 呼吸美学提炼到移动端（`creed` / `rhythm` / `whitespace` / `light`）

| 原则 | 来源条款 | 移动端转译（dp，非桌面 96px 节距） |
|---|---|---|
| 一屏一个主角 | `creed` §1 | 每页只设 1 个主角区（首页=状态卡；设置页=当前分组标题+开关组），占屏 ≥40% 注意力；其余为配角 |
| 留白是内容 | `creed` §2 / `whitespace` §4 | 呼吸刻度 4/8/12/16/24/32/48/64 dp；卡片内距 16dp；列表项间 12dp；节间 24/32dp；深吸屏 48dp。不用 Web 的 96/192px |
| 明度成阶梯 | `creed` §3 / `light` §1 | 六级 L0–L5：背景/表面/描边/次要字/正文/标题；表面与背景差 ≥3%（浅色实测 5.6%），描边与表面差 ≥8%（浅色实测 19.8%）。深色靠描边+明度差，不靠阴影（`light` §6） |
| 字重只两档，对比要狠 | `creed` §4 | 400 正文 / 600 标题，禁 500 中间档；标题:正文 ≥1.5×（工具 App 不取 3:1 的 marketing 极端，取 `measured-craft` §二相邻层 ≥1.25× 之上） |
| 主色是吸气那一下 | `creed` §6 / `light` §4 | 青绿面积 ≤10%，仅用于：主按钮填充、选中 Tab、状态点、1 处关键数字；不给每张卡片上彩边 |
| 动效是呼气 | `creed` §5 | 曲线 `FastOutSlowIn`（≈ cubic-bezier(.4,0,.2,1)）；80/150/200ms 三档；只做位移、透明度、颜色；禁旋转、缩放回弹、模糊闪烁 |
| 暗色的呼吸 | `light` §6 | 表面用"略亮的墨"#111A2E，主色提亮为 #14B8A6 / #2DD4BF；阴影几乎无效，改用 #233149 描边 |

### 1.5 Knobs 与来源映射（"按哪篇哪条定了哪个值"）

| 决定 | 取值 | 依据条款 |
|---|---|---|
| 页面模式 | Operate | `design-direction` §一"后台/工具：精度与克制，熟悉模式优先" |
| 三轴 3/2/6 | Variance 3 / Motion 2 / Density 6 | `design-direction` §五"旋钮值必须在 Spec 里写死" |
| 按钮圆角 R8、禁全圆胶囊 | 8dp | `design-tells` §二统计基线"按钮方角 52% vs 全圆 59%（弱站签名）"；`token-standard` 圆角表 |
| 无 emoji / 无渐变文字 / 无卡片套卡片 / 无侧边粗彩条 / 无 eyebrow | 硬禁 | `design-tells` §三之二硬禁清单 + 本团 P0 |
| 四层 token 组织 | A1 品牌 / A2 结构 / B 语义 / C 组件 | `token-standard` §一四层架构 |
| 主色占比 ≤10% | 每屏 ≤2 处强调 | `token-standard` §六"每屏强调色 ≤2 处"；`creed` §6 |
| 中文标题行高 ≥1.3、字距 0 | 标题 28/1.3、正文 16/1.6 | 主理人中文排版规 + `measured-craft` §二"中文行高 ≥1.3、中文不许负字距" |
| 正文 16sp / 功能字 12sp / 字号 5 档 | 12/14/16/20/28 | `measured-craft` §二"正文 ≥16px、功能字 ≥11px、字号理想 5 档" |
| 触控 48dp | 全组件 | `accessibility` §检查清单"触控 ≥44×44"；`measured-craft` §二取 44 以上（Life 取 48 留余量） |
| 动效 80/150/200ms，禁弹跳 | 三档 | `token-standard` §八"即时 50–100 / 确认 150 / 进入 200–300ms；禁 cubic-bezier(0.68,-0.55,…)" |
| 正文对比度 ≥4.5:1 | 逐对实测（见 §3.3） | `accessibility` §一第 3 条；`measured-craft` §二 |
| 5 态覆盖 | Loading/Empty/Error/Populated/Edge | `token-standard` §九 |
| 每个决定一句理由 | 见各节方括号 | `design-tells` §三规则二 |

---

## 2. 与 Miuix / Material 的差异化对照表

> 源码证据：`MiuixTheme.kt` 用 `ThemePaletteStyle.TonalSpot` + `keyColor` + `Spec2025`；`MaterialTheme.kt` 用 `MaterialExpressiveTheme` + `MotionScheme.expressive()` + `animateAsState()`；`HomeMaterial.kt` 用 `LargeFlexibleTopAppBar` / `TonalCard` / `secondaryContainer|errorContainer|tertiaryContainer` / `spacedBy(13.dp)` / `MaterialTheme.shapes.large` / `Icons.Filled|Rounded`。

| 维度 | **Life Design（新）** | Miuix（反面参照） | Material Expressive（反面参照） |
|---|---|---|---|
| **圆角** | 分级 R4/8/12/16dp；按钮 R8，**禁全圆胶囊** | 胶囊 + 大圆角、柔和 | `shapes.large` 大圆角统一 |
| **明度** | 六级墨蓝阶梯 L0–L5；靠 surface/outline 明度差 | TonalSpot 彩色分级 + 柔和灰 | TonalSpot：`secondaryContainer`/`errorContainer`/`tertiaryContainer` 彩色容器分级 |
| **主色** | 固定品牌青绿 #0D9488/#14B8A6，**不随壁纸变色** | `keyColor` 动态 + Monet | seed `keyColor` 动态 + Monet + 颜色动画 |
| **字重** | **仅两档 400 / 600** | 多档主题字重 | 多档：`bodyMedium`/`titleMediumEmphasized`/`bodyLarge` |
| **分隔方式** | 1dp `outline` 发丝线 + 明度分组，**不用彩色容器** | 卡片 + 灰底 | `TonalCard` 彩色容器 + `SegmentedColumn` |
| **动效** | 80/150/200ms，`FastOutSlowIn`，无回弹，可全关 | 组件自带 | `MotionScheme.expressive()` 表现型动效 |
| **字体** | Sans + 独立等宽族，中文标题字距 0 | 系统默认 | `FontFamily.Default` 单一默认 |
| **顶栏** | 56dp 固定标题栏 | — | `LargeFlexibleTopAppBar` 折叠大顶栏 |
| **间距** | 4/8/12/16/24/32/48 刻度 | — | `spacedBy(13.dp)` 非刻度 |
| **灰字来源** | 独立 `textMuted` token | 主题灰 | `contentColor.copy(alpha=0.7f)` 临时造灰 |
| **图标语言** | 一套 24dp 线性矢量符号，尺寸 16/20/24 | Miuix 图标 | `Icons.Filled` / `Icons.Rounded` 混用 |
| **一眼可辨** | 深墨蓝底 + 青绿等宽数字 + 小圆角 + 发丝线 | 柔和胶囊灰 | 彩色 tonal 容器 + 大圆角 |

> 切换辨识测试：把三种风格的首页截图去掉文字，Life 是唯一"深色墨蓝底 + 细描边分组 + 等宽数字成列"的；不会与另两者混淆。

---

## 3. 色彩系统

### 3.1 A1 品牌锚点（两套主题共用，不直接当小字）

| token | 值 | 角色 |
|---|---|---|
| `brandAccent` | `#0D9488` | 官网 `--accent`，品牌 DNA；图标填充 / 装饰性色块 |
| `brandAccentLt` | `#14B8A6` | 官网 `--accent-lt`，深色主题主色与按钮填充 |
| `brandSky` | `#38BDF8` | 官网 `--sky`，键盘焦点外的辅助强调（仅深色） |

### 3.2 浅色 / 深色完整语义映射

**Light（官网 `--paper` / `--text` / `--muted` / `--line` 转译）**

| token | 值 | 来源/理由 |
|---|---|---|
| `background` | `#F6F9FC` | 官网 `--paper` |
| `surface` | `#FFFFFF` | 官网 `--white`；比 bg 亮 5.6%，满足 `creed` §3 ≥3% |
| `surfaceAlt` | `#EEF3F8` | 官网 `.band-alt #eef4f6` 收敛到蓝灰；分组/禁用/按压底 |
| `outline` | `#E2E8F0` | 官网 `--line`；比 surface 暗 19.8%，满足 ≥8% |
| `text` | `#1E293B` | 官网 `--text`；13.84:1 on bg |
| `textMuted` | `#5B6B82` | 官网 `--muted`；5.14:1 on bg |
| `primary` | `#0F766E` | 品牌 `#0D9488` 深一档（teal-700）；`#0D9488` 底白字仅 3.74:1 不达标，深一档后 5.47:1 |
| `onPrimary` | `#FFFFFF` | 主按钮文字 |
| `accent` | `#0F766E` | 浅底上强调文字需深一档；5.18:1 on bg |
| `danger` | `#B91C1C` | 危险文字；6.12:1 on bg |
| `success` | `#15803D` | 成功文字；4.75:1 on bg |
| `info` | `#0369A1` | 信息文字；5.62:1 on bg |
| `warning` | `#B45309` | 警告文字；4.75:1 on bg |
| `focusRing` | `#0F766E` | 键盘焦点环 2dp；5.18:1 |
| `mono` | `ui-monospace, SFMono-Regular, "SF Mono", Menlo, Consolas, "Liberation Mono", monospace` | 官网 `--mono` 原样转译；Compose 侧映射 `FontFamily.Monospace` |

**Dark（官网 `--ink` / `--ink2` / `--ink3` / `--accent-lt` 转译）**

| token | 值 | 来源/理由 |
|---|---|---|
| `background` | `#0A0F1C` | 官网 `--ink`，深墨蓝底 |
| `surface` | `#111A2E` | 官网 `--ink2`；"略亮的墨"（`light` §6） |
| `surfaceAlt` | `#16223A` | 官网 `--ink3`；分组/按压底 |
| `outline` | `#233149` | 由官网 terminal border `rgba(255,255,255,.1)` 在 `#111A2E` 上收敛为实色；暗色靠描边分层（`light` §6） |
| `text` | `#E6EDF7` | 官网 nav `#e7edf7` 收敛；16.23:1 on bg |
| `textMuted` | `#94A7C0` | 官网 `.stat .l #94a7c0`；7.78:1 on bg |
| `primary` | `#14B8A6` | 官网 `--accent-lt`；暗底主色提亮（`light` §6） |
| `onPrimary` | `#04201E` | 官网 `.btn-primary` 文字色；6.86:1 on primary |
| `accent` | `#2DD4BF` | 官网 `.btn-primary:hover #2dd4bf`；10.27:1 on bg |
| `danger` | `#FCA5A5` | 危险文字；10.08:1 on bg |
| `success` | `#6EE7B7` | 官网 terminal `.ok #34d399` 提亮一档；12.55:1 on bg |
| `info` | `#7DD3FC` | 官网 terminal `.k #7dd3fc`；11.47:1 on bg |
| `warning` | `#FCD34D` | 琥珀文字；13.26:1 on bg |
| `focusRing` | `#2DD4BF` | 10.27:1 |
| `mono` | 同上 | 同上 |

### 3.3 语义四件套（背景 8–12% 透明 + 文字深一档）

> `token-standard` §六：中性 70–90% / 强调 5–10% / 语义 0–5% / 效果 <1%。每个语义色 = 12% 透明底 + 深一档文字；颜色之外必须附图标或文字（`accessibility` §一第 4 条）。

| 语义 | Light 底（叠 surface 10%） | Light 文字 | 实测 | Dark 底（叠 surface 12%） | Dark 文字 | 实测 |
|---|---|---|---|---|---|---|
| info | `#0EA5E9` @10% → `#E7F6FD` | `#0369A1` | 5.37:1 | `#38BDF8` @12% → `#162E46` | `#7DD3FC` | 8.32:1 |
| warning | `#F59E0B` @10% → `#FEF5E7` | `#B45309` | 4.65:1 | `#FBBF24` @12% → `#2D2E2D` | `#FCD34D` | 9.46:1 |
| danger | `#DC2626` @10% → `#FCE9E9` | `#B91C1C` | 5.54:1 | `#F87171` @12% → `#2D2436` | `#FCA5A5` | 7.81:1 |
| success | `#10B981` @10% → `#E7F8F2` | `#15803D` | 4.56:1 | `#34D399` @12% → `#15303B` | `#6EE7B7` | 9.08:1 |

### 3.4 对比度实测汇总（WCAG 相对亮度公式，`light.md` §三）

| 组合 | 比值 | 判定 |
|---|---|---|
| Light 正文 `#1E293B` on `#F6F9FC` | **13.84:1** | PASS AA |
| Light 次要 `#5B6B82` on `#F6F9FC` | **5.14:1** | PASS AA |
| Light 主按钮 `#FFFFFF` on `#0F766E` | **5.47:1** | PASS AA |
| Dark 正文 `#E6EDF7` on `#0A0F1C` | **16.23:1** | PASS AA |
| Dark 次要 `#94A7C0` on `#0A0F1C` | **7.78:1** | PASS AA |
| Dark 主按钮 `#04201E` on `#14B8A6` | **6.86:1** | PASS AA |

> 反证记录：官网原值 `#0D9488` 底 + 白字 = **3.74:1**，低于 4.5:1，故主色按钮在浅色下必须降到 `#0F766E`。这是把 Web 色板转成移动端 ColorScheme 时唯一必须改的色值。

---

## 4. 字体系统

- **字体家族**：正文 `FontFamily.Default`（系统 sans，中文走 PingFang / Noto Sans SC / 微软雅黑）；数字与代码 `FontFamily.Monospace`（映射官网 `--mono`）。仅 2 族（`measured-craft` §二）。
- **字重仅两档**：400（`Regular`）= 正文/次要/标签；600（`SemiBold`）= 标题/强调/主按钮。**禁 500**。
- **字号 5 档**（`measured-craft` §二 字号理想 5 档）：

| 档 | sp | 字重 | 行高 | 字距 | 用途 |
|---|---|---|---|---|---|
| `meta` | 12 | 400 | 1.4 | 0（拉丁全大写 0.08em） | 标签、等宽小字、辅助信息 |
| `caption` | 14 | 400 | 1.5 | 0 | 次要说明、列表 supporting |
| `body` | 16 | 400 | 1.6 | 0 | 正文、列表标题 |
| `title` | 20 | 600 | 1.3 | 0（中文不许负字距） | 卡片标题、分组标题 |
| `display` | 28 | 600 | 1.3 | 0 | 页面主标题、状态主数字 |

- **等宽数字**：所有版本号、UAPI、内核版本、fingerprint、版本号徽标一律 `mono` 族 + `tabularNumbers` 语义（Compose: `fontFeatureSettings = "tnum"` 或等宽族天然对齐），字重 400，颜色用 `text` 或 `accent`，**不得用渐变或发光**。
- **中文**：标题与正文一律 0 字距；行高分别 1.3 / 1.6；标题 ≤2 行，超长先砍字再缩字号。

---

## 5. 四组刻度（前端对齐用，写死）

| 组 | 刻度 | 使用规则 |
|---|---|---|
| **间距 dp** | `4 / 8 / 12 / 16 / 24 / 32 / 48 / 64` | 4=图标与文字；8=紧凑内距；12=列表项间距/卡片间距；16=卡片内距/屏幕 gutter；24=节间；32=分组间；48=深吸屏上下；64=仅空状态插画上下。禁止 13/15/20 等非刻度值（明确避开 Material 的 `13.dp`） |
| **字号 sp** | `12 / 14 / 16 / 20 / 28` | 只能引用 §4 的 5 档 token，不得出现 13/15/18/22 |
| **圆角 dp** | `4 / 8 / 12 / 16` | R4=标签/徽章；R8=按钮/输入框/开关轨道；R12=卡片/列表容器/底部导航；R16=模态框。开关 thumb 为功能性正圆（唯一例外），禁全局胶囊 |
| **容器宽** | 内容区 = `屏幕宽 − 32dp`（左右各 16dp）；平板 ≥600dp 时最大宽 600dp 居中 | 全 19 页共享同一左沿 16dp；设置页/模块页长列表不设宽版例外；状态卡等主角区可用满内容区 |

> 依据：`whitespace` §4 呼吸刻度 + §6 移动端 gutter；官网 `@media(max-width:560px)` 用 `calc(100% - 32px)`，故 gutter 取 16dp 而非 24dp。

---

## 6. 组件视觉规范

> 以下均为 A2/A1 token 引用，不写裸 hex；每个组件覆盖 Default / Pressed / Focus / Disabled / Loading / Empty / Error 状态（`token-standard` §九）。

### 6.1 TopBar
- 高度 **56dp**；背景 = `surface`；底部 **1dp `outline`** 发丝线（平面表面用描边，**不叠加阴影**，遵守"高度二选一"）；圆角 0。
- 标题 `title` 20sp/600，左对齐，左沿与内容区 16dp 对齐；无折叠、无大标题动画（明确避开 `LargeFlexibleTopAppBar`）。
- 返回/动作图标 24dp，点击盒 **48×48dp**，色彩 `text`；选中态 `accent`。
- [理由] 固定高度让 19 页顶栏一致，工具用户靠位置记忆而非动效。

### 6.2 卡片
- 圆角 **R12**；背景 `surface`；**1dp `outline`** 描边；内距 **16dp**；卡片间 **12dp**。
- 主角卡（首页状态卡）：背景 `surface` + 1dp `accent` 描边（**不用彩色容器填充**），状态点 8dp 圆 `success`/`danger` + **文字标签**（不只靠颜色）；主数字用 `display` 28sp/600 + `mono`。
- 分组卡用 `surfaceAlt` 底 + 1dp `outline`，**卡片内不套卡片**。
- [理由] 彩色容器分级是 Material 的身份，Life 用"描边 + 文字标签"表达状态，一眼区分。

### 6.3 列表项
- 高度 ≥**56dp**；左图标 24dp（`textMuted`），主文案 `body` 16sp/400 `text`，尾部值 `caption` 14sp `mono` 右对齐，箭头 20dp `textMuted`。
- 垂直内距 **12dp**，水平 **16dp**；项间用 1dp `outline` 发丝线 或 `surfaceAlt` 分组（二选一，全 App 一致），**不用彩色底**。
- 按压态：`surfaceAlt` 覆盖，150ms；焦点环 2dp `focusRing` offset 2dp。
- [理由] 等宽值右对齐让版本号/SELinux 状态成列可比——这是官网 stat 带的设计意图。

### 6.4 开关
- 轨道 **40×22dp** R8（功能例外用半圆端），thumb 18dp 正圆；关 = `outline`，开 = `primary`；thumb = `onPrimary`。
- 点击盒 **48×48dp**；切换 150ms `FastOutSlowIn`，只做位移 + 颜色。
- 每个开关配 `body` 文字标签 + 状态文字（开/关），不只靠颜色。

### 6.5 按钮
- 高度 **44dp**（触控底线之上），圆角 **R8**，内距水平 16dp；文字 `caption` 14sp/600。
- Primary：填充 `primary` + `onPrimary` 文字；Secondary：透明 + 1dp `outline` + `text` 文字；Destructive：填充 `danger` 深一档 + 反色文字；Ghost：透明 + `accent` 文字。
- 状态：Default / Pressed（`surfaceAlt` 叠加）/ Focus（2dp `focusRing`）/ Disabled（不可点，文字 `textMuted`）/ Loading（进度指示替换文字，保留宽度防跳）。
- [理由] R8 方中带圆，脱离 Miuix 胶囊与 Material 大圆角（`design-tells` §二统计基线）。

### 6.6 底部导航
- 高度 **56dp** + 系统导航栏 inset（Compose `WindowInsets.navigationBars`）；背景 `surface`，顶部 1dp `outline`；**3–5 个**入口（认知负荷 ≤5）。
- 选中项：`accent` 图标 + `accent` 文字 + 顶部 **2dp `accent` 指示条**；未选中：`textMuted` 图标 + `textMuted` 文字。**文字字重 600/400 是第二信号**，不只靠颜色。
- 每项点击盒 **48×48dp**；切换 150ms 颜色过渡，无图标弹跳。

### 6.7 标签（Tag / Badge）
- 圆角 **R4**，高 **20dp**，水平内距 8dp；背景 = 对应语义色 10–12% 透明底（§3.3），文字 = 语义色深一档 `meta` 12sp/400；另附语义图标或状态词（LKM / GKI / Enforcing / Safe Mode）。
- 等宽场景（版本号、UAPI）用 `mono` 族 + `surfaceAlt` 底 + `text` 字。
- **禁止** pill 全圆药丸、禁止每节标题上方放 eyebrow 小标签（`design-tells` §三之二硬禁）。

---

## 7. 动效克制原则

| 场景 | 时长 | 缓动 | 内容 |
|---|---|---|---|
| 即时反馈（按压、开关） | **80ms** | `FastOutSlowIn` | 颜色 + 2dp 位移 |
| 状态确认（选中、Tab、卡片展开） | **150ms** | `FastOutSlowIn` | 透明度 + 颜色 + 高度 |
| 进入/退出（对话框、菜单） | **200ms** | 进 `FastOutSlowIn` / 出 `LinearOutSlowIn` | 位移 + 透明度 |

- **禁**：回弹曲线（控制点为负或 >1）、旋转、缩放弹跳、模糊闪烁、每卡片统一淡入、超过 3 个元素同时动。
- **reduced motion**：跟随系统 `prefers-reduced-motion`；开启后所有时长归零（`MotionDurationScale = 0f`），状态切换仍靠颜色/文字表达。
- 不做页面级入场编排——Operate 模式，动效只服务状态变化（`design-tells` 第 10 条"无意义微交互"）。

---

## 8. 可访问性与 5 态

- **对比度**：正文 ≥4.5:1（浅 13.84 / 深 16.23），次要 ≥4.5:1（浅 5.14 / 深 7.78），主按钮 ≥4.5:1（浅 5.47 / 深 6.86），语义 tint 上的文字 ≥4.5:1（§3.3 逐项实测）。
- **触控**：所有可点元素命中盒 ≥48×48dp；相邻目标间距 ≥8dp。
- **焦点**：2dp `focusRing` + 2dp offset，键盘/方向键可达；弹窗打开焦点进入、关闭归还触发元素；焦点不被 `clip` 裁掉（`accessibility` §三）。
- **不只看颜色**：状态 = 颜色 + 图标 + 文字三重编码；错误文案在字段下方且不遮内容。
- **字号随系统**：sp 单位，200% 字体缩放不破版；长 fingerprint 用等宽 + 省略/换行策略，不溢出容器。
- **5 态**（每个数据组件必须覆盖）：
  - Loading：骨架块用 `surfaceAlt`，不用旋转图标；进度可判定时给百分比。
  - Empty：`body` 文案说明"为什么空 + 下一步做什么"，配一个主按钮；插画上下留 48dp。
  - Error：说明哪里错、怎么改 + 重试按钮；用 danger tint 底 + danger 文字 + 图标。
  - Populated：正常展示，等宽值右对齐。
  - Edge：超长文本截断加省略号、零结果显示 Empty、超大数据分批加载。
- **文案**：全部用"人话"，按钮写会发生什么（"安装内核"而非"提交"）；禁任何占位问候语、拉丁占位段落、编造指标。

---

## 9. Do's and Don'ts / 签名特征预算

**Do**
1. 每屏一个主角，其余退到 `surfaceAlt` / `textMuted`。
2. 所有数字用 `mono` 族并右对齐成列。
3. 层级靠 `surface/outline/text/textMuted` 明度阶梯。
4. 青绿只出现在主按钮、选中 Tab、状态点、1 处关键数字。
5. 深色下用 `outline` 描边表达边界，不用阴影。
6. 每个关键色值都有 §1.5 的一条来源依据。

**Don't**
1. 不用 Miuix 的 TonalSpot / keyColor 动态色 / 胶囊圆角。
2. 不用 Material 的 `secondaryContainer` 等彩色容器分级 / `expressive` 动效 / `LargeFlexibleTopAppBar` / `13.dp` 间距。
3. 不用 emoji 或任何表情符号作功能图标；图标 16/20/24dp 线性矢量一套。
4. 不用高饱和对撞渐变、渐变文字、发光边框、毛玻璃。
5. 不做侧边彩色粗条、卡片套卡片、每节 eyebrow 小标签、01/02/03 序号。
6. 不在组件内写裸 hex；颜色一律走 token 名。

**签名特征预算（`design-tells` §三规则一，≤2 条）**
- [指纹] 命中 **1 条**：等宽数字（mono）——这是品牌身份而非装饰，有 §1.2 竞品测试背书，保留。其余 11 条（默认皮、紫渐变、渐变文字、发光、emoji、居中 hero+三卡、全圆角、斜体衬线、等距留白、无意义微交互、库存插画、三档定价）均未命中。
- [理由] 主色 `#0D9488` 是官网品牌色不是默认蓝；圆角 R8 是工具精度不是"柔和"；字体系统 sans+mono 由终端语汇决定。
- [辨识] 遮住 logo：深墨蓝底 + 青绿等宽数字成列 + 发丝线分组，只有 MuSu Next 的官网终端语汇能解释——认得出。

---

## 10. Compose 侧 token 落地（接口约定，不含业务实现）

- 若项目已有 `ColorScheme`，Life 通过自定义 `LifeColorScheme`（`CompositionLocal`）提供 §3.2 的 15 个语义色；**不复用** `rememberMuSuNextColorScheme` 的 TonalSpot 派生。
- `Typography` 不复用现有 `Type.kt` 的单档 `bodyLarge`，改为 §4 的 5 档 `TextStyle`，等宽档指定 `fontFamily = FontFamily.Monospace`。
- `Shapes` 暴露 `R4/R8/R12/R16` 四个 `RoundedCornerShape`，禁止 `CircleShape` 用于普通容器。
- 系统栏：沿用 `WindowInsetsControllerCompat` 的 `isAppearanceLightStatusBars = !darkTheme` 逻辑，浅色 true / 深色 false。
- 精确色值以 `design-tokens.json` 为唯一数据源；前端 import 后生成 `Color(0xFF…)`，不得手写十六进制。
