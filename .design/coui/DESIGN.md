---
name: COUI
version: 0.0.14
mode: Operate
colors:
  bg: "#F0F1F2"
  surface: "#FFFFFF"
  surfaceAlt: "#FAFAFA"
  outline: "#D3D4D5"
  ink: "#181818"
  muted: "#6B6C6C"
  accent: "#0066CC"
  on-accent: "#FFFFFF"
  primary: "#0080FF"
  danger: "#C22E24"
  success: "#007F0D"
  info: "#0066CC"
  warning: "#8A5300"
typography:
  caption:
    fontsize: 12sp
    fontweight: 400
    lineheight: 1.4
    letterspacing: 0
  body:
    fontsize: 14sp
    fontweight: 400
    lineheight: 1.6
    letterspacing: 0
  content:
    fontsize: 16sp
    fontweight: 400
    lineheight: 1.6
    letterspacing: 0
  title:
    fontsize: 20sp
    fontweight: 500
    lineheight: 1.3
    letterspacing: 0
  display:
    fontsize: 28sp
    fontweight: 500
    lineheight: 1.3
    letterspacing: 0
spacing:
  xs: 4dp
  sm: 8dp
  md: 12dp
  lg: 16dp
  xl: 24dp
rounded:
  r4: 4dp
  r8: 8dp
  r12: 12dp
  r16: 16dp
  r20: 20dp
  r24: 24dp
components:
  topBar:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    radius: 0dp
  card:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    radius: 24dp
  cardListGroup:
    backgroundColor: "{colors.bg}"
    textColor: "{colors.ink}"
    radius: 24dp
  listItem:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    paddingHorizontal: 24dp
  switch:
    trackOff: "{colors.outline}"
    trackOn: "{colors.primary}"
    thumb: "{colors.surface}"
  button:
    backgroundColor: "{colors.accent}"
    textColor: "{colors.on-accent}"
    radius: 20dp
  bottomBar:
    backgroundColor: "{colors.surfaceAlt}"
    selectedColor: "{colors.primary}"
    radius: 0dp
  tag:
    backgroundColor: "{colors.surfaceAlt}"
    textColor: "{colors.ink}"
    radius: 8dp
  dialog:
    backgroundColor: "{colors.surface}"
    textColor: "{colors.ink}"
    radius: 24dp
  scaffold:
    backgroundColor: "{colors.bg}"
    textColor: "{colors.ink}"
---

# MuSu Next · COUI 视觉契约

> 上方 YAML 契约头为 **Light 主题的可达性生效值**（门禁按此机器校验）；COUI 官方原值（含 8 位 ARGB）逐项列于 §3.1，机器可读全量见 `design-tokens.json`。
> 版本：0.0.14 新增第四种界面风格 | 设计师：颜好看
> 依据：`docs/specs/coui-design.md`（§1 方案乙 / §3 官方 token / §4 页面清单）+ COUI 官方文档 `https://suqi8.github.io/coui/zh_CN/guide/colors`、`guide/theme` + `.design/life-design/DESIGN.md`（结构参照）
> 页面模式：**Operate**（工具 / 设置 / 19 页操作界面；野心放在精度与克制，不争夺注意力）
> 三轴刻度：**Variance=3 / Motion=3 / Density=6**（Variance 对齐四套风格共用的可预测栅格；Motion 比 Life 高 1 档以承载 ColorOS 平滑按压反馈；Density 与 Life 一致覆盖全量 19 页）
> 底层：AndroidX Compose Foundation 自建视觉（Box / Row / Column / Text + `RoundedCornerShape`），**不引入 COUI 真实依赖库**（方案乙），不继承 Material3 与 Miuix 的视觉结论。

---

## 0. 一句话设计主张

**COUI = ColorOS 17 蓝 `#0080FF` + 大圆角卡片组（Card 24dp 身份）+ 层次化标签灰阶，把 ColorOS 的平滑圆角感译成 MuSu Next 的操作界面，而不是搬来 Material 的彩色容器或 Life 的深墨蓝终端。**

它比 Miuix 更规整（有明确栅格与灰阶，不靠胶囊柔和），比 Material 更克制（不用 tonal 彩色容器分级），比 Life 更明亮（浅色为 `#F0F1F2` 而非深墨蓝）——换的是一套身份：亮蓝主色、24dp 大圆角成组卡片、90%/54%/26% 三级标签灰阶。

---

## 1. 方向证据（先于风格）

### 1.1 主题清单（只属于 COUI / ColorOS 的事）

| # | 主题 | 来源 |
|---|---|---|
| 1 | ColorOS 17 品牌蓝 `#0080FF` | Spec §3 官方 `primary` 浅色值 |
| 2 | 深档蓝 `#1A8CFF` | Spec §3 官方 `primary` 深色值 |
| 3 | 24dp 大圆角 Card 身份 | Spec §3：Card 默认 24dp（COUI 身份） |
| 4 | 三级标签灰阶 90% / 54% / 26–30% | Spec §3：`labelPrimary/Secondary/Tertiary` 的 ARGB alpha |
| 5 | 按压蒙层 `cardPressed` | Spec §3：浅 `#E6E6E6` / 深 `#33FFFFFF` |
| 6 | 焦点蒙层 `focus` | Spec §3：浅 `#1F0080FF` / 深 `#331A8CFF` |
| 7 | 主题色族 Blue/Green/Red/Orange/Yellow | Spec §3：`COUIThemeColors` 语义，自绘侧提供种子色选择 |
| 8 | 页面底 `backgroundWithCard` | Spec §3：浅 `#F0F1F2` / 深 `#000000` |
| 9 | 栏底 `bar` | Spec §3：浅 `#FAFAFA` / 深 `#1E1E1E` |
| 10 | 平滑圆角感（squircle 近似） | Spec §1：用 `RoundedCornerShape` + 大圆角近似官方超椭圆 |
| 11 | 19 页全量分发 | Spec §4：每页 `when(LocalUiMode.current)` 增 `UiMode.Coui` 分支 |
| 12 | Beta 标签与五语言同步 | Spec §6/§7：风格名带（Beta），5 语言目录同步 |

