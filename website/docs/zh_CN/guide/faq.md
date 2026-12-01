# 常见问题

## 没有刷入 MuSu Next，能打开管理器吗？

可以。自 0.0.14 起，未安装内核的设备也能进入设置页：界面风格、深色模式、语言、关于、发送日志都可正常使用。需要 root 的部分（超级用户、安全审计、快照、Sulog、内置组件）会隐藏，或显示「未安装 MuSu Next」的说明与安装入口。详见[未安装也能先进设置页](../features/no-root-mode.md)。

## 界面风格怎么换？

「设置 → 界面风格」，四选一：Miuix、Material、Life Design（Beta）、COUI（Beta）。点一下立即生效，不需要重启，也不影响深色 / 浅色 / AMOLED 模式。详见[界面风格](../features/ui-styles.md)。

## MuSu Next 是否支持我的设备？

首先，您的设备应该能够解锁 bootloader。 如果不能，则不支持。

然后在你的设备上安装 MuSu Next 管理器并打开它，如果它显示 `不支持` ，那么你的设备没有官方支持的开箱即用的 boot image；但你可以自己编译内核集成 MuSu Next 进而使用它。

## MuSu Next 是否需要解锁 Bootloader？

当然需要。

## MuSu Next 是否支持模块？

支持。如果您的模块需要修改 `/system` 文件，则需要元模块。MuSu Next 已内建 [MuMount](../features/mumount.md)（基于 Hybrid Mount），默认禁用，在「设置 → MuMount」中开启即可；也可以自行安装第三方元模块（如 `meta-overlayfs`），二者互斥。其他模块功能无需元模块。请查阅 [模块](module.md)。

## MuSu Next 是否支持 Xposed？

支持。LSPosed 可以使用 MuSu Next 内建的 [MuZygisk](../features/muzygisk.md)，也可以使用第三方实现 [ZygiskNext](https://github.com/Dr-TSNG/ZygiskNext)，二者互斥，任选其一。MuZygisk 默认禁用，在「设置 → MuZygisk」中开启。

## MuSu Next 支持 Zygisk 吗？

支持。MuSu Next 已内建 [MuZygisk](../features/muzygisk.md)（源自 ReZygisk），默认禁用，在「设置 → MuZygisk」中开启后即可使用 Zygisk 模块，内容与 Magisk 完全相同。也可以使用第三方实现 [ZygiskNext](https://github.com/Dr-TSNG/ZygiskNext)，二者互斥，只能启用其一。

## MuSu Next 与 Magisk 兼容吗？

MuSu Next 的模块系统与 Magisk 的 magic mount 有冲突，如果 MuSu Next 中启用了任何模块，那么整个 Magisk 将无法工作。

但是如果你只使用 MuSu Next 的 `su`，那么它会和 Magisk 一起工作：MuSu Next 修改 `kernel` 、 Magisk 修改 `ramdisk`，它们可以一起工作。

## MuSu Next 会替代 Magisk 吗？

我们不这么认为，这也不是我们的目标。Magisk 对于用户空间 root 解决方案来说已经足够好了，它会存活很久。MuSu Next 的目标是为用户提供内核接口，而不是替代 Magisk。

## MuSu Next 可以支持非 GKI 设备吗？

可以。但是你应该下载内核源代码并将 MuSu Next 集成到源代码树中并自己编译内核。

## MuSu Next 支持 Android 12 以下的设备吗？

影响 MuSu Next 兼容性的是设备内核的版本，它与设备的 Android 版本没有直接的关系。唯一有关联的是：**出厂** Android 12 的设备，一定是 5.10 或更高的内核（GKI 设备）；因此结论如下：

1. 出厂 Android 12 的设备必定是支持的（GKI 设备）
2. 旧版本内核的设备（即使是 Android 12，也可能是旧内核）是兼容的（你需要自己编译内核）

## MuSu Next 可以支持旧内核吗？

可以，目前最低支持到 4.14；更低的版本你需要手动移植它，欢迎 PR ！


## 为什么我手机系统是 Android 13，但内核版本却是 "android12-5.10"？

内核版本与 Android 版本无关，如果你需要刷入 MuSu Next，请永远使用**内核版本**而非 Android 版本，如果你为 "android12-5.10" 的设备刷入 Android 13 的内核，等待你的将是 bootloop.

## 我是 GKI1.0, 能用 MuSu Next 吗？

GKI1 跟 GKI2 完全是两个东西，所以你需要自行编译内核。

## 如何把 `/system` 变成挂载为可读写？

我们不建议你直接修改系统分区，你应该使用[模块功能](module.md) 来做修改；如果你执意要这么做，可以看看 [magisk_overlayfs](https://github.com/HuskyDG/magic_overlayfs)

## MuSu Next 能修改 hosts 吗，我如何使用 AdAway？

当然可以。但这个功能 MuSu Next 没有内置，你可以安装这个 [systemless-hosts](https://github.com/symbuzzer/systemless-hosts-KernelSU-module)

## 为什么全新安装后模块不工作？

如果您的模块需要修改 `/system` 文件，需要元模块来挂载 `system` 目录。MuSu Next 已内建元模块 [MuMount](../features/mumount.md)，默认禁用，在「设置 → MuMount」中开启即可；也可以安装第三方元模块（如 `meta-overlayfs`），二者互斥。其他模块功能（脚本、sepolicy、system.prop）无需元模块即可工作。

**解决方案**：在「设置 → MuMount」中开启内建的 [MuMount](../features/mumount.md)，或参阅 [Metamodule 指南](metamodule.md) 安装第三方元模块。

## 什么是 metamodule，为什么需要它？

Metamodule 是一个特殊模块，为挂载常规模块提供基础设施。请参阅 [Metamodule 指南](metamodule.md) 获取完整说明。
