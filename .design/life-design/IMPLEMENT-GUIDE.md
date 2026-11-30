# Life Design 页面实现约定（第二波 · 4 组共享）

> 唯一依据：`docs/specs/life-design.md`（规格契约）+ 本文件（共享 API 与移植模式）+ 对应 `XxxMaterial.kt`（业务逻辑参考）。
> 地基已完成：UiMode 三态、LifeTheme/LifeScaffold/LifeTokens、`ui/component/life/` 共享组件、骨架、设置选择器、五语言文案、版本号 14/0.0.13、Beta 标记。编译已通过。

## 你的任务
把地基里每个 `when (LocalUiMode.current) { UiMode.Life -> Unit }` 占位，替换成真实 Life 页面实现，并新建对应的 `XxxLife.kt`。**只换 UI 层，业务逻辑/state/actions/导航全部照抄同页 Material 分支**——Life 是第三套视觉，不是新功能。

## 移植铁律（P0，违反即退回）
1. **业务零改动**：state 字段、ViewModel 调用、事件处理、导航 Route、参数签名一律照抄 Material 分支。你只重写「长什么样」，不重写「做什么」。
2. **禁 Miuix/Material3 外观组件**：不 import `top.yukonga.miuix.kmp.*`、不用 `androidx.compose.material3.{Scaffold,Card,Button,Switch,TopAppBar,...}`。允许 `androidx.compose.foundation.*`、`material3.ColorScheme` 数据类型、`Icons.*` 矢量、`androidx.compose.animation.*`。
3. **颜色只走 token**：除 `LifeTokens.kt` 外，任何 Life 文件不得出现 `Color(0xFF...)`。一律用 `LocalLifePalette.current` 的字段（`background/surface/surfaceAlt/outline/primary/onPrimary/accent/text/textMuted/danger/success/info/warning/focusRing/*Bg/*Tint/tintAlpha/isDark/isAmoled/glowEnabled`）。
4. **禁 emoji**、禁紫→粉渐变。
5. **单文件 ≤300 行**：超了就拆（如 `XxxLife.kt` + `XxxLifeSections.kt`），每个单一职责。
6. **字体只用两档**：`LifeType.regular(W400)` / `LifeType.semiBold(W600)`，禁 500/700；字号只用 meta/caption/body/title/display。数字文本用 `fontFamily = LifeType.mono`。
7. **圆角只用** `LifeRadius.r4/r8/r12/r16`（禁全圆胶囊）；**间距只用** `LifeSpace.*`；**动效只用** `LifeMotion.*`（80/150/200ms，禁回弹/旋转）。

## 共享组件 API（已实现，直接调用，不要重造）

### 主题与容器
- `LifeMuSuNextTheme(appSettings, content)` —— 主题壳（地基已接好，页面不用管）
- `LocalLifePalette.current: LifePalette` —— 取色，字段见上
- `LifeScaffold(modifier, topBar, bottomBar, containerColor, content)` —— 页面容器（`ui/theme/LifeScaffold.kt`）
- 刻度对象：`LifeSpace`（xs/sm/md/lg/xl/xxl/xxxl/xxxxl + gutter/cardPadding/listItemGap/sectionGap/groupGap/touchTarget/hairline/focusRingWidth/focusRingOffset）、`LifeRadius`（r4/r8/r12/r16）、`LifeType`（meta/caption/body/title/display + regular/semiBold/mono + 各 LineHeight）、`LifeMotion`（InstantMs/ConfirmMs/... ）

### 组件（`ui/component/life/`）
- `LifeTopBar(title, modifier?, navigationIcon?, navigationIconContentDescription?, onNavigationClick?, actions?)` —— 页头，56dp 固定
- `LifeBottomBar(navigationBadge, modifier?)` —— 底部导航
- `LifeSideRail(navigationBadge, modifier?)` —— 侧边导航
- `LifeCard(modifier?, highlighted?, onClick?, content)` / `LifeGroupCard(modifier?, content)` —— 卡片/分组卡
- `LifeListItem(title, modifier?, value?, subtitle?, icon?, onClick?, trailing?, showChevron?, showDivider?, enabled?)` —— 设置/列表行
- `LifeSwitch(checked, onCheckedChange, modifier?, label?, enabled?)` —— 开关
- `LifeTag(text, modifier?, tone, icon?, mono?)` / `LifeStatusTag(text, modifier?, tone, icon?)` —— 标签；tone 用 `LifeTone.{Info,Warning,Danger,Success,Neutral}`
- `LifeButton(text, onClick, modifier?, style?, enabled?, loading?, icon?)` —— 按钮；style 用 `LifeButtonStyle.{Primary,Secondary,Destructive,Ghost}`
- `LifePrimitives.kt` 的 `LifeText/LifeIcon/Modifier.lifePressable` 是 `internal`，页面直接用上层组件即可。

> 具体参数名以文件里的函数签名为准（先 Read 组件文件确认）。若某组件缺你要的参数，**不要改共享组件**，用 `Box/Row/Column` + token 自行组合，并在回传 advisory 里说明。

## 移植模式（标准流程）
1. Read 同页 `XxxMaterial.kt` 全文 + 对应 `XxxScreen.kt` 的 when 分支。
2. 新建 `XxxLife.kt`：函数签名与 Material 分支完全一致（同名同参，如 `fun HomePagerLife(state: HomeUiState, actions: HomeActions, bottomInnerPadding: Dp)`）。
3. 用 Life 组件 + token 重建 UI 树；保留所有 `state` 读取、`actions` 回调、副作用（`LaunchedEffect` 等）、条件逻辑。
4. 在 `XxxScreen.kt` 把 `UiMode.Life -> Unit` 换成 `UiMode.Life -> XxxLife(...)`（参数照抄 Material 分支）。
5. 多 when 页（ModuleRepo/Safety/ScriptRun/Template）**每一组都要换**，否则子页回退（坑 K2）。

## 完成门禁（每组自查）
```bash
cd /workspace/MuSuNext/manager
./gradlew :app:compileDebugKotlin                    # 必须 BUILD SUCCESSFUL
# 本组 Life 页裸色（除 LifeTokens，应空）
grep -rn 'Color(0xFF' app/src/main/java/org/musu/next/ui/screen/<你的组目录> --include='*Life.kt'
# emoji（应空）
grep -rnP '[\x{1F000}-\x{1FAFF}\x{2600}-\x{27BF}]' app/src/main/java/org/musu/next/ui/screen/<你的组目录> --include='*Life.kt'
# 单文件超 300 行（应空）
find app/src/main/java/org/musu/next/ui -name '*Life.kt' | xargs wc -l | awk '$1>300 {print "OVER:",$0}'
```

## 回传格式
```
verdict: pass | fail
blocking: [...]
advisory: [...]
evidence: [...]
pages_done: [{Screen文件, 新Life文件, 替换的占位处数}]
compile_result: <结果>
```
