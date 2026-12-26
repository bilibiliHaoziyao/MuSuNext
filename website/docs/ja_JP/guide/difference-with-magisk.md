# Magisk との違い

MuSu Next モジュールと Magisk モジュールには多くの共通点がありますが、実装の仕組みが全く異なるため、必然的にいくつかの相違点が存在します。Magisk と MuSu Next の両方でモジュールを動作させたい場合、これらの違いを理解する必要があります。

## 似ているところ

- モジュールファイルの形式：どちらもzip形式でモジュールを整理しており、モジュールの形式はほぼ同じです。
- モジュールのインストールディレクトリ：どちらも `/data/adb/modules` に配置されます。
- システムレス：どちらもモジュールによるシステムレスな方法で /system を変更できます。
- post-fs-data.sh: 実行時間と意味は全く同じです。
- service.sh: 実行時間と意味は全く同じです。
- system.prop：全く同じです。
- sepolicy.rule：全く同じです。
- BusyBox：スクリプトは BusyBox で実行され、どちらの場合も「スタンドアロンモード」が有効です。

## 違うところ

違いを理解する前に、モジュールが MuSu Next で動作しているか Magisk で動作しているかを区別する方法を知っておく必要があります。環境変数 `KSU` を使うとモジュールスクリプトを実行できるすべての場所 (`customize.sh`, `post-fs-data.sh`, `service.sh`) で区別できます。MuSu Next では、この環境変数に `true` が設定されます。

以下は違いです：

- MuSu Next モジュールは、リカバリーモードではインストールできません。
- MuSu Next は Zygisk 実装を内蔵していません。Zygisk モジュールを使うには、[ZygiskNext](https://github.com/Dr-TSNG/ZygiskNext) などのサードパーティ製 Zygisk モジュールをモジュールのインストール機能で導入してください。同時に有効にする Zygisk 実装は一つだけにしてください。
- **モジュールマウントアーキテクチャ**：MuSu Next は [metamodule システム](metamodule.md) を使用し、マウントをメタモジュール（metamodule）に委任します。一方、Magisk はマウントをコアに組み込んでいます。MuSu Next はマウント用のメタモジュールを内蔵していないため、`meta-overlayfs` などのサードパーティ製メタモジュールをインストールして `/system` マウントを有効にします。有効にできるメタモジュールは一度に一つだけで、別のメタモジュールをインストールする際は既存のメタモジュールが警告され、マウント方式の衝突を防ぎます。
- MuSu Next モジュールにおけるファイルの置換や削除の方法は、Magisk とは全く異なります。MuSu Next は `.replace` メソッドをサポートしていません。その代わり、`mknod filename c 0 0` で同名のファイルを作成し、対応するファイルを削除する必要があります。
- BusyBox 用のディレクトリが違います。MuSu Next の組み込み BusyBox は `/data/adb/ksu/bin/busybox` に、Magisk では `/data/adb/magisk/busybox` に配置されます。**これは MuSu Next の内部動作であり、将来的に変更される可能性があることに注意してください!**
- MuSu Next は `.replace` ファイルをサポートしていません。しかし、MuSu Next はファイルやフォルダを削除したり置き換えたりするための `REMOVE` と `REPLACE` 変数をサポートしています。
- MuSu Next は `boot-completed.sh` スクリプトを追加し、Android システムの起動完了後にタスクを実行できます。
- MuSu Next は `post-mount.sh` スクリプトを追加し、モジュールマウント完了後にタスクを実行できます。
