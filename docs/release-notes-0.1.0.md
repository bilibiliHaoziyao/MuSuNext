## MuSu Next 0.1.0

正式版。跟进上游 KernelSU **v3.3.2** 的内核、UAPI 与 ksud 更新，并移除内建 MuMount / MuZygisk。

### 重点变化

- **移除内建 MuMount 与 MuZygisk**：设置页不再提供「内置组件」入口，`ksud builtin` 命令与内嵌组件包已删除。需要挂载模块（修改 `/system` 等）或 Zygisk 的用户，请在「模块」页安装第三方 metamodule（如 meta-overlayfs）和 Zygisk 模块；普通模块与 metamodule 支持保持完整，APK 体积也更小。
- **跟进上游 KernelSU v3.3.2**：
  - UAPI 升级至 **v7**，支持 UID policy 快照与变更通知
  - 音量上键进 **fastbootd 救援**（动态分区机型）
  - late-load 切换 init 挂载命名空间、禁用 execve 钩子
  - `sepolicy` 补丁强制 `LOAD_POLICY` 权限校验、SELinux 非导出符号 kallsyms 解析
  - 修复 `android17-6.18` 符号命名空间导入；安全模式禁装模块；模块 ID 校验加固
- **安全与性能小改进**：ksud 开机释放内置二进制时已有文件跳过解压；`zip` 升级到 9、更新 `prop-rs-android`。

### 从旧版本升级须知

1. **内核模块需要同步更新**：本版内核新增上游 ioctl 23/24/25，MuSu 动态管理器的 ioctl 从 23 移到 26；UAPI 版本变为 7。请通过管理器「安装」更新内核模块（LKM 已内置在 APK 中），不要沿用 0.0.20 的内核模块。
2. **原先开着内建 MuMount / MuZygisk 的用户**：升级后内建组件会被移除，不再自动挂载或注入。请在「模块」页安装需要的第三方 metamodule / Zygisk 模块后重启；旧的 `builtin` 配置不会再被读取。
3. **动态管理器**：与 SukiSU 语义一致（条目注册即通过 `is_manager()`），重启后会重新核验 APK 签名。第三方管理器自身界面是否显示「已激活」取决于它自己的探活逻辑。

### 版本与校验

- versionName：`0.1.0`，versionCode：`20`
- 包名：`org.musu.next`，签名证书与历史正式版一致，可直接覆盖安装