### 1.2 一句话 idea + 竞品测试

> **在这个界面上，ColorOS 的「设置卡片组」变成了 MuSu Next 的模块 / 状态 / 设置容器，蓝只在主操作与选中态出现，层级靠三级标签灰阶而不是彩色容器。**

代入 KernelSU Manager / Magisk / APatch / Miuix / Material：它们的设置项以彩色 tonal 容器或胶囊灰底分组，不用 24dp 成组大圆角 + 90/54/26 灰阶做层级 → 句子不成立（竞品测试通过）。这是 ColorOS 的，不是品类的；换掉「MuSu Next」四个字，这套灰阶 + 大圆角 + 亮蓝仍属于 ColorOS，正说明它是一套真实风格的转译。

### 1.3 一个 live thing

首页 Root 状态卡：点按即从「未安装 / 不支持」切换到安装流程，状态、版本号、UAPI 与 LKM/GKI 标签实时更新。全 App 只此一个「活物」，与其余三套风格共用同一数据语义，仅换 COUI 视觉（大圆角 + 蓝主色 + 灰阶标签）。

### 1.4 Knobs 与来源映射（"按哪篇哪条定了哪个值"）

| 决定 | 取值 | 依据条款 |
|---|---|---|
| 页面模式 | Operate | `design-direction` §一：后台/工具：精度与克制，熟悉模式优先 |
| Variance / Motion / Density | 3 / 3 / 6 | Variance 与 Life 一致保证四套切换不跳版；Motion 3 承载 ColorOS 按压反馈但不做表现型动效；Density 6 覆盖长列表 19 页 |
| Card 圆角 24dp（身份） | 24dp | Spec §3 明确"Card 默认 24dp（COUI 身份）"；**直接采信官方值** |
| 按钮圆角 20 / 16dp | XL20 / L16 | Spec §3："按钮用 XL20/L16" |
| 三级标签灰阶 | 90% / 54% / 26–30% | Spec §3 ARGB 原值；层级靠灰阶而非彩色容器 |
| 字重上限 500 | 400 / 500 两档 | `ui-judgment` §三 + 本团红线：功能界面靠字号和色深做层级，不用 600/700。COUI 的"层次化标签灰阶"正是这条的落地 |
| 字号 5 档 12/14/16/20/28 | 任务指定刻度 | `measured-craft` §二：字号理想 5 档；正文取 16sp 不被 iOS 强制缩放 |
| 中文标题行高 ≥1.3、字距 0 | 20/1.3、28/1.3 | 主理人中文排版规 + `measured-craft` §二：中文不许负字距 |
| 触控 48dp | 全组件 | `accessibility` §八 + `measured-craft` §二：≥44×44，取 48 留余量 |
| 间距 4/8/12/16/24 | 任务指定刻度 | Spec §3：卡片横向 16 / 页面默认 24 / gutter 8·12 |
| 对比度 ≥4.5:1 | 逐对实测（§3.4） | `accessibility` §一第 3 条；`measured-craft` §二 |
| 官方小字白字不足 4.5:1 → 派生可达层 | 见 §3.5 | `ui-judgment` §二：dimmed 色不许直接用在文本上；Life 同构先例（#0D9488→#0F766E） |
| 5 态覆盖 | Loading/Empty/Error/Populated/Edge | `token-standard` §九 |
| 不做侧边彩条 / eyebrow / 渐变 / emoji 图标 | 硬禁 | 本团 P0 + `design-tells` + `measured-craft` §三 |
| 每个关键色值一句理由 | 见 §3 各表"来源/理由"列 | `design-tells` §三规则二 |

---

## 2. 四套风格一眼区分对照表

> 源码证据：`MiuixTheme.kt`（`TonalSpot` + `keyColor` + `Spec2025`）；`MaterialTheme.kt`（`MaterialExpressiveTheme` + `MotionScheme.expressive()`）；`.design/life-design/DESIGN.md`（深墨蓝 + 青绿等宽 + 发丝线）；Spec §3（COUI 官方 token）。

