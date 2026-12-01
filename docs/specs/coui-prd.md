# MuSu Next 管理器 0.0.14 · 产品需求与验收契约（COUI 设计语言 + 未安装进设置页）

> 状态：需求与验收契约（供设计/工程实施，供 QA 逐条验收）。本文只定义"做什么 / 为什么 / 怎么验收"，不写实现方案。
> 读者：主理人（验收）、设计师（要流程与状态）、Kotlin/Compose 前端（按 §3 事实基线落地）、QA（按 §6 EARS + §8 清单验收）
> 版本锚定：`0.0.14`（version code 由架构师定，本文不编造）
> 表达纪律：每条事实只说一次；数字可追溯；零 emoji 图标、零紫→粉渐变、零空洞占位文案。
> 事实来源：官网 `https://suqi8.github.io/coui/zh_CN/`（抓取 2026-12-01）、`CHANGELOG.md`、`manager/app/src/main/java` 现行代码、`docs/specs/life-design.md`。

---

## 1. 需求拆解与用户价值

### 1.1 需求一：新增 COUI 设计语言（第四套界面风格）

**问题陈述**：当前 App 提供 Miuix / Material / Life 三套界面风格。偏好 ColorOS 17 视觉风格的用户没有对应选择，只能用最接近的 Miuix（COUI 官网明确"基于 Miuix 构建，可从 Miuix 迁移"，见 §3.3）。

**用户价值**：给喜欢 ColorOS 17 风格的用户多一个原生选择；不牺牲已有的三套风格。

**范围（In-Scope）**：
- COUI 作为 `UiMode` 第四态加入，与前三套**同级独立**，可在设置页随时切换。
- 全量 19 页覆盖（与 Life Design 同等范围：含对话框、底部导航、WebUI），无空白页、无回退到 Miuix。
- 设置页风格选择器由三态扩为**四态**；COUI 项带 **（Beta）** 标签。
- 文案同步：COUI 风格名 + 现有 MuZygisk / MuMount 的（Beta）标签，覆盖五个语言目录（简中 / 繁中 / 繁中HK / 英 / 日）。
- 切换后不改写 ColorMode 状态，四风格互切不丢主题模式。

**不做什么（Out-of-Scope，写死）**：
| 不做 | 理由 |
|---|---|
| 改 Miuix / Material / Life 现有视觉 | 本次只新增一套，不动存量三套的组件、配色、圆角、动效 |
| 改 ColorMode 枚举（7 态不变） | COUI 是界面风格维度，与明暗/取色维度正交 |
| 新增第三方图标库依赖 | 沿用现有矢量图标，统一 SVG/矢量图标库方案由架构师锁定 |
| 引入紫→粉渐变 / emoji 图标 / 空洞占位文案 | 团队 P0 硬规则 |
| 把 COUI 设为默认风格 | 默认仍为 Miuix，避免存量用户升级后视觉突变 |

### 1.2 需求二：未安装 KernelSU 也能进设置页

**问题陈述**：现状未安装（或内核态未就绪）时 `Natives.version == null`，`KsuIsValid` 不渲染其包裹内容；设置页中需 root 的 section 被隐藏，且主页面 pager 的滑动与底部导航由 `isFullFeatured` 控制，未安装用户难以到达/使用设置页。结果是"装了才能看"——未刷入的用户无法预览界面、切换主题或查看关于信息。

**用户价值**：未刷入用户也能打开设置页，查看只读信息并配置无需 root 的项（主题/风格切换、关于、语言），降低"必须先安装才能看"的摩擦；需 root 的操作项保持隐藏，不暴露不可用的入口。

**范围（In-Scope）**：
- 未安装态可打开设置页；页内只读项与无 root 依赖的可操作项可见可用。
- 需 root 的 section 继续隐藏（沿用 `KsuIsValid` 语义，不新增绕过 root 的操作）。
- 已安装态行为与 0.0.13 完全一致（回归基线）。

**不做什么（Out-of-Scope，写死）**：
| 不做 | 理由 |
|---|---|
| 让需 root 的操作在未安装态可用 | 无 root 上下文，操作必然失败；隐藏优于展示不可用的开关 |
| 改 root/内核通信契约 | 本次仅调整可见性与入口，不动 `Natives` / ksud 契约 |
| 在未安装态显示误导性的 root 状态卡 | 只读信息可显示，但不得伪造"已连接/全部正常" |

---

## 2. 目标用户

