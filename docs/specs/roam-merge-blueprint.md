# MuSu Next × ROAM 星环浏览器 —— 原生融合实施蓝图 v2

> 生成日期：2026-12-01
> 性质：**实施蓝图，不动现有代码**；基于全量实测（Gitee 星环 2.0 GB 仓库 + 本地 MuSuNext 仓库逐文件核对）
> 状态：方向已定（星环原生 Lua UI + Java 桥接 + 项目重写），**签名方案未拍板**，拍板前不进 M1

---

## 0. v2 相对 v1 的三处翻转

| v1 判断 | v2 更新 | 依据 |
|---|---|---|
| AGPL-3.0 传染，整体须 AGPL 开源 | **已解除**：星环作者口头豁免 | 用户 2026-12-01 转述。**须书面留痕**（issue/聊天截图/邮件），口头豁免在作者换人或不认账时无效 |
| 必须迁移 19 页 Compose + 4 套 token | **不做**：项目重写，UI 用星环原生 Lua 控件 | 用户明确"项目可以重新开发"+"星环原生 UI" |
| 最大障碍＝AGP 8→9 / AndroidX 冲突（M2） | **该障碍消失**：不引入 Compose、不碰星环现有构建链 | 星环 UI 是 AndroLua（`pages/X/main.lua`+`view.json`），新增一个 Java 桥接类即可 |

## 1. 新方案一句话

**用星环自己的 Lua + 原生控件写管理界面；写一个 `org.musu.next.Natives` 桥接类把 MuSu 的 `libkernelsu.so` 经 `System.loadLibrary` 接进来；Lua 用 `import` 直接调 JNI。**
界面与星环原生一致，不是跳转、不是 WebView、不是双 App 硬塞。

## 2. 唯一仍硬的一关：验签（不因豁免消失）

`kernel/Kbuild:186-196` 把管理器 v2 签名写进内核：`KSU_EXPECTED_SIZE=0x0378`、`KSU_EXPECTED_HASH=eeed9504…ead0`；`kernel/manager/apk_sign.c:326-328` 的 `is_manager_apk()` 只认这个哈希。

- Lua 调的 JNI 函数内部走内核接口（`jni.cc` 的 `getAppProfile` / `setAppProfile` / `isManager` 等），内核按调用方 APK 签名判定 manager 身份。
- 融合后 APK 是 `org.roam`（星环签名），与内核期望不符 → **`isManager()` 返回 false、root 能力全废**，除非选：

| 解 | 动作 | 后果 |
|---|---|---|
| **解 1（推荐）** | fork 星环，用 MuSu 的 release keystore 签名，内核不动 | 已刷机用户不重刷；fork 绑死 MuSu 私钥，上游每次更新要重签 |
| **解 2** | 把 `KSU_EXPECTED_HASH/SIZE` 改成星环 fork 签名，重编 8 KMI × 3 ABI 内核并发新版 | 所有已刷机用户须重刷内核；root 信任根交给星环私钥 |

> M4 联调可用 `apk_sign.c:296` 的 `ksu_debug_manager_appid` 模块参数过渡，**发布前必须关掉**。

## 3. 实测依据：为什么这条路可行

| 事实 | 位置 |
|---|---|
| Lua 能 `import` 任意 Java 类，底层是 `luajava.bindClass` | `platform-primary/.../lua/import.lua:12-40`（实测） |
| 已有 Lua 调 Android Java API 的成熟范例 | `lua/framework/package_utils.lua:14-20`（PackageManager / CertificateFactory / MessageDigest） |
| Lua 能 `startActivity` 打开外部页 | `pages/AccountManager/main.lua:278-280` |
| MuSu JNI 是标准 `JNIEXPORT` + `Java_org_musu_next_Natives_*` 命名 | `manager/app/src/main/cpp/jni.cc:16-370`（20+ 导出函数） |
| so 产物名为 `libkernelsu.so`，三架构齐全 | `CMakeLists.txt:13`；`manager/app/build/.../obj/{arm64-v8a,x86_64,riscv64}/libkernelsu.so` |
| Java 层 `Natives.kt` 只是薄封装，`external fun` 暴露 20+ 能力 | `Natives.kt:59-101`（umount/profile/su/selinux/username/count） |
| root 服务用 libsu `RootService`，AIDL 仅两方法（getPackages/getUserIds） | `ui/KsuService.kt:17-20`；`IKsuInterface.aidl` |
| 星环无任何 root 逻辑，也没有 `System.loadLibrary` 调用 | 全仓 grep 零命中 |

