# 常見問題

## 沒有刷入 MuSu Next，能開啟管理器嗎？

可以。自 0.0.14 起，未安裝核心的裝置也能進入設定頁：介面風格、深色模式、語言、關於、傳送日誌都可正常使用。需要 root 的部分（超級使用者、安全稽核、快照、Sulog、內建元件）會隱藏，或顯示「未安裝 MuSu Next」的說明與安裝入口。詳見[未安裝也能先進設定頁](../features/no-root-mode.md)。

## 介面風格怎麼換？

「設定 → 介面風格」，四選一：Miuix、Material、Life Design（Beta）、COUI（Beta）。點一下立即生效，不需要重新啟動，也不影響深色 / 淺色 / AMOLED 模式。詳見[介面風格](../features/ui-styles.md)。

## MuSu Next 是否支援我的裝置？

首先，您的裝置應該能解鎖 Bootloader。如果不能，則不支援。

然後在您的裝置上安裝 MuSu Next 管理員並開啟它，如果它顯示 `不支援`，那麼您的裝置沒有官方支援的開箱即用的 Boot 映像；但您可以自行建置核心來源並整合 MuSu Next 以繼續使用。

## MuSu Next 是否需要解鎖 Bootloader？

當然需要。

## MuSu Next 是否支援模組？

支援，大多數 Magisk 模組都可以在 MuSu Next 上運作。如果您的模組需要修改 `/system` 檔案，需要元模組。MuSu Next 已內建元模組 [MuMount](../features/mumount.md)（基於 Hybrid Mount），預設停用，在「設定 → MuMount」中開啟即可；也可以自行安裝第三方元模組（如 `meta-overlayfs`），兩者互斥。其他模組功能無需元模組即可運作。請參閱 [模組指南](module.md) 以獲取更多資訊。

## MuSu Next 是否支援 Xposed ？

支援。[Dreamland](https://github.com/canyie/Dreamland) 和 [TaiChi](https://taichi.cool) 可以正常運作。LSPosed 可以使用 MuSu Next 內建的 [MuZygisk](../features/muzygisk.md)，也可以使用第三方實作 [ZygiskNext](https://github.com/Dr-TSNG/ZygiskNext)，兩者互斥，任選其一。MuZygisk 預設停用，在「設定 → MuZygisk」中開啟。

## MuSu Next 支援 Zygisk 嗎？

支援。MuSu Next 已內建 [MuZygisk](../features/muzygisk.md)（源自 ReZygisk），預設停用，在「設定 → MuZygisk」中開啟後即可使用 Zygisk 模組，內容與 Magisk 完全相同。也可以使用第三方實作 [ZygiskNext](https://github.com/Dr-TSNG/ZygiskNext)，兩者互斥，只能啟用其一。

## MuSu Next 與 Magisk 相容嗎？

MuSu Next 的模組系統與 Magisk 的 magic mount 存在衝突，如果在 MuSu Next 中啟用了任何模組，那麼整個 Magisk 將無法正常運作。

但是如果您只使用 MuSu Next 的 `su`，那么它會和 Magisk 一同運作：MuSu Next 修改 `kernel`、Magisk 修改 `ramdisk`，它們可以搭配使用。

## MuSu Next 会取代 Magisk 嗎？

我們不這樣認為，這也不是我們的目標。Magisk 對於使用者空間 Root 解決方案來說已經足夠優秀了，它會存在很長一段時間。MuSu Next 的目標是為使用者提供核心介面，而非取代 Magisk。

## MuSu Next 可以支援非 GKI 裝置嗎？

可以。但是您應該下載核心來源並整合 MuSu Next 至來源樹狀結構並自行編譯核心。

## MuSu Next 支援 Android 12 以下的裝置嗎？

影響 MuSu Next 相容性的是裝置的核心版本，它與 Android 版本並無直接關係。唯一有關聯的是：**原廠** Android 12 的裝置，一定是 5.10 或更高的核心 (GKI 裝置)；因此結論如下：

1. 原廠 Android 12 的裝置必定支援 (GKI 裝置)
2. 舊版核心的裝置 (即使是 Android 12，也可能是舊版核心) 是相容的 (您需要自行建置核心)

## MuSu Next 可以支援舊版核心嗎？

可以，目前最低支援到 4.14；更低的版本您需要手動移植它，歡迎 PR！


## 為何我的 Android 版本為 13，但核心版本卻是 "android12-5.10"？

核心版本與 Android 版本無關，如果您要使用 MuSu Next，請一律使用**核心版本**而非 Android 版本，如果你為 "android12-5.10" 的裝置寫入 Android 13 的核心，等候您的將會是開機迴圈。

## 我是 GKI1.0，能用 MuSu Next 嗎？

GKI1 與 GKI2 完全不同，所以您需要自行編譯核心。

## MuSu Next 支援 --mount-master/全域掛接命名空間嗎？

目前沒有 (未來可能會支援)，但實際上有很多種方法手動進入全域命名空間，無需 `su` 內建支援，比如：

1. `nsenter -t 1 -m sh` 可以取得一個全域 mount namespace 的 shell.
2. 在您要執行的命令前新增 `nsenter --mount=/proc/1/ns/mnt` 即可使此命令在全域 mount namespace 下執行。MuSu Next 本身也使用了 [這種方法](https://github.com/bilibiliHaoziyao/MuSuNext/blob/77056a710073d7a5f7ee38f9e77c9fd0b3256576/manager/app/src/main/java/org/musu/next/ui/util/KsuCli.kt#L115)

## MuSu Next 可以修改 Hosts 嗎？ 我要怎麼使用 AdAway？
當然。但是 MuSu Next 沒有內建的 Hosts 支持，您可以安裝 [systemless-hosts](https://github.com/symbuzzer/systemless-hosts-KernelSU-module) 來做到這一點。

## 為什麼全新安裝後模組不工作？

如果您的模組需要修改 `/system` 檔案，需要元模組來掛載 `system` 目錄。MuSu Next 已內建元模組 [MuMount](../features/mumount.md)，預設停用，在「設定 → MuMount」中開啟即可；也可以安裝第三方元模組（如 `meta-overlayfs`），兩者互斥。其他模組功能(腳本、sepolicy、system.prop)無需元模組即可運作。

**解決方案**：在「設定 → MuMount」中開啟內建的 [MuMount](../features/mumount.md)，或參閱 [Metamodule 指南](metamodule.md) 安裝第三方元模組。

## 什麼是 metamodule，為什麼需要它？

Metamodule 是一個特殊模組，為掛載常規模組提供基礎架構。請參閱 [Metamodule 指南](metamodule.md) 獲取完整說明。