| 维度 | **COUI（新）** | Miuix | Material Expressive | Life Design |
|---|---|---|---|---|
| **主色** | **ColorOS 蓝 `#0080FF` / `#1A8CFF`，固定不随壁纸** | `keyColor` 动态 + Monet | seed `keyColor` 动态 + 颜色动画 | 青绿 `#0F766E` / `#14B8A6`，固定 |
| **圆角** | **Card 24dp 大圆角成组；按钮 20/16dp** | 胶囊 + 柔和圆角 | `shapes.large` 统一大圆 | R4/8/12/16 小圆角，禁全圆胶囊 |
| **底色** | 浅 `#F0F1F2` / 深 `#000000`，栏 `#FAFAFA`/`#1E1E1E` | 柔和灰 | TonalSpot 派生 | 深墨蓝底 + 纸白浅色 |
| **分组方式** | **大圆角卡片组 + 三级标签灰阶** | 灰底卡片 | `secondaryContainer` / `errorContainer` 彩色容器 | 1dp 发丝线 + 明度阶梯 |
| **层级载体** | **标签灰阶 90/54/26%**（不靠彩色容器） | 主题灰 | 彩色容器 + `spacedBy(13.dp)` | `text`/`textMuted` 双档 + 等宽数字 |
| **字重** | 400 / 500 两档，靠字号 + 灰阶 | 多档主题字重 | `bodyMedium`/`titleMediumEmphasized` | 400 / 600 两档 |
| **字体** | 系统 sans（单族，不引入等宽族） | 系统默认 | `FontFamily.Default` | Sans + 独立等宽族（数字） |
| **按压反馈** | **cardPressed 蒙层 + focus 蓝蒙层，ColorOS 减速曲线** | 组件自带 | expressive 表现型 | 80/150/200ms FastOutSlowIn |
| **数字** | 系统 sans 常规数字（不等宽、不成列） | 常规 | 常规 | 等宽 `mono` 右对齐成列 |
| **顶栏** | 56dp 固定栏 + `surface` 底 | — | `LargeFlexibleTopAppBar` 折叠 | 56dp 固定栏 + 发丝线 |
| **一眼可辨** | **亮蓝 + 24dp 大圆角卡片组 + 灰阶标签** | 柔和胶囊灰 | 彩色 tonal 容器 + 大圆角 | 深墨蓝 + 青绿等宽数字 + 发丝线 |

> 切换辨识测试：把四套的首页截图去掉文字，COUI 是唯一「浅灰底 + 亮蓝主色 + 24dp 大圆角成组卡片 + 三级灰阶标签」的；不会与另三者混淆。COUI 与 Material 都可能浅底大圆角，但 Material 有彩色容器、COUI 只有灰阶——这是分界线。

---

## 3. 色彩系统

### 3.1 官方 token 原值（直接采信，勿编造）

> 来源：`docs/specs/coui-design.md` §3 + COUI 官方文档 `guide/colors`、`guide/theme`。**下表为官方原值，不改一个字符**；§3.4–3.5 的派生值单独标注，不冒充官方。

| token | 浅色（官方） | 深色（官方） | 用途 |
|---|---|---|---|
| `primary` | `#0080FF` | `#1A8CFF` | 主色 / 按钮 / 强调 |
| `onPrimary` | `#FFFFFF` | `#FFFFFF` | 主色上文字 |
| `pageBg (backgroundWithCard)` | `#F0F1F2` | `#000000` | 页面底 |
| `surface` | `#FFFFFF` | `#1E1E1E` | 卡片 / 对话框 / 面板 |
| `bar` | `#FAFAFA` | `#1E1E1E` | 顶 / 底栏 |
| `labelPrimary` | `#E6000000` | `#E6FFFFFF` | 主文字（≈90% 黑/白） |
| `labelSecondary` | `#8A000000` | `#8AFFFFFF` | 次文字（≈54%） |
| `labelTertiary` | `#42000000` | `#4DFFFFFF` | 三级文字（≈26–30%） |
| `success` | `#00BD13` | `#24B232` | 成功 |
| `error` | `#DB382C` | `#FF6C61` | 错误 |
| `divider` | `#1F000000` | `#33FFFFFF` | 分割线 |
| `cardPressed` | `#E6E6E6` | `#33FFFFFF` | 按压态 |
| `focus` | `#1F0080FF` | `#331A8CFF` | 焦点蒙层 |

> **说明**：官方 label / divider / focus / cardPressed(深) 使用 8 位 ARGB（含 alpha）。Compose 侧按 `Color(0xE6000000)` 直接使用，与前景色叠加由系统完成；§3.4 的对比度按「alpha 合成后的实际显示色」实测。

### 3.2 浅色 / 深色完整语义映射（含 alpha 合成显示色）

**Light**

| token | 官方值 | 合成后显示色 | 来源/理由 |
|---|---|---|---|
| `background` | `#F0F1F2` | `#F0F1F2` | 官方 `pageBg`；中性底，不与卡片抢色 |
| `surface` | `#FFFFFF` | `#FFFFFF` | 官方；比底亮，卡片自然浮起 |
| `bar` | `#FAFAFA` | `#FAFAFA` | 官方；栏底略低于卡片，形成层级 |
| `divider` | `#1F000000` | `#D3D4D5`（叠底）/ `#E0E0E0`（叠卡） | 官方；12% 黑，发丝分组 |
| `text` | `#E6000000` | `#181818`（叠底）/ `#191919`（叠卡） | 官方 `labelPrimary`；90% 黑 |
| `textMuted` | `#8A000000` | `#6E6F6F`（叠底）/ `#757575`（叠卡） | 官方 `labelSecondary`；54% 黑 |
| `textTertiary` | `#42000000` | `#B2B3B3`（叠底） | 官方 `labelTertiary`；26% 黑，**仅用于非关键信息/占位/禁用**（见 §3.5） |
| `primary` | `#0080FF` | `#0080FF` | 官方；品牌身份，仅填充/指示/大字样 |
| `onPrimary` | `#FFFFFF` | `#FFFFFF` | 官方；大白字 3.80:1 仅满足 ≥3:1 场景（见 §3.5） |
| `success` | `#00BD13` | `#00BD13` | 官方；**仅作填充/状态点**，小字用派生（见 §3.5） |
| `error` | `#DB382C` | `#DB382C` | 官方；填充可用，小字用派生（见 §3.5） |
| `cardPressed` | `#E6E6E6` | `#E6E6E6` | 官方；卡片按压蒙层 |
| `focus` | `#1F0080FF` | `#D3E3F4`（叠底）/ `#E0F0FF`（叠卡） | 官方；蓝 12% 焦点蒙层 |

