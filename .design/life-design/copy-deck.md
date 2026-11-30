# Life Design · 多语言文案对照表（0.0.13）

> 交付人：许清楚（产品经理） | 范围：仅文案清单，不改业务代码
> 实测来源：`manager/app/src/main/res/values*/strings.xml`（5 个目录）+ `ui/screen/settings/Settings{Miuix,Material}.kt` + `ui/UiMode.kt` + 设计师 `DESIGN.md`
> 事实基线：Language 目录 **5 个**（values / values-zh-rCN / values-zh-rTW / values-ja / values-zh-rHK）。`settings_ui_mode`、`settings_ui_mode_summary` 现仅 values、zh-rCN、zh-rHK 有，**zh-rTW、ja 缺失**（本次补齐）。

---

## 1. key × 5 语言文案总表

标记说明：`（已有）`=该目录已存在同名 key，无需改动，此行列值为现状参照；`补齐`=该目录缺失需新增；`新增`=全语言新增 key。

| key | 用途 | 状态 | values（英文默认） | values-zh-rCN | values-zh-rTW | values-ja | values-zh-rHK |
|---|---|---|---|---|---|---|---|
| `settings_ui_mode` | 设置项标题 | 补齐 TW/ja | UI Style（已有） | 界面风格（已有） | 介面風格 **补齐** | UI スタイル **补齐** | 介面風格（已有） |
| `settings_ui_mode_summary` | 设置项副标题 | 补齐 TW/ja | Choose the interface style.（已有） | 选择应用的界面风格（已有） | 選擇應用的介面風格。 **补齐** | アプリの UI スタイルを選択します。 **补齐** | 選擇介面顯示風格（已有） |
| `settings_ui_mode_miuix` | 三态标签·Miuix | 新增 | Miuix | Miuix | Miuix | Miuix | Miuix |
| `settings_ui_mode_material` | 三态标签·Material | 新增 | Material | Material | Material | Material | Material |
| `settings_ui_mode_life_design` | 三态标签·Life（专名不译） | 新增 | Life Design | Life Design | Life Design | Life Design | Life Design |
| `settings_ui_mode_life_design_summary` | Life 项一句话说明 | 新增 | An independent visual style, distinct from Miuix and Material. | 独立于 Miuix 和 Material 的视觉风格 | 獨立於 Miuix 與 Material 的視覺風格。 | Miuix や Material とは独立したビジュアルスタイルです。 | 獨立於 Miuix 和 Material 的視覺風格 |

**不产出重启文案**：架构师实测切换风格无需重启 Activity，故不写「重启生效 / 再启动后生效」类说明；`life_design_summary` 只陈述「独立视觉风格」这一事实。

---

## 2. 可直接粘贴的 strings.xml 片段（5 目录）

插入位置建议：紧跟各文件现有 `settings_ui_mode_summary` 之后；zh-rTW 与 ja 无该 key，紧跟 `settings_theme` 系列之后即可。

### 2.1 `manager/app/src/main/res/values/strings.xml`（英文默认）
```xml
    <string name="settings_ui_mode_miuix">Miuix</string>
    <string name="settings_ui_mode_material">Material</string>
    <string name="settings_ui_mode_life_design">Life Design</string>
    <string name="settings_ui_mode_life_design_summary">An independent visual style, distinct from Miuix and Material.</string>
```

### 2.2 `manager/app/src/main/res/values-zh-rCN/strings.xml`（简体中文）
```xml
    <string name="settings_ui_mode_miuix">Miuix</string>
    <string name="settings_ui_mode_material">Material</string>
    <string name="settings_ui_mode_life_design">Life Design</string>
    <string name="settings_ui_mode_life_design_summary">独立于 Miuix 和 Material 的视觉风格</string>
```

### 2.3 `manager/app/src/main/res/values-zh-rTW/strings.xml`（繁体中文·台湾，含补齐）
```xml
    <string name="settings_ui_mode">介面風格</string>
    <string name="settings_ui_mode_summary">選擇應用的介面風格。</string>
    <string name="settings_ui_mode_miuix">Miuix</string>
    <string name="settings_ui_mode_material">Material</string>
    <string name="settings_ui_mode_life_design">Life Design</string>
    <string name="settings_ui_mode_life_design_summary">獨立於 Miuix 與 Material 的視覺風格。</string>
```

### 2.4 `manager/app/src/main/res/values-ja/strings.xml`（日文，含补齐）
```xml
    <string name="settings_ui_mode">UI スタイル</string>
    <string name="settings_ui_mode_summary">アプリの UI スタイルを選択します。</string>
    <string name="settings_ui_mode_miuix">Miuix</string>
    <string name="settings_ui_mode_material">Material</string>
    <string name="settings_ui_mode_life_design">Life Design</string>
    <string name="settings_ui_mode_life_design_summary">Miuix や Material とは独立したビジュアルスタイルです。</string>
```

