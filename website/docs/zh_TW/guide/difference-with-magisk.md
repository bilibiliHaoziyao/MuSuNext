# MuSu Next 與 Magisk 的差異 {#difference-with-magisk}

儘管 MuSu Next 模組和 Magisk 模組之間有許多相似之處，但由於它們完全不同的實作機制，不可避免地存在一些差異；如果您想讓您的模組同時在 Magisk 和 MuSu Next 上運作，那麼您必須瞭解這些差異。

## 相同之處 {#similarities}

- 模組檔案格式：都以 Zip 的格式組織模組，並且模組的格式幾乎相同
- 模組安裝目錄：都位於 `/data/adb/modules`
- 無系統修改：都支援透過模組以無系統修改的方式來更改 `/system`
- `post-fs-data.sh`：執行階段和語義完全相同
- `service.sh`：執行階段和語義完全相同
- `system.prop`：完全相同
- `sepolicy.rule`：完全相同
- BusyBox：指令碼在 BusyBox 中以「獨立模式」執行

## 不同之處 {#differences}

在瞭解不同之處之前，您需要知道如何區分您的模組是在 MuSu Next 還是 Magisk 中執行；在所有可以執行模組指令碼的位置 (`customize.sh`, `post-fs-data.sh`, `service.sh`)，您都可以使用環境變數 `KSU` 來區分，在 MuSu Next 中，這個環境變數將被設定為 `true`。

以下是一些不同之處：

1. MuSu Next 的模組無法在 Recovery 中安裝。
2. MuSu Next 不內建 Zygisk 實作。如需使用 Zygisk 模組，請透過模組安裝機制安裝第三方 Zygisk 模組，例如 [ZygiskNext](https://github.com/Dr-TSNG/ZygiskNext)；同一時間只應啟用一種 Zygisk 實作。
3. **模組掛載架構**：MuSu Next 使用 [metamodule 系統](metamodule.md)，掛載由元模組（metamodule）負責，而 Magisk 將掛載內建於其核心中。MuSu Next 不內建掛載用元模組；請安裝 `meta-overlayfs` 等第三方元模組以啟用 `/system` 掛載。同一時間只能存在一個生效的元模組——安裝新元模組前會提示現有元模組，以避免兩個掛載方案衝突。
4. MuSu Next 模組取代或刪除檔案與 Magisk 完全不同。MuSu Next 不支援 `.replace` 方法，相反，您需要透過 `mknod filename c 0 0` 建立相同名稱的資料夾以刪除對應檔案。
5. BusyBox 的目錄不同。MuSu Next 內建的 BusyBox 在 `/data/adb/ksu/bin/busybox`，而 Magisk 在 `/data/adb/magisk/busybox`。**注意此為 MuSu Next 內部行為，未來可能會變更！**
6. MuSu Next 不支援 `.replace` 檔案；但 MuSu Next 支援 `REPLACE` 和 `REMOVE` 變數以移除或取代檔案與資料夾。
7. MuSu Next 新增了 `boot-completed.sh` 腳本，以便在 Android 系統啟動完成後執行某些任務。
8. MuSu Next 新增了 `post-mount.sh` 腳本，以便在模組掛載完成後執行某些任務。