**Dark**

| token | 官方值 | 合成后显示色 | 来源/理由 |
|---|---|---|---|
| `background` | `#000000` | `#000000` | 官方 `pageBg`；纯黑底（官方值，不改） |
| `surface` | `#1E1E1E` | `#1E1E1E` | 官方；比底亮一档，靠明度分层 |
| `bar` | `#1E1E1E` | `#1E1E1E` | 官方；与卡片同明度，靠分割线区分 |
| `divider` | `#33FFFFFF` | `#333333`（叠底）/ `#4B4B4B`（叠卡） | 官方；20% 白，暗色靠描边分层 |
| `text` | `#E6FFFFFF` | `#E6E6E6`（叠底）/ `#E9E9E9`（叠卡） | 官方 `labelPrimary`；90% 白 |
| `textMuted` | `#8AFFFFFF` | `#8A8A8A`（叠底）/ `#989898`（叠卡） | 官方 `labelSecondary`；54% 白 |
| `textTertiary` | `#4DFFFFFF` | `#4D4D4D`（叠底） | 官方 `labelTertiary`；30% 白，**仅非关键信息** |
| `primary` | `#1A8CFF` | `#1A8CFF` | 官方；深底提亮一档的蓝 |
| `onPrimary` | `#FFFFFF` | `#FFFFFF` | 官方；深底白字 3.37:1，处理方式见 §3.5 |
| `success` | `#24B232` | `#24B232` | 官方；深色足够亮，小字达标 |
| `error` | `#FF6C61` | `#FF6C61` | 官方；深色足够亮，小字达标 |
| `cardPressed` | `#33FFFFFF` | `#333333`（叠卡） | 官方；20% 白按压蒙层 |
| `focus` | `#331A8CFF` | `#051C33`（叠底）/ `#1D344B`（叠卡） | 官方；蓝 20% 焦点蒙层 |

### 3.3 语义四件套（背景 8–12% 透明 + 文字深一档）

> `token-standard` §六：中性 70–90% / 强调 5–10% / 语义 0–5% / 效果 <1%。每个语义色 = 10–12% 透明底 + 深一档文字；颜色之外必须附图标或文字（`accessibility` §一第 4 条）。**本表数值为派生可达层，非官方原值**——官方只给 `success`/`error` 两个填充色，未给 info/warning 与 tint 底，故按官方色相派生并实测。

| 语义 | Light 底（tint @10% 叠 surface） | Light 文字 | 实测 | Dark 底（tint @12% 叠 surface） | Dark 文字 | 实测 |
|---|---|---|---|---|---|---|
| info | `#E6F2FF` | `#0066CC` | 4.91:1 | `#1E2B39` | `#7CC0FF` | 7.43:1 |
| warning | `#FEF6E9` | `#8A5300` | 5.90:1 | `#39301E` | `#FFD08A` | 9.06:1 |
| danger | `#FBEBEA` | `#B42A20` | 5.52:1 | `#392726` | `#FF9A92` | 6.90:1 |
| success | `#E6F8E7` | `#007F0D` | 4.69:1 | `#1F3020` | `#6FD879` | 7.84:1 |

### 3.4 对比度实测汇总（WCAG 相对亮度，alpha 按合成后计算）

| 组合 | 比值 | 判定 |
|---|---|---|
| Light 正文（`#E6000000` 叠底 → `#181818`）on `#F0F1F2` | **15.70:1** | PASS AA |
| Light 正文（叠卡 → `#191919`）on `#FFFFFF` | **17.58:1** | PASS AA |
| Light 次要（`#8A000000` 叠底 → `#6E6F6F`）on `#F0F1F2` | **4.46:1** | 临界（<4.5，见 §3.5） |
| Light 次要（叠卡 → `#757575`）on `#FFFFFF` | **4.61:1** | PASS AA |
| Light 三级（`#42000000` → `#B2B3B3`）on `#F0F1F2` | **1.86:1** | FAIL（仅非关键/禁用，见 §3.5） |
| Light 白字 on 官方 primary `#0080FF` | **3.80:1** | 仅 ≥3:1 场景（大字/UI 件） |
| Light 官方 primary 作文字 on `#F0F1F2` | **3.36:1** | FAIL（小字用派生 `#0066CC` 4.92:1） |
| Light 官方 success `#00BD13` 作文字 on `#F0F1F2` | **2.24:1** | FAIL（小字用派生 `#007F0D` 4.59:1） |
| Light 官方 error `#DB382C` 作文字 on `#F0F1F2` | **4.02:1** | FAIL（小字用派生 `#C22E24` 5.01:1） |
| Dark 正文（`#E6FFFFFF` 叠底 → `#E6E6E6`）on `#000000` | **16.83:1** | PASS AA |
| Dark 正文（叠卡 → `#E9E9E9`）on `#1E1E1E` | **13.73:1** | PASS AA |
| Dark 次要（叠底 → `#8A8A8A`）on `#000000` | **6.08:1** | PASS AA |
| Dark 次要（叠卡 → `#989898`）on `#1E1E1E` | **5.78:1** | PASS AA |
| Dark 三级（`#4DFFFFFF` → `#4D4D4D`）on `#000000` | **2.48:1** | FAIL（仅非关键/禁用） |
| Dark 白字 on 官方 primary `#1A8CFF` | **3.37:1** | 仅 ≥3:1 场景；小字用深底近黑字 `#0A0A0A`（5.88:1） |
| Dark 官方 primary 作文字 on `#000000` | **6.24:1** | PASS AA |
| Dark 官方 success `#24B232` 作文字 on `#1E1E1E` | **5.95:1** | PASS AA |
| Dark 官方 error `#FF6C61` 作文字 on `#1E1E1E` | **6.01:1** | PASS AA |