### 2.5 `manager/app/src/main/res/values-zh-rHK/strings.xml`（繁体中文·香港）
```xml
    <string name="settings_ui_mode_miuix">Miuix</string>
    <string name="settings_ui_mode_material">Material</string>
    <string name="settings_ui_mode_life_design">Life Design</string>
    <string name="settings_ui_mode_life_design_summary">獨立於 Miuix 和 Material 的視覺風格</string>
```

---

## 3. 术语与语气决策说明（按知识库条款定译法）

**D1 · Life Design 不本地化，保留英文专名。** 三个风格名 Miuix / Material / Life Design 是同级专名（前者为库名、次者为设计规范名、后者为本产品风格名），现有 Miuix/Material 从未翻译。译出「生活设计 / ライフデザイン」会让同一风格出现多个名字，破坏术语唯一性。依据：`i18n.md` §一「每个 key 在所有语言里必须齐全」与「同一文案多处复用提到 common」——专名即全语言同值；设计师 `DESIGN.md` 全文统一书写 "Life Design"。**仅一句话说明（`life_design_summary`）做本地化**，让非英文用户理解它是独立风格。

**D2 · 三态标签全套新增（Miuix/Material/Life），而非只加 Life。** 现状 `SettingsMiuix.kt:161` / `SettingsMaterial.kt:136` 用 `UiMode.entries.map { it.name }` 直接拿枚举名做标签，未走 string 资源。若只给 Life 建 key，三态数据来源不一致，无法保证「像另外两种一样齐全」。故三个标签 key 成对补齐，前端把 `items` 改为 `stringResource` 列表即可统一（前端集成动作，本次不改代码）。

**D3 · 句号策略：以该语言既有同类条目为准。** 英文 summary 带句号（`Choose the interface style.`）、ja 带（`…を選択します。`）、zh-rTW 带（`選擇應用的主題模式。`），故补齐的 TW/ja summary 与新增的 life summary 在这三种语言带句号；zh-rCN / zh-rHK 现有 `settings_ui_mode_summary` 不带句号，故新增 life summary 不带。依据：`contract-prose.md` §三「中文短提示不写句号」定简繁中文基调；「术语与现有文案一致」优先于统一标点，避免新条目与同屏旧条目割裂。标题类 key 一律不带句号。

**D4 · 措辞对齐既有样式。** 标题沿用「界面风格 / 介面風格 / UI スタイル」（TW 用「介面」见 `strings.xml:206`；ja 保留 "UI" 片假名，与 `テーマ` 并列）；summary 沿用「選擇應用的… / アプリの…を選択します。」句式。Life 说明用「独立 + 视觉风格」直译，不引入「生态 / 赋能 / 沉浸式」等无法验收的词（`contract-prose.md` §一、§三）。

**D5 · 专名无 emoji、无占位。** 全部条目为纯文本，不含 emoji、不含 Welcome / Lorem / TODO / 待补充。

---

## 4. 前端落地检查清单

**补齐缺失 key（2 目录 × 2 key = 4 条）**
- [ ] `values-zh-rTW/strings.xml`：新增 `settings_ui_mode`、`settings_ui_mode_summary`
- [ ] `values-ja/strings.xml`：新增 `settings_ui_mode`、`settings_ui_mode_summary`

**新增 key（4 个 × 5 语言 = 20 条）**
- [ ] `settings_ui_mode_miuix`（5 语言）
- [ ] `settings_ui_mode_material`（5 语言）
- [ ] `settings_ui_mode_life_design`（5 语言，均填 "Life Design"）
- [ ] `settings_ui_mode_life_design_summary`（5 语言）

**前端集成动作（非本交付范围，需前端执行）**
- [ ] 两个设置页 `items` 由 `UiMode.entries.map { it.name }` 改为对应 `stringResource` 列表，三态顺序固定 Miuix → Material → Life Design
- [ ] `selectedIndex` 由两段硬编码（`if (uiState.uiMode == UiMode.Material.value) 1 else 0`）改为三段映射
- [ ] `UiMode` 枚举新增第三态后，复核 `UiMode.fromValue` 的 `else -> Miuix` 兜底语义（转架构师确认默认值）
- [ ] 伪本地化 / 最长的英文 life summary 在下拉项中不截断、不撑破布局（`i18n.md` §八）

**待产品决策（advisory，不阻塞本次交付）**
- [ ] 是否给 Miuix / Material 也各配一条 `*_summary` 以做三态说明对称（本次按最小范围只给 Life 配说明）