- **主要用户**：已刷入 MuSu Next、偏好 ColorOS 17 视觉风格的 Android 用户（需求一）；已安装用户全部（回归）。
- **次要用户**：未刷入 KernelSU、想先预览 App 界面与配置非 root 项的潜在用户（需求二）。

---

## 3. 现状基线（已读代码核实，作为契约锚点）

> 事实只在此节出现一次，后文引用编号不复述。

- **F1 `UiMode`（`ui/UiMode.kt`）**：当前三态 `Miuix("miuix") / Material("material") / Life("life")`，`fromValue()` 用 `when`，`else -> Miuix`；`DEFAULT_VALUE = Miuix.value`。第四态须扩展此枚举与 `fromValue`。
- **F2 选择器映射（`SettingsScreen.kt:50-52`）**：`onSetUiModeIndex` 用 `UiMode.entries.getOrNull(index)`，`index 3` 当前为 `null` 并回退 Miuix——四态须保证 `entries[3] = COUI` 落库为 `"coui"`。
- **F3 Beta 文案（`res/values/strings.xml`）**：已有 `settings_ui_mode_life_design`（"Life Design（Beta）"）、`builtin_zygisk_title_beta`、`builtin_meta_title_beta`（均含"（Beta）"）；COUI 风格名须同格式新增并本地化到五语言目录。
- **F4 `KsuIsValid`（`ui/component/KsuValidCheck.kt`）**：`isManager && Natives.version != null` 才渲染 content；未安装时其包裹内容全部不显示。
- **F5 设置页 root section 分布**：`SettingsMiuix.kt`（L135/192/215）、`SettingsMaterial.kt`（L102/163/183）、`SettingsLife.kt`（L57/59）、`SettingsLifeSections.kt`（L51-54）、`SettingsLifeFeatureSections.kt` 均以 `KsuIsValid` 包裹需 root 项。
- **F6 主页面可达性（`MainActivity.kt:335/340/458`）**：`isFullFeatured = Natives.isFullFeatured()`；`userScrollEnabled` 初值 = `isFullFeatured`；设置页为 `page 4`。未安装时切页手势被禁用——这是"设置页整页被拦"的可达性来源。
- **F7 风格分发**：`MainActivity.kt:294-302`、`:396-401` 的 `when(uiMode)` 及各 Screen 的 `when(LocalUiMode.current)` 均为穷举分支；新增枚举值若漏改分支会回退或崩溃（见 `life-design.md` §12 历史坑）。
- **F8 COUI 定位（官网，抓取 2026-12-01）**：COUI 是"ColorOS 17 风格的 Compose MultiPlatform UI 组件库"，含设置页/对话框/菜单/选择器等组件，"基于 Miuix 构建，可从 Miuix 迁移"。官网未给出具体配色/圆角数值——视觉参数 [假设] 由设计师按官网资源定，架构师定集成方式。

---

## 4. 竞品 / 设计语言参考

| 参考 | 定位（来自来源） | 对本需求的意义 |
|---|---|---|
| COUI（`suqi8.github.io/coui`） | ColorOS 17 风格组件库，基于 Miuix | 直接设计语言来源；迁移成本低（F8） |
| Life Design（本项目 0.0.13） | 官网科技深蓝、自绘、独立四/三态之一 | 已验证"新增一套风格 + 19 页覆盖 + Beta 标签"的可行路径（`life-design.md`） |
| Miuix / Material（本项目存量） | 现有两套风格 | 存量基线，本次不动 |

**差异化**：四套风格覆盖三种截然不同的视觉取向（Miuix、Material、Life 科技深蓝、COUI ColorOS 17），用户不换 App 即可换视觉；未安装用户也可进入设置页预览与配置。

---

## 5. 优先级（RICE）

| 功能 | Reach | Impact | Confidence | Effort | Score | MVP |
|---|:---:|:---:|:---:|:---:|:---:|:---:|
| COUI 第四套风格（19 页 + 四态选择器 + 文案 + Beta 标签） | 8 | 2 | 80% | 6 | 2.13 | 是 |
| 未安装进设置页（只读可见 + root 项隐藏 + 不崩） | 6 | 2 | 80% | 3 | 3.20 | 是 |
| 已安装态回归验证 | 10 | 1 | 100% | 2 | 5.00 | 是 |

> 三项同为本次交付范围；COUI 的 Effort 最高，建议架构师关注 F7 的多 `when` 分支覆盖。用户已授权"直接做完明天验收"，范围不再裁剪。

---

## 6. EARS 验收标准

> 语法：While / When / If / Where + 系统 + 必须 / 应该 + 行为。每条标优先级，QA 按编号引用。

### 需求一：COUI 风格