**结论**：桥接只需做两件事——① 在新 Java 类里 `System.loadLibrary("kernelsu")` 并把 `org.musu.next.Natives` 这个类名占用（或改 JNI 函数名重新编译 so）；② 把 `libkernelsu.so` 放进星环 APK 的 jniLibs。C++/AIDL 一行不用动。

## 4. 关键设计决策（重写时必须写进 Spec）

1. **JNI 类名绑定**：`Java_org_musu_next_Natives_*` 写死了包名/类名。两条路——（a）桥接类就叫 `org.musu.next.Natives`，Lua 里 `import "org.musu.next.Natives"` 直接调，零改 C++；（b）若包名要统一成 `org.roam.*`，须改 `cpp/jni.cc` 函数名并重新交叉编译三架构 so。**推荐 (a)**，改动面最小。
2. **进程隔离**：星环主进程浏览不可信网页，root JNI 不应同进程加载。做成独立进程 `org.roam:root`，Lua 经 Bound Service/AIDL 跨进程调；root 进程只接受 signature-level permission 绑定。
3. **未安装态**：保留 MuSu 已验证的 `Natives.isFullFeatured()` 静默返回假值语义（JNI 未安装时不抛异常），Lua 层据此隐藏需要 root 的选项。
4. **权限声明**：星环 `client.json` 的 `userPermission` 已含 `QUERY_ALL_PACKAGES` 等，够用；新增 root 能力不额外申请危险权限（靠内核签名认证）。
5. **升级/回滚**：fork 与官方星环更新链断开，必须自建 CI（含 riscv64）与版本策略。

## 5. 六阶段路线（重写版）

| 阶段 | 动作 | 验收闸门 | 备注 |
|---|---|---|---|
| **M0 决策锁定** | ① 签名解 1/解 2 拍板 ② AGPL 豁免书面留痕 ③ 包名 `org.roam` 还是新名 | 三项齐，写 `roam-merge-decisions.md` | 不写代码 |
| **M1 骨架可跑** | fork 星环、补 Gradle wrapper、放 `libkernelsu.so` 进 jniLibs、加 `org.musu.next.Natives` 桥接类、写第一个 Lua 页面 `pages/MuSuNext/main.lua` + `view.json` | Lua 里 `Natives.getVersion()` 能返回版本号；未安装态不崩 | 真机验证点 |
| **M2 内核验签打通** | 按 M0 选的解执行（重签 fork 或改内核哈希重编 LKM） | `isManager()` 返回 true；装模块/卸载真实可用 | 用 debug appid 联调后关闭 |
| **M3 核心页迁移** | 按 MuSu 现有功能逐页用 Lua 原生控件重写：状态总览、模块、超级用户、Flash、App 列表、设置 | 每页有可操作路径，空态/错误态齐全 | 不必照搬 Compose 19 页，按星环交互重设计 |
| **M4 安全隔离** | root JNI 移到 `:root` 独立进程 + signature permission；Lua 走 AIDL/Bound Service | 主进程无 root；网页沙箱无法 bind root 服务 | P0，不过不发布 |
| **M5 交付** | fork CI、真机矩阵、四语言文案、回滚脚本、用户迁移指引 | CI 全绿 + 真机关键流程 + 回滚可执行 | 保留旧 MuSu manager 作为回退 |

## 6. 风险登记

| 风险 | 等级 | 缓解 |
|---|---|---|
| 验签不通 | P0 | M2 用 debug appid 定位；不行回到解 1/解 2 重选 |
| 口头豁免不被承认 | P0 | M0 书面留痕；拿不到就退回 A+B 入口方案 |
| Lua 与 JNI 参数类型不匹配（ParcelableList/Profile） | P0 | 桥接层做 LuaTable↔Profile 转换；先打通无参函数（getVersion/isSafeMode）再上复杂类型 |
| root 与浏览同进程 | P0 | M4 独立进程，不过不发布 |
| 星环构建链脆弱（2 GB 源码、模块多） | P1 | 不在原工程动刀，fork 隔离；每阶段可独立回退 |
| 上游更新合入冲突 | P1 | 维护 rebase 脚本，Lua 页面与桥接类集中在一个 module 便于合入 |

**总回滚**：M0–M2 失败 → 退到"入口+状态桥接"（只改星环 Lua 一页）；M3 后失败 → 保留 fork 只发 UI，root 仍由独立 MuSu manager 提供。

## 7. 下一步

回「按解 1 开始 M0」，我从决策台账 + fork 骨架开始，一步一步来（按你的习惯不跳步、不产出 debug 构建）。
签名解没定之前我不动 M1——因为那一步要写死签名策略。
