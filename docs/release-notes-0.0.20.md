## MuSu Next 0.0.20（内测）

### 新增

**动态管理器** — 运行时授权额外 APK 作为管理器，不用重刷内核

- 内核新增 `KSU_IOCTL_MANAGER_CMD`（`_IOWR('K', 23, struct ksu_manager_cmd)`），维护一份「包名 + v2 证书长度 + 证书 SHA-256 + uid」列表
- 列表持久化到 `/data/adb/ksu/.dynamic_managers`，开机由内核加载；每次验证都对着**磁盘上真实的 base.apk** 重新算签名，签名不符立即拒绝
- 管理入口：设置 → 动态管理器（四种界面风格都有入口），可开关、添加已安装应用、移除、查看证书指纹
- 命令行为（ksud）：`manager list | add <pkg> <certSize> <hash> | remove <pkg> | set-enabled <bool> | clear`，添加前用 `debug get-sign <apk>` 取签名

**管理器名称自定义（个性化第一版）**

- 设置 → 外观 → 管理器名称：自定义首页标题显示的名字，留空恢复默认
- 四种界面风格的首页标题都会跟随

### 说明

- 动态管理器**默认关闭**，需要在内核更新后手动打开
- 使用顺序：先通过「安装」把内核模块更新到 0.0.20 对应的 musu.ko，再打开动态管理器；旧内核没有这个 ioctl，页面会提示失败
- 本版共编译 8 个 KMI 的内核模块
- 个性化后续计划：应用图标更换（需要多套图标素材）、更多界面文案自定义

### 校验

- 版本 versionCode 18 / versionName 0.0.20
- 内核模块内置签名期望值不变（`0x0378` / `eeed9504…ead0`）