- **AC-01 [P0]** When 用户在设置页选择 COUI 风格，系统必须将 `ui_mode` 写为 `"coui"`，并在不重启 Activity 的前提下立即重组为 COUI 外观。
- **AC-02 [P0]** Given 用户已选中 COUI，When 冷启动 App，系统必须通过 `UiMode.fromValue("coui")` 还原为 COUI，不得回退 Miuix。
- **AC-03 [P0]** When 用户从任意风格切换到 COUI，系统必须使全部 19 页（含对话框、底部导航、WebUI）均为 COUI 外观，无空白页、无残留其他风格、无回退 Miuix。
- **AC-04 [P0]** Where 设置页风格选择器，系统必须提供四态（Miuix / Material / Life / COUI），且第四态（`index = 3`）映射到 `UiMode.COUI` 而非回退 Miuix（对照 F2）。
- **AC-05 [P0]** If 持久化值为未识别字符串，系统必须通过 `fromValue` 的缺省分支回退 Miuix，且不得崩溃。
- **AC-06 [P0]** Where COUI 风格，系统必须在风格标签上显示"（Beta）"；MuZygisk / MuMount 的"（Beta）"标签在 COUI 下必须同样显示，不得因新增风格而丢失（对照 F3）。
- **AC-07 [P1]** Where 五个语言目录，系统必须为 COUI 风格名与（Beta）标签提供完整本地化文案，无硬编码残留（对照 F3）。
- **AC-08 [P0]** While 渲染 COUI 界面，系统必须做到零 emoji 功能图标、零紫→粉渐变、零空洞占位文案（团队 P0 硬规则）。
- **AC-09 [P0]** When 用户在四种风格间互切，系统必须保留 ColorMode（明暗/取色）状态，切换风格不得重置主题模式。
- **AC-10 [P0]** Where 所有 `when(uiMode)` 与 `when(LocalUiMode.current)` 分支，系统必须包含 COUI 分支，无遗漏导致的崩溃或错误外观（对照 F7）。

### 需求二：未安装进设置页

- **AC-11 [P0]** Given 未安装（`Natives.version == null`），When 用户进入设置页，系统必须正常打开页面，不得拦截或空白（对照 F4/F6）。
- **AC-12 [P0]** While 处于未安装态，系统必须在设置页显示只读信息与无需 root 的可操作项（至少含：界面风格切换、主题入口、关于入口、语言相关项）。
- **AC-13 [P0]** While 处于未安装态，系统必须隐藏所有需 root 的 section（沿用 `KsuIsValid`，对照 F5），不得展示可点但必然失败的 root 开关。
- **AC-14 [P0]** While 处于未安装态，When 用户点击任一可见项或在页内操作，系统不得崩溃、不得出现未捕获异常或空白屏。
- **AC-15 [P0]** Given 未安装态，Where 主页面导航，系统必须允许用户到达设置页（切页手势或底部入口不得因 `isFullFeatured` 完全阻断设置页；具体入口形态 [假设] 由设计/工程定，对照 F6）。
- **AC-16 [P1]** Given 已安装（`version != null`），When 用户使用设置页，系统行为必须与 0.0.13 一致：所有需 root section 正常显示，无回归。
- **AC-17 [P1]** While 未安装态，系统不得显示伪造的 root 连接成功/状态正常提示（只读信息可显示，但不得误导）。

**EARS 条目合计：17 条（P0 14 条 / P1 3 条）。**

---

## 7. 数据埋点与非功能要求

| 类别 | 要求 | 优先级 |
|---|---|---|
| 埋点 | `ui_mode_changed`（记录新风格值）、`settings_opened`（记录 root 态：installed/uninstalled） | P1 |
| 性能 | 风格切换在单次重组内完成，无 Activity 重启、无可见撕裂 | P0 |
| 兼容 | 未安装 / 已安装两态、四风格、五语言组合均可正常渲染 | P0 |
| 稳定 | 未安装态设置页无崩溃；`when` 分支穷举（F7） | P0 |
| 图标 | 统一 SVG/矢量图标库方案，由架构师锁定；不新增 emoji 图标 | P0 |

> 埋点仅为验证本次两个假设（新风格被使用、未安装用户确实进设置页），不采集隐私数据。

---

## 8. QA 验收清单

- **风格状态覆盖（"五态"，[假设] 解读 = 四有效风格 + 一非法值回退）**：依次将 `ui_mode` 设为 `miuix` / `material` / `life` / `coui` 及一个未识别值，验证前四态正确渲染、第五态回退 Miuix 且不崩（AC-01/02/05）。
  > [假设] 团队负责人原文"五态"按上解；若指其他维度（如五语言），请主理人确认，验收项改挂 AC-07。