### 3.5 反证记录与派生可达层（关键决定理由）

> **官方值不改，但要如实说明边界。** 这是把 ColorOS 色板转成移动端 ColorScheme 时的必要一步，与 Life 的 `#0D9488 → #0F766E` 同构。所有派生值均在 `design-tokens.json → derivedA11y` 标注，前端按场景选用。

1. **白字 on 官方蓝不足 4.5:1**（浅 3.80 / 深 3.37）。[理由] 官方 `#0080FF` 是品牌身份，不能改；但 3.80 ≥ 3:1，满足 WCAG 大字体（≥18.66px 粗 / 24px）与非文字 UI 件。**决定**：primary 填充保留官方蓝用于按钮大样、选中指示、状态点；**按钮小字（14/16sp）必须用派生动作蓝 `#0066CC`（白字 5.57:1）或深色底近黑字 `#0A0A0A`（5.88:1）**。
2. **官方蓝作小字文字不足 4.5:1**（浅 3.36）。[理由] 蓝作文字与蓝作填充是两种角色。**决定**：链接 / 强调小字用派生 `#0066CC`（on `#F0F1F2` 4.92:1，on `#FFFFFF` 5.57:1）；深色官方蓝 `#1A8CFF` on 黑 6.24:1 可直接用。
3. **官方 secondary 叠底 4.46:1 临界**。[理由] 差 0.04 不达标，长列表小字会累。**决定**：浅色次要文字在页面底上用派生 `#6B6C6C`（4.66:1），叠卡仍用官方 54% 黑（4.61:1）。
4. **official tertiary 灰阶 1.86 / 2.48:1 严重不足**。[理由] 26–30% 灰本就是弱化层级，WCAG 不允许其承载正文。**决定**：`labelTertiary` 仅限占位 / 禁用 / 已完成的不可逆信息，且必须伴随图标或文字第二信号；凡需要被读到的三级信息一律升为 `labelSecondary`。
5. **官方 success `#00BD13` 作小字 2.24:1**。[理由] 高饱和绿提亮后只适合填充。**决定**：状态点 / 填充用官方值 + 文字标签；成功小字用派生 `#007F0D`（4.59:1）。
6. **官方 error `#DB382C` 叠底 4.02:1**。[理由] 同上。**决定**：错误小字用派生 `#C22E24`（5.01:1），错误填充 + 白字用官方值。

---

## 4. 字体系统

- **字体家族**：系统 sans 单族（`FontFamily.Default`，中文走 PingFang / Noto Sans SC / 微软雅黑）。**不引入展示字体、不引入等宽族**——COUI 的数字是常规 sans 数字，不排成列（与 Life 的等宽数字明确区分）。仅 1 族（`measured-craft` §二 上限 2）。
- **字重两档**：400（`Regular`）= 正文 / 次要 / 标签；500（`Medium`）= 标题 / 强调。**禁 600/700**（`ui-judgment` §三 + 本团红线）。层级靠字号与三级标签灰阶，不靠加粗——这正是 COUI「层次化标签灰阶」的设计意图。
- **字号 5 档**（任务指定刻度）：

| 档 | sp | 字重 | 行高 | 字距 | 用途 |
|---|---|---|---|---|---|
| `caption` | 12 | 400 | 1.4 | 0 | 标签、状态词、辅助信息 |
| `body` | 14 | 400 | 1.6 | 0 | 列表 supporting、次要说明、按钮文字 |
| `content` | 16 | 400 | 1.6 | 0 | 正文、列表主文案 |
| `title` | 20 | 500 | 1.3 | 0 | 卡片标题、分组标题 |
| `display` | 28 | 500 | 1.3 | 0 | 页面主标题、状态主数字 |

- **中文排版**：标题与正文一律字距 0、不压缩；行高分别 1.3 / 1.6；标题 ≤2 行，超长先砍字不缩字号。
- **拉丁全大写**：若出现全大写标签，字距 0.08em；普通英文按 0。

---

## 5. 四组刻度（前端对齐用，写死）

| 组 | 刻度 | 使用规则 |
|---|---|---|
| **间距 dp** | `4 / 8 / 12 / 16 / 24` | 4=图标与文字；8=紧凑 gutter；12=元素间距；16=卡片横向内距 / 按钮高度基准；24=页面默认 gutter / 列表特殊内距。禁止 13/15/20 等非刻度值（明确避开 Material 的 `13.dp`） |
| **字号 sp** | `12 / 14 / 16 / 20 / 28` | 只能引用 §4 的 5 档 token，不得出现 13/15/18/22 |
| **圆角 dp** | `4 / 8 / 12 / 16 / 20 / 24` | R4=微元素；R8=Tag/开关轨道；R12=小面板；R16=按钮次档；R20=按钮主档（官方 XL20）；**R24=Card / CardListGroup / Dialog 身份档**（官方"Card 默认 24dp"）。开关 thumb 为正圆（唯一功能例外）；官方另有 28/32/Full72，19 页契约不启用 |
| **容器宽** | 内容区 = `屏幕宽 − 32dp`（左右各 16dp；官方原值 24dp，0.0.14 发版前收窄为 16，与 Life/Material 对齐，避免四套互切时内容横向跳动 8dp）；平板 ≥600dp 时最大宽 600dp 居中（派生，非官方） | 全 19 页共享同一左沿 16dp；卡片内距 16dp；列表项水平内距 24dp；长列表不设宽版例外 |

