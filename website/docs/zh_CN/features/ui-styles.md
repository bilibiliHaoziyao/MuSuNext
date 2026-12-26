---
description: MuSu Next 的管理器提供两套界面风格：官方 COUI（ColorOS 17）与 Material Design 3，设置内即时切换。
---

# 界面风格

> 0.1.1 起，界面风格收敛为 **COUI** 与 **Material** 两套原生界面（非 WebView）。COUI 默认启用，直接基于官方 COUI 组件库（`io.github.suqi8.coui.kmp`）。

同一个管理器，两种长相。界面风格只改变外观，不改变功能——两套风格都覆盖全部管理器页面、对话框与导航。

## 两套风格

| 风格 | 视觉来源 | 特征 | 适合 |
|---|---|---|---|
| COUI（默认） | ColorOS 17 官方 COUI 组件库 | 原生 COUI 配色、圆角、弹簧动效与按压反馈，支持深色风格与 Monet 取色 | 喜欢 ColorOS 17 原生系统质感的用户 |
| Material | Material Design 3 | 圆角卡片、M3 组件与语义色 | 偏好 Google Material 原生设计的用户 |

## 从旧版升级

- 0.1.1 **移除了 Life Design 与旧版自绘 COUI（Beta）两套分支**，原先选择它们的用户升级后会自动切换到官方 COUI。
- 原先使用 **Miuix** 的用户会自动迁移到官方 COUI；设置键与界面选项中不再出现 Miuix 或 Life Design。
- 旧版的自绘仿制控件已废弃，COUI 界面现在直接使用官方库组件，具备 ColorOS 17 的原生圆角、字阶、动效与材质表现。

## 怎么切换

**设置 → 界面风格**，选择 **COUI** 或 **Material**，点一下立即生效。

- 不需要重启应用。
- 切换风格**不会**丢失你的主题深浅色设置；COUI 界面下的 Monet 动态取色开关独立记忆。
- 选择会持久化，下次启动沿用。

## 设计说明

- COUI 界面直接使用官方库的组件与主题 token（`COUITheme.colorScheme` / `COUITheme.textStyles`），不混用自绘仿制控件。
- COUI 默认遵循系统深色风格（增强 / 适中 / 柔和），并支持 ColorOS 17 字重与字体渲染。
