# COUI · 19 页关键文案对照表（0.0.14）

> 交付人：颜好看（UI/UX 设计师） | 范围：COUI 第四套风格的关键文案清单 + Compose 资源 key 建议，不改业务代码
> 依据：`docs/specs/coui-design.md` §4（19 页清单）/ §6（Beta 标签 + 五语言同步）+ `manager/app/src/main/res/values*/strings.xml`（5 目录实测）+ `.design/coui/DESIGN.md` §0/§2 + `.design/life-design/copy-deck.md`（结构参照）
> 事实基线：
> - 语言目录 **5 个**：`values` / `values-zh-rCN` / `values-zh-rHK` / `values-zh-rTW` / `values-ja`。
> - 现有风格标签 `settings_ui_mode_life_design` 五语言均为 **「Life Design（Beta）」**；`builtin_zygisk_title_beta` / `builtin_meta_title_beta` 为 **「MuZygisk（Beta）」/「MuMount（Beta）」**（全角括号）。COUI 标签**沿用同一格式带（Beta）**。
> - 表内「已有」= 该 key 已在 5 语言存在，COUI 直接复用；「新增」= 仅为 COUI 风格说明新增的 key。

---

## 1. 风格标签：COUI 两版与建议（关键决策）

> Spec §6 AC：COUI 作为第四态可选/持久化/Beta 标签；§7：风格名带（Beta），5 语言同步。

| 版本 | 显示文本 | 使用场景 | 建议 |
|---|---|---|---|
| **带 Beta（推荐）** | **COUI（Beta）** | 设置页风格切换项、`UiMode` 枚举标签、关于页风格说明 | **采用**。与 Life Design（Beta）、MuZygisk/MuMount（Beta）完全同构，用户一眼识别"实验性第四态" |
| 不带 Beta | COUI | 仅抽屉/调试内部标识、日志 tag、代码枚举名 `UiMode.Coui` | 内部使用；**不出现在用户可见的风格选择项** |

**为什么建议带 Beta（每个决定一句理由）**
1. **一致性**：现有两个 Beta 风格/组件都用全角「（Beta）」，COUI 不带会造成"为什么它特别"的疑问（`copy-deck` 事实基线 + `ui-judgment` §一「先复用」）。
2. **预期管理**：COUI 是方案乙自绘、非官方组件库，模糊/squircle 在低端机降级为不透明——Beta 提前告知不完美（`DESIGN.md` §10 + Spec §1 Consequences）。
3. **可回退**：Beta 标签为后续转方案甲/调整视觉留余地，不承担正式承诺。
4. **术语唯一**：`COUI` 专名 5 语言不译（同 Miuix / Material / Life Design 处理），只有「（Beta）」后缀全语言同格式。

**新增 key（5 语言全量）**

| key | 英文默认 | 简体 zh-rCN | 繁体 zh-rTW | 日文 ja | 繁体 zh-rHK |
|---|---|---|---|---|---|
| `settings_ui_mode_coui` | COUI（Beta） | COUI（Beta） | COUI（Beta） | COUI（Beta） | COUI（Beta） |
| `settings_ui_mode_coui_summary` | A ColorOS-styled visual language: bright blue, large rounded cards, layered label grays. | ColorOS 风格视觉：亮蓝主色、大圆角卡片、层次化标签灰阶 | ColorOS 風格視覺：亮藍主色、大圓角卡片、層次化標籤灰階 | ColorOS 調のビジュアル：明るい青、大きな角丸カード、階層化ラベルグレー | ColorOS 風格視覺：亮藍主色、大圓角卡片、層次化標籤灰階 |

> 全角括号「（Beta）」与现有 key 逐字一致；专名 COUI 不翻译。summary 句号策略：英文与 ja 带句号、zh-rCN/zh-rHK 不带（沿用 `settings_ui_mode_life_design_summary` 同屏惯例），zh-rTW 带句号。

---

## 2. 19 页关键文案总表（中英双栏 + Compose key 建议）

> 列说明：`页面`=Spec §4 的 19 页；`中文/英文`=页面标题与关键文案（标题优先复用现有 key）；`Compose 资源 key`=建议用于 `stringResource(...)` 的 key；`状态`=已有（复用）/ 新增（COUI 专用说明）。
> 原则：**COUI 只换视觉不换文案语义**——凡标题已在 5 语言存在，一律复用，不为 COUI 复制一套同义词；只为"风格名"与"COUI 专属说明"新增 key。