> 依据：Spec §3「卡片横向16、页面默认24、gutter8/12、卡片特殊内距16、列表特殊内距24」；`accessibility` 触控 48dp。

---

## 6. 组件视觉规范

> 本节**只引用 token 名，不写裸 hex**（裸 hex 仅出现在 §3 的 token 表）。每个组件覆盖 Default / Pressed / Focus / Hover / Disabled / Loading / Empty / Error 状态（`token-standard` §九）。按压 / 焦点 / hover 蒙层与 ColorOS 曲线见 §7。

### 6.1 TopBar
- 高度 **56dp**；背景 = `topBar.backgroundColor`（`surface`）；无底部描边（**平面表面不叠加发丝线与阴影**，遵守"高度二选一"）；圆角 0。
- 标题 `title` 20sp/500，左对齐，左沿与内容区 16dp 对齐；无折叠、无大标题动画（明确避开 `LargeFlexibleTopAppBar`）。顶栏背景铺满状态栏区域，内容经 `windowInsetsPadding` 下移，总高 = 状态栏 + 56dp。
- 返回 / 动作图标 24dp，点击盒 **48×48dp**，色彩 `topBar.textColor`；选中态 `primary`。
- [理由] 56dp 固定栏让 19 页顶栏一致；`bar` 官方色用于底栏，顶栏用 `surface` 保持卡片同亮，避免顶栏发灰。

### 6.2 Card（COUI 身份组件）
- 圆角 **R24（身份）**；背景 = `card.backgroundColor`（`surface`）；**无描边、无阴影**（靠与 `bg` 的明度差浮起）；内距 **16dp**；卡片间 **12dp**。
- 主角卡（首页状态卡）：背景 `surface`，状态点 8dp 正圆 `success` / `error` + **文字标签**（不只靠颜色）；主数字 `display` 28sp/500 系统 sans（不等宽、不成列）；点按进入安装流程。
- 卡片组用 `cardListGroup.backgroundColor`（`bg`）作组底 + 白卡叠加，**卡片内不套卡片**。
- [理由] 24dp 是官方身份值；亮色下靠明度差而非描边，与 Life 的发丝线分组明确区分。

### 6.3 CardListGroup
- 组容器圆角 **R24**；组底 = `bg`；组内 ListItem 之间用 `divider` 1dp 发丝线（或 12dp 留白，全 App 二选一一致），**不用彩色容器**。
- 组标题 `body` 14sp/400 用 `textMuted`，位于组上方 12dp；标题上方**不放 eyebrow 小标签、不放 01/02/03 序号**。
- [理由] Material 用彩色容器分级，COUI 用大圆角组 + 灰阶标题，一眼区分。

### 6.4 ListItem
- 高度 ≥**56dp**；左图标 24dp（`textMuted`），主文案 `content` 16sp/400 `text`，尾部值 `body` 14sp `textMuted` 右对齐，箭头 20dp `textMuted`。
- 垂直内距 **12dp**，水平 **24dp**（官方"列表特殊内距24"）。
- Pressed：`cardPressed` 蒙层；Focus：2dp `focus` 环 offset 2dp；Hover：`primary` 低透明蒙层（派生，见 §7）。
- [理由] 尾值右对齐 + 灰阶让状态成列可比；不用等宽族，保持与 Life 的差异。

### 6.5 Switch
- 轨道 **40×22dp** R8（功能例外用半圆端），thumb 18dp 正圆；关 = `switch.trackOff`（`outline`），开 = `switch.trackOn`（`primary`）；thumb = `switch.thumb`（`surface`）。
- 点击盒 **48×48dp**；切换 ColorOS 减速曲线 150ms，只做位移 + 颜色。
- 每个开关配 `content` 文字标签 + 状态文字（开/关），不只靠颜色。
- [理由] 官方蓝做开关轨道是主色的合法"非文字 UI 件"用法（3:1 达标）；thumb 用白而非蓝上白字，避开 3.80:1 限制。

### 6.6 Button
- 高度 **44dp**（触控底线之上），圆角 **R20**（官方 XL20；紧凑档 R16）；水平内距 16dp；文字 `body` 14sp/500。
- Primary：填充 `button.backgroundColor`（派生动作蓝 `accent`）+ `button.textColor`（`on-accent` 白字 5.57:1）；Secondary：透明 + 1dp `outline` + `text`；Destructive：填充 `danger` + 反色文字；Ghost：透明 + `accent` 文字。
- 状态：Default / Pressed（`cardPressed` 叠加）/ Focus（2dp `focus`）/ Disabled（不可点，文字 `textTertiary`）/ Loading（进度指示替换文字，保留宽度防跳）。
- [理由] **按钮小字不用官方 `primary` 填充**（白字 3.80:1 不达标），用派生的 `accent`（动作蓝，白字 5.57:1）；官方 `primary` 仍用于选中指示与状态点，身份不丢。

### 6.7 BottomBar
- 高度 **56dp** + 系统导航栏 inset（`WindowInsets.navigationBars`）；背景 = `bottomBar.backgroundColor`（`bar`）；顶部 1dp `divider`；**3–5 个**入口（认知负荷 ≤5）。
- 选中项：`bottomBar.selectedColor`（`primary`）图标 + 主色文字 + 顶部 2dp `primary` 指示条；未选中：`textMuted` 图标 + `textMuted` 文字。**字重 500/400 是第二信号**，不只靠颜色。
- 每项点击盒 **48×48dp**；切换 150ms 颜色过渡，无图标弹跳。
- [理由] 主色用于图标/指示条（非文字 UI 件，3:1 达标）；选中文字用主色时需 ≥18.66px 或不依赖颜色（此处有指示条 + 字重双保险）。