- **四风格切换**：设置页四态选择器逐项切换，每项检查 19 页无空白/无回退；切换后冷启动验证持久化（AC-03/04/09）。
- **Beta 标签**：在 COUI 下检查风格标签、MuZygisk / MuMount 标签均带（Beta）（AC-06）。
- **19 页覆盖检查方法**：切到 COUI 后，遍历主页 5 个分页 + 各子页（关于/主题/WebUI/对话框/底部导航/内置组件页等），逐页截图比对，确认无 Miuix 残留（AC-03/10）。
- **未安装态**：卸载/未刷入设备上进入设置页——可打开、只读项与非 root 项可见可点、需 root section 隐藏、点击不崩（AC-11~14）。
- **已安装态**：已刷入设备走一遍设置页全部 section，与 0.0.13 基线比对无回归（AC-16）。
- **P0 硬规则**：全文检查无 emoji 图标、无紫→粉渐变、无空洞占位文案（AC-08）。

---

## 9. CHANGELOG 0.0.14 草稿（中英双语）

> 沿用 `CHANGELOG.md` 既有 Add/Change/Fix 结构。日期 [假设] 待发布时填，本文不编造具体日期与 version code。

```markdown
## [0.0.14] - YYYY-MM-DD

### Added
- 新增第四套界面风格 **COUI（Beta）**：ColorOS 17 风格，来源 COUI 组件库（suqi8.github.io/coui），
  与 Miuix / Material / Life 同级独立，全量 19 页覆盖（含对话框、底部导航、WebUI），设置内四段选择器随时切换
- 未安装 KernelSU 也可进入设置页：只读信息与无需 root 的项（界面风格、主题、关于、语言）可见可用，
  需 root 的操作项继续隐藏，点击不崩
- COUI 风格名与 MuZygisk / MuMount 的（Beta）标签补齐五语言文案（简中/繁中/繁中HK/英/日）

### Changed
- 设置页界面风格选择器由三段改为四段，第四段为 COUI（Beta）

### Fixed
- 修复未安装状态下设置页需 root section 隐藏导致整页不可用、用户无法预览与配置非 root 项的问题

### English
Added
- Added a fourth UI style, COUI (Beta): ColorOS 17 look from the COUI component library
  (suqi8.github.io/coui), on par with Miuix / Material / Life, full 19-page coverage
  (dialogs, bottom bar, WebUI), switchable via a four-option selector in Settings.
- Settings is now reachable without KernelSU installed: read-only info and non-root options
  (UI style, theme, About, language) are visible and usable; root-requiring sections stay
  hidden and no longer crash on tap.
- Added COUI style name and (Beta) tags for MuZygisk / MuMount in all five locales
  (zh-CN / zh-TW / zh-HK / en / ja).
Changed
- UI style selector in Settings expanded from three to four options; the fourth is COUI (Beta).
Fixed
- Fixed Settings being unusable when KernelSU is not installed, where root-only sections were
  hidden and users could not preview or configure non-root options.
```

---

## 10. 技术代劳表（由架构师补细节，PM 保留用户可读者）

| 决定 | PM 采用 | 为什么 | 改的代价 |
|---|---|---|---|
| COUI 集成方式 | [假设] 基于现有 Miuix 迁移（官网 F8 明示"基于 Miuix 构建"） | 复用现有组件、改动最小 | 中：如改自绘需重做 19 页 |
| 未安装态入口形态 | [假设] 沿用现有 pager 第 4 页，放开 `isFullFeatured` 对设置页的阻断 | 不动导航结构、回归面小 | 中：涉及底部栏可见性 |
| 版本号 / version code | 0.0.14 / 由架构师定 | 只写用户给定版本号 | 低 |

---

## 11. [假设] 与决策留痕

| 项 | 处理 |
|---|---|
| 用户已授权"直接做完明天验收" | 本次不弹问卷，按最合理假设推进，不确定项标 [假设] |
| "五态"含义 | [假设] = 四有效风格 + 一非法值回退；待主理人确认（见 §8） |
| COUI 视觉参数 | [假设] 由设计师按官网资源定；官网未给数值（F8） |
| 未安装态可操作项清单 | [假设] 至少含风格切换/主题/关于/语言，具体以代码可无 root 运行项为准（AC-12） |
| CHANGELOG 日期 | [假设] 占位 `YYYY-MM-DD`，发布时填 |