| # | 页面 | 中文 | English | Compose 资源 key | 状态 |
|---|---|---|---|---|---|
| 1 | 首页 Home | 主页 | Home | `home` | 已有 |
| 2 | 超级用户 SuperUser | 超级用户 | Superuser | `superuser` | 已有 |
| 3 | 安全 Safety | 安全 | Safety | `safety` | 已有 |
| 4 | 模块 Module | 模块 | Module | `module` | 已有 |
| 5 | 设置 Settings | 设置 | Settings | `settings` | 已有 |
| 6 | 模块仓库 ModuleRepo | 模块仓库 | Module Repo | `module_repos` | 已有 |
| 7 | 脚本 ScriptRun | 运行脚本 | Run script | `script_run_title` | 已有 |
| 8 | 刷入 Flash | 刷写中 / 刷写完成 / 刷写失败 | Flashing / Flash success / Flash failed | `flashing` / `flash_success` / `flash_failed` | 已有 |
| 9 | 安装 Install | 安装 / 下一步 / 选择分区 | Install / Next / Select partition | `install` / `install_next` / `install_select_partition` | 已有 |
| 10 | 关于 About | 关于 | About | `about` | 已有 |
| 11 | 主题 ColorPalette | 主题设置 / 蓝色 / 红色 | Theme / Blue / Red | `settings_theme` / `color_blue` / `color_red` | 已有 |
| 12 | 模板 Template | 模板 | Template | `profile_template` | 已有 |
| 13 | 模板编辑 TemplateEditor | 保存修改 | Save changes | `settings_profile_template`（模板管理入口） | 已有（复用入口文案） |
| 14 | 环境检测 EnvCheck | 环境检测 | Environment check | `envcheck_title` | 已有 |
| 15 | 快照 Snapshot | 快照备份与恢复 | Snapshot backup & restore | `snapshot_title` | 已有 |
| 16 | 日志 Sulog | SU 日志未启用 / 按类型筛选 | SU log is not enabled / Filter by type | `sulog_disabled_title` / `sulog_filter_title` | 已有 |
| 17 | 内置组件 Builtin | MuZygisk / MuMount | MuZygisk / MuMount | `builtin_zygisk_title_beta` / `builtin_meta_title_beta` | 已有（均带 Beta） |
| 18 | 执行动作 ExecuteModuleAction | 重启生效 | Reboot to apply | `reboot_to_apply` | 已有 |
| 19 | 内置 Zygisk/Metamodule（Builtin 子页） | 强制开启警告 | Force-enable warning | `builtin_force_dialog_title` | 已有 |

### 2.1 COUI 专属新增 key（风格切换相关，与 19 页标题分开）

| key | 中文 | English | 用途 |
|---|---|---|---|
| `settings_ui_mode_coui` | COUI（Beta） | COUI（Beta） | 第四态标签（§1） |
| `settings_ui_mode_coui_summary` | ColorOS 风格视觉：亮蓝主色、大圆角卡片、层次化标签灰阶 | A ColorOS-styled visual language: bright blue, large rounded cards, layered label grays. | 第四态一句话说明（§1） |

> 不产出重启文案：架构师实测切换风格无需重启 Activity，故不写「重启生效 / 再启动后生效」类说明（与 Life 同处理）。`reboot_to_apply` 在 #18 是"执行模块动作"的语义，与风格切换无关，不可混用。

---

## 3. 可直接粘贴的 strings.xml 片段（5 目录，仅新增 key）

### 3.1 `values/strings.xml`（英文默认）
```xml
    <string name="settings_ui_mode_coui">COUI（Beta）</string>
    <string name="settings_ui_mode_coui_summary">A ColorOS-styled visual language: bright blue, large rounded cards, layered label grays.</string>
```

### 3.2 `values-zh-rCN/strings.xml`（简体中文）
```xml
    <string name="settings_ui_mode_coui">COUI（Beta）</string>
    <string name="settings_ui_mode_coui_summary">ColorOS 风格视觉：亮蓝主色、大圆角卡片、层次化标签灰阶</string>
```

### 3.3 `values-zh-rTW/strings.xml`（繁体中文·台湾）
```xml
    <string name="settings_ui_mode_coui">COUI（Beta）</string>
    <string name="settings_ui_mode_coui_summary">ColorOS 風格視覺：亮藍主色、大圓角卡片、層次化標籤灰階。</string>
```