### 6.8 Tag
- 圆角 **R8**，高 **20dp**，水平内距 8dp；背景 = 对应语义 tint 底（§3.3），文字 = 语义深一档 `caption` 12sp/400；另附语义图标或状态词（LKM / GKI / Enforcing / Safe Mode）。
- 等宽场景不存在（COUI 数字为常规 sans）；版本号标签用 `surfaceAlt` 底 + `text` 字。
- **禁止** pill 全圆药丸、禁止每节标题上方放 eyebrow 小标签（`design-tells` 硬禁）。
- [理由] R8 是官方 Tag 档；语义 tint 底 10% + 深一档文字保证小字 ≥4.5:1。

### 6.9 Dialog
- 圆角 **R24**（与 Card 同身份）；背景 `dialog.backgroundColor`（`surface`）；遮罩用 `bg` 高透明；宽度 = 内容区 − 48dp。
- 标题 `title` 20sp/500 `text`；正文 `content` 16sp `textMuted`；动作按钮 R20 主档。
- 焦点：打开时焦点进入首个可聚焦元素，Tab 循环限制在框内，关闭后归还触发元素（`accessibility` §三）。
- [理由] Dialog 与 Card 共用 R24，全 App 圆角语言统一，不出现孤立圆角值。

### 6.10 Scaffold
- 页面骨架：`scaffold.backgroundColor`（`bg`）底 + TopBar 56dp + 内容区（左右 24dp）+ BottomBar 56dp + 安全区 inset。
- 内容区可滚动；加载态只在内容区处理（一种加载形态，见 §8）；不设全局 loading 覆盖。
- 19 页共享同一 Scaffold 参数，仅 TopBar 标题与内容不同。
- [理由] 共享骨架保证切换风格时不跳版；`when(LocalUiMode.current)` 只换视觉分支，不换布局结构（Spec §4）。

---

## 7. 动效与按压反馈

### 7.1 三层蒙层（press / focus / hover）

| 层 | 触发 | 视觉 | 时长 | 说明 |
|---|---|---|---|---|
| **Press** | 触摸按下 | `cardPressed` 覆盖整卡/整项 | 进 100ms / 出 80ms | 官方 token；只做透明度，不做缩放 |
| **Focus** | 键盘 / 方向键 | 2dp `focus` 环，offset 2dp | 即时 | 官方 token；`:focus-visible` 等价，不被裁剪 |
| **Hover** | 指针设备（派生） | `primary` @ 6% 叠 `surface` | 120ms | 派生层，非官方；仅 pointer 存在时启用，触摸设备不触发 |

- 三层同时命中时优先级 **Press > Focus > Hover**，只显示一层，不叠加。
- [理由] 官方只给 press/focus 两个蒙层 token；hover 是桌面/手写笔场景的补充，按 `ui-judgment` §二「先复用再新增」用 primary 派生，不引入新色相。

### 7.2 ColorOS 曲线

| 场景 | 时长 | 缓动 | 内容 |
|---|---|---|---|
| 即时反馈（按压蒙层、开关） | **100ms** | `ColorOS Ease` = `cubic-bezier(0.2, 0, 0, 1)`（减速型，无回弹） | 透明度 + 颜色 |
| 状态确认（选中、Tab、卡片展开） | **150ms** | `ColorOS Ease` | 颜色 + 2dp 位移 |
| 进入 / 退出（Dialog、菜单） | **200ms** | 进 `ColorOS Ease` / 出 `LinearOutSlowIn` | 透明度 + 位移 |

- `ColorOS Ease` 为设计侧对 ColorOS 平滑减速观感的曲线选择（非官方数值声明）；Compose 侧用 `CubicBezierEasing(0.2f, 0f, 0f, 1f)`，reduced motion 下归零。
- **禁**：回弹（控制点为负或 >1）、旋转、缩放弹跳、模糊闪烁、每卡统一淡入、>3 元素同动。
- `prefers-reduced-motion`：跟随系统，开启后 `MotionDurationScale = 0f`，状态仍靠颜色/文字/图标表达。
- [理由] ColorOS 的品牌触感是"平滑减速而非弹跳"，用单一减速曲线 + 小位移即可复刻；不做页面级入场编排（Operate 模式，动效只服务状态变化）。

---

## 8. 可访问性与 5 态

- **对比度**：正文 15.70 / 16.83:1；次要 4.66（派生）/ 5.78:1；主按钮白字 5.57 / 5.88:1；语义 tint 上文字 ≥4.69:1（§3.3 逐项实测）。官方 tertiary 灰阶的边界处理见 §3.5。
- **触控**：所有可点元素命中盒 ≥48×48dp；相邻目标间距 ≥8dp。
- **焦点**：2dp `focus` 环 + 2dp offset，键盘/方向键可达；弹窗打开焦点进入、关闭归还触发元素；焦点不被 `clip` 裁掉。
- **不只看颜色**：状态 = 颜色 + 图标 + 文字三重编码；错误文案在字段下方且不遮内容；三级灰阶信息必须附第二信号。
- **字号随系统**：sp 单位，200% 字体缩放不破版；版本号等长文本用省略/换行策略，不溢出容器。
- **图标**：全项目锁定一套 24dp 线性矢量图标（Compose 侧 `Icons.*` 统一 `Outlined` 风格），尺寸 16/20/24dp；**不使用 emoji 作功能图标**（P0）。
- **5 态**（每个数据组件覆盖）：
  - Loading：骨架块用 `surfaceAlt`，不用旋转图标；进度可判定时给百分比。
  - Empty：`content` 文案说明"为什么空 + 下一步做什么"，配一个主按钮；插画上下留 48dp。
  - Error：说明哪里错、怎么改 + 重试按钮；用 danger tint 底 + danger 文字 + 图标。
  - Populated：正常展示，尾值右对齐。
  - Edge：超长文本截断加省略号、零结果显示 Empty、超大数据分批加载。
