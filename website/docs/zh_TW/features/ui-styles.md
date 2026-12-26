---
description: MuSu Next 的管理器提供兩套介面風格：官方 COUI（ColorOS 17）與 Material Design 3，設定內即時切換。
---

# 介面風格

> 0.1.1 起，介面風格收斂為 **COUI** 與 **Material** 兩套原生介面（非 WebView）。COUI 預設啟用，直接基於官方 COUI 元件庫（`io.github.suqi8.coui.kmp`）。

同一個管理器，兩種長相。介面風格只改變外觀，不改變功能——兩套風格都覆蓋全部管理器頁面、對話框與導覽。

## 兩套風格

| 風格 | 視覺來源 | 特徵 | 適合 |
|---|---|---|---|
| COUI（預設） | ColorOS 17 官方 COUI 元件庫 | 原生 COUI 配色、圓角、彈簧動效與按壓回饋，支援深色風格與 Monet 取色 | 喜歡 ColorOS 17 原生系統質感的使用者 |
| Material | Material Design 3 | 圓角卡片、M3 元件與語意色 | 偏好 Google Material 原生設計的使用者 |

## 從舊版升級

- 0.1.1 **移除了 Life Design 與舊版自繪 COUI（Beta）兩套分支**，原先選擇它們的使用者升級後會自動切換到官方 COUI。
- 原先使用 **Miuix** 的使用者會自動遷移到官方 COUI；設定鍵與介面選項中不再出現 Miuix 或 Life Design。

## 怎麼切換

**設定 → 介面風格**，選擇 **COUI** 或 **Material**，點一下立即生效。不需要重新啟動應用，也不會遺失深色 / 淺色設定。