### 3.4 `values-ja/strings.xml`（日文）
```xml
    <string name="settings_ui_mode_coui">COUI（Beta）</string>
    <string name="settings_ui_mode_coui_summary">ColorOS 調のビジュアル：明るい青、大きな角丸カード、階層化ラベルグレー。</string>
```

### 3.5 `values-zh-rHK/strings.xml`（繁体中文·香港）
```xml
    <string name="settings_ui_mode_coui">COUI（Beta）</string>
    <string name="settings_ui_mode_coui_summary">ColorOS 風格視覺：亮藍主色、大圓角卡片、層次化標籤灰階</string>
```

---

## 4. 术语与语气决策（按知识库条款定译法）

- **D1 · COUI 不本地化，保留英文专名。** COUI 是 ColorOS 风格专名，与 Miuix / Material / Life Design 同级；译出「酷欧爱」无意义且破坏术语唯一性。依据：`i18n.md` §一专名全语言同值。**仅 summary 做本地化**，让非英文用户理解它长什么样。
- **D2 · 两版标签取「带 Beta」，理由见 §1 四条。** 不带 Beta 版仅内部标识，不进入 `stringResource` 用户可见集。
- **D3 · 层级化标签灰阶 → 「层次化标签灰阶」（简）/「層次化標籤灰階」（繁）/「階層化ラベルグレー」（日）。** 直接来自 `DESIGN.md` §0 设计主张，不用「渐变灰」「高级灰」等无法验收的词（`contract-prose` §一/§三）。
- **D4 · 大圆角卡片 → 「大圆角卡片」。** 对应官方"Card 默认 24dp"身份，不用「圆润」「柔和」等主观形容词。
- **D5 · 亮蓝主色 → 「亮蓝主色」。** 官方 `#0080FF`，与深色 `#1A8CFF` 同族；不写「科技蓝」「深邃蓝」。
- **D6 · 文案五目录齐全、无 emoji、无占位。** 全部条目纯文本，不含 Welcome / Lorem / TODO / 待补充（本团 P0 + `design-tells`）。
- **D7 · 标题类 key 一律不带句号。** summary 按语言惯例（en/ja/zh-rTW 带，zh-rCN/zh-rHK 不带），与 `settings_ui_mode_life_design_summary` 同屏一致（`contract-prose` §三）。

---

## 5. 前端落地检查清单

**新增 key（2 个 × 5 语言 = 10 条）**
- [ ] `values/strings.xml`：新增 `settings_ui_mode_coui`、`settings_ui_mode_coui_summary`
- [ ] `values-zh-rCN/strings.xml`：同上（简体，summary 不带句号）
- [ ] `values-zh-rTW/strings.xml`：同上（繁体，summary 带句号）
- [ ] `values-ja/strings.xml`：同上（日文，summary 带句号）
- [ ] `values-zh-rHK/strings.xml`：同上（繁体，summary 不带句号）

**前端集成动作（非本交付范围，需前端执行）**
- [ ] `UiMode.kt` 枚举新增 `Coui("coui")`；`fromValue` 增 `Coui.value -> Coui`，复核 `else -> Miuix` 兜底语义（转架构师确认默认值）
- [ ] 19 页每页 `when(LocalUiMode.current)` 增 `UiMode.Coui -> XxxCoui(...)`；共享组件（BottomBar / SideRail / Dialog / StatusTag / RebootListPopup / UninstallDialog / ChooseKmiDialog / Markdown / ProfileConfig）同增 COUI 分支，**绝不 fallback 到 Miuix**（Spec §4 P0）
- [ ] 风格切换项 `items` 由 `UiMode.entries.map { it.name }` 改为 `stringResource` 列表，四态顺序固定 Miuix → Material → Life Design → COUI
- [ ] `selectedIndex` 由三段硬编码改为四段映射
- [ ] 伪本地化 / 最长的英文 `coui_summary` 在下拉项中不截断、不撑破布局（`i18n` §八）

**advisory（不阻塞交付）**
- [ ] 是否给 Miuix / Material 也各配 `*_summary` 做四态说明对称（本次按最小范围只给 Life/COUI 配说明）
- [ ] Beta 退出策略：COUI 转正式时统一去掉 5 语言 `（Beta）` 后缀（与 Life 同机制）