- **反馈形态**（`ui-judgment` §二）：瞬时操作结果（切换风格、卸载完成）→ 全局 Toast，宿主挂在 Scaffold 外层，不随面板卸载；绑定表面的状态（查询失败、字段校验）→ 就地提示，失败时数据保留。
- **加载形态**（`ui-judgment` §一第 6 条）：列表用该列表骨架，页面级用居中 spinner，全 App 一页一种加载处理，spinner 不放角落。
- **浮层三验**（`ui-judgment` §三）：RebootListPopup / ChooseKmiDialog / UninstallDialog 等——点外部可关、贴边翻转有终态、能逃出 `overflow` 不被裁剪。

---

## 9. Do's and Don'ts / 签名特征预算

**Do**
1. Card / CardListGroup / Dialog 一律 R24（身份档），其余圆角在 R4–R20 内取值。
2. 层级靠 90/54/26% 三级标签灰阶 + 字号，不靠彩色容器。
3. 主色蓝只出现在主操作填充、选中指示、状态点、焦点蒙层。
4. 小字用到官方蓝/绿/红时切 §3.5 派生可达层，并说明理由。
5. 每个状态给颜色 + 图标 + 文字三重编码。
6. 深色靠 `#000000 → #1E1E1E` 明度差分层，不用阴影。
7. 19 页共用 Scaffold 与 token，切换风格不跳版。

**Don't**
1. 不用 Miuix 的 TonalSpot / `keyColor` 动态色 / 胶囊圆角。
2. 不用 Material 的 `secondaryContainer` 彩色容器 / `expressive` 动效 / `13.dp` 间距。
3. 不用 Life 的深墨蓝底 / 青绿主色 / 等宽数字右对齐成列——那是另一套身份。
4. 不用 emoji 或任何表情符号作功能图标；图标一套 24dp 线性矢量，尺寸 16/20/24。
5. 不用紫→粉渐变、渐变文字、发光边框、毛玻璃、侧边彩色粗条。
6. 不做卡片套卡片、每节 eyebrow 小标签、01/02/03 序号。
7. 不在组件正文写裸 hex；颜色一律走 token 名（裸值只在 §3 token 表与 JSON）。
8. 不用 Lorem ipsum / "Welcome to" / 占位问候语；按钮写会发生什么（"安装内核"而非"提交"）。

**签名特征预算（`design-tells` §三规则一，≤2 条）**
- [指纹] 命中 **2 条**：① 24dp 大圆角卡片组（官方身份值，有竞品测试背书）；② 蓝主色 `#0080FF`（ColorOS 品牌色，非默认紫/靛）。其余签名（默认皮、紫渐变、渐变文字、发光、emoji、居中 hero+三卡、全圆角一把梭、斜体衬线、等距留白、无意义微交互、库存插画、三档定价）均未命中。
- [理由] 主色 `#0080FF` 是 ColorOS 17 官方蓝不是训练默认色；圆角 R24 是官方"Card 默认 24dp"身份而非"rounded-2xl 一把梭"（按钮另用 R20/R16，有分级）；字体系统 sans 单族 + 字重 ≤500 由 Operate 模式与灰阶层级决定。
- [辨识] 遮住 logo：浅灰底 + 亮蓝主色 + 24dp 大圆角成组卡片 + 三级灰阶标签，是 ColorOS 17 设置界面的转译，认得出——不与其他三套混。

---

## 10. Compose 侧 token 落地（接口约定，不含业务实现）

- 通过自定义 `CouiColorScheme`（`CompositionLocal`）提供 §3.2 的 13 个语义色 + §3.3 的 4 组语义 tint；**不复用** `rememberMuSuNextColorScheme` 的 TonalSpot 派生。
- label / divider / focus / cardPressed(深) 按官方 8 位 ARGB 直接用 `Color(0x…)`；派生可达色按 §3.5 从 `design-tokens.json → derivedA11y` 取，**不得手写裸 hex**。
- `Typography` 用 §4 的 5 档 `TextStyle`，字重仅 `FontWeight.Normal(400)` / `Medium(500)`；`fontFamily = FontFamily.Default`。
- `Shapes` 暴露 R4/R8/R12/R16/R20/R24 六个 `RoundedCornerShape`，禁 `CircleShape` 用于普通容器（仅 Switch thumb / 状态点例外）。
- 蒙层：`Press` 用 `graphicsLayer` alpha；`Focus` 用 `Modifier.focusRing(2.dp, focus)`；`Hover` 用 `pointerHover` 派生（见 §7.1）。
- 系统栏：沿用 `WindowInsetsControllerCompat` 的 `isAppearanceLightStatusBars = !darkTheme`，浅色 true / 深色 false。
- 精确色值以 `design-tokens.json` 为唯一数据源；`when(LocalUiMode.current)` 增 `UiMode.Coui -> XxxCoui(...)` 分支，共享组件同增 COUI 分支，**绝不 fallback 到 Miuix**（Spec §4，P0：无空白页、无风格撕裂）。
