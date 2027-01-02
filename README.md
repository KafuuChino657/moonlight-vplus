> [!NOTE]
> **非官方魔改分支说明 / Unofficial Fork Notice (`KafuuChino657` / Chino Kafuu)**
>
> 本仓库是由 **KafuuChino657（Chino Kafuu）** 基于上游 [qiin2333/moonlight-vplus](https://github.com/qiin2333/moonlight-vplus)（当前基线：`v12.18.19-rc.4` / `3304f35f`）维护的非官方魔改分支，遵循 **GPLv3** 协议开源（完整保留原仓库 [LICENSE.txt](LICENSE.txt) 与上游版权声明）。
>
> - **玄戒 XRing O1/O3 低延迟解码优化（上游已合入 PR [#1062](https://github.com/qiin2333/moonlight-vplus/pull/1062)）**：针对 `c2.xring.*.decoder`（API 30+，排除 `video/dolby-vision`）注入 HyperOS 私有参数（`vendor.xiaomi-hyperos.codec.boost.value`、`vendor.x.vdec.idr-output-immediately.value`、`vendor.x.ext.vdec.vpp.disabled.value` 与 `KEY_OPERATING_RATE=Short.MAX_VALUE`）并保留两段式安全回退机制（`EXTRA_AND_STANDARD` → `STANDARD_ONLY` → `DEFAULT_NO_LOW_LATENCY`）。
> - **精确同步帧节奏优化（上游已合入 PR [#1057](https://github.com/qiin2333/moonlight-vplus/pull/1057) & [#1077](https://github.com/qiin2333/moonlight-vplus/pull/1077)）**：包含终版原生 `FrameTimelines` 时间线调度、移除固定 23 ms 偏移、降低积压延迟及 144–240 Hz 同频支持。
> - **触控笔三态映射（PR [#1064](https://github.com/qiin2333/moonlight-vplus/pull/1064)）**：串流中可在返回键菜单「触控笔模式」实时切换 **原生 / 鼠标 / 触控** 三种模式（默认原生），无需断流重连并自动保存。
> - **小米焦点触控笔 Pro 免 Root 侧滑映射（PR [#1065](https://github.com/qiin2333/moonlight-vplus/pull/1065)）**：个人分支默认开启，直连 HyperOS `PencilEngine` 接收笔身上下滑手势（KeyCode `196` / `197`），默认映射 `PgUp` / `PgDn`，并包含 `onKeyboardCaptureLost()` 按键释放与 `dispatchKeyEvent` lint 修复。
> - **Pyrowave Arm Mali GPU 修复**：集成 [KafuuChino657/pyrowave](https://github.com/KafuuChino657/pyrowave/tree/hotfix/xring7-pr5) 热修分支（`hotfix/xring7-pr5` / `c0ddb2f`），将 [AlkaidLab/pyrowave#5](https://github.com/AlkaidLab/pyrowave/pull/5) 的 Mali GPU 线性纹理回退 Texel Buffer 防 `nullptr` SIGSEGV 热修回移至 `cc91cbf` 基线（保持纯净 LF 换行，无 Granite VK 1.1 底座变更）。
> - **ZeroFG v1.3.0 `VkSwapchainKHR` 零拷贝帧生成（`xring.5` 新增，对应上游 PR [#1115](https://github.com/qiin2333/moonlight-vplus/pull/1115) 及后续性能 PR）**：将呈现路径切换为 `VkSwapchainKHR` 零拷贝直呈，融合 ZeroFG / FSR1 消除串行 `vkWaitForFences`，解禁 `3×/4×` 多倍插帧与 `1080p` / 原生分辨率（ZeroFG 内部宽上限提升至 `3840`，采集像素上限 `3840×2160`），并包含 `MAILBOX` 背压门控、`ZeroPacer` 真实回调间隔防正反馈自锁与热切分辨率自动重建资源。
> - **ZeroFG 静态 HDR10 / HLG 与独立呈递模式（`xring.6` 新增）**：为 ZeroFG + `VkSwapchainKHR` 零拷贝链路打通静态 HDR10 / HLG（10-bit `A2B10G10R10_UNORM_PACK32` + `yuv_to_rgb10a2` + `rgba_fsr_easu16f → rcas10a2`），支持 `VK_EXT_hdr_metadata` 静态元数据透传、动态 SDR↔HDR 热重建与杜比视界直出中途开启保护；在「帧生成高级设置」新增 SDR / HDR 独立 Vulkan 呈递模式选项（**默认均为 `MAILBOX`**；若部分平板/HDR 场景出现卡顿或锁 80 fps，可切换为 `FIFO`），并修复 `FIFO` 3×/4× 批内自锁。
> - **外接屏回退直出与 Live Off 延迟收尾（`xring.7` 新增，同步 PR [#1115](https://github.com/qiin2333/moonlight-vplus/pull/1115) 评审修复 `da30d6a58` 与 PyroWave PR [#5](https://github.com/AlkaidLab/pyrowave/pull/5) 热修）**：外接屏下统一禁用帧生成并回退直出（避免主屏 `framegenView` 抢画、且不抑制外接屏 HDR10+ / Dolby Vision 协商）；为 `switchToDirectOutputSurfaceLive()` 引入无竞态 `LiveDisableHandoff` CAS 交接与防重入，并在延迟完成收尾时同步撤销 API 35 帧率投票；原地合入 PyroWave PR #5 Mali 线性纹理回退防崩溃热修（`hotfix/xring7-pr5` / `c0ddb2f`，基于 `cc91cbf`）。
> - **PyroWave Vulkan ZeroFG 帧生成与节奏优化（`xring.8` 新增）**：在 PyroWave Vulkan 解码器内打通 **ZeroFG SDR / HDR10 / HLG / HDR10+ / Dolby Vision**（应用侧映射）帧生成路径（原生 Vivid 与外接屏自动回退直出）；修复 `max_in_flight` 与 `caps.minImageCount` 对齐并区分 `VK_TIMEOUT` 与 `VK_ERROR_OUT_OF_DATE_KHR`，彻底消除 SDR swapchain 重建风暴；新增分阶段 CPU 与 GPU Timestamp 耗时打点；抽取零缓冲 `ArrivalIntervalFilter` 抗抖过滤（`4–150 ms`、`0.85/0.15` 平滑、连续 3 帧带外确认真实帧率切换，`emaSkips` 打点）；修复 `pacePresenterFrame()` 滞后相位自锁（`max(1.5 ms, interval/4)` 重锚定）并改为 `batch_tokens` 整批入队（含防背压自锁兜底）；同步合入 PR [#1118](https://github.com/qiin2333/moonlight-vplus/pull/1118) / [#1124](https://github.com/qiin2333/moonlight-vplus/pull/1124) 评审稳定性修复（降分辨率安全重装捕获面、Vulkan 异常中止信号量排空、`failedWindow` 窗口身份保留、`TRANSFER_DST` 严格检查、LSFG 菜单限 `2×`、Adaptive 封顶、画质弹窗默认高亮不落盘、Overlay 边距与首次 layout 偏移对齐）；完整保留 `xring.7` 及 PR #5 全部特性，并补入 PR [#1064](https://github.com/qiin2333/moonlight-vplus/pull/1064) 触控笔重连同步与双屏焦点失焦释放热修（`5098082354` / `5098082362`），OSD `1%Low` 仍按原生输入帧统计。
> - **【实验性功能】老高通 Adreno 自定义 Turnip 驱动与双驱动桥接（`xring.9` 新增）**：集成 `libadrenotools` / `linkernsbypass`（BSD-2-Clause），支持在设置页导入社区 Turnip `.zip` 驱动包（默认关闭，保持「系统默认」驱动；支持「仅 PyroWave」与「PyroWave + MediaCodec（实验）」作用域，导入或更换后建议重启应用）；MediaCodec 路径采用「系统 Vulkan 1.1 Producer → 标准 RGBA8/RGB10A2 线性 AHB → Turnip Vulkan 1.3 Consumer」双驱动 GPU 零拷贝桥接（失败自动回退直出）；同步补齐 HDR10/HLG 零拷贝 `fmt=64/cs=0` + `ANativeWindow_setBuffersDataSpace` 覆写回退、全范围 PQ/HLG dataspace 修正、独立 `ensureUpscalePipelineLocked()` 通用 FSR1 管线、`PyrowaveDecoderSession.canCreate()` 热重连 `Error 0` 竞态修复、退出串流不再误建 swapchain 以及 Turnip KGSL 单信号量排空防护。
> - **全局空间超分（SGSR 1 / FSR 1）与触控笔菜单开关（`xring.11` 新增）**：新增 **Snapdragon GSR 1（单 Pass，BSD-3-Clause）** 与 **AMD FSR 1（EASU + RCAS）** 双引擎全局空间超分，新增独立显式开关「全局空间超分（未开启插帧时启用 1× 超分）」（默认关闭），完整覆盖 **MediaCodec 与 PyroWave 1× 纯超分**（放开 60 fps 上限支持 90/120/144 fps，原生分辨率、杜比视界直出与原生 HDR Vivid 自动跳过，OSD 不误报 `FG FPS`）及 **ZeroFG 真/假帧一致超分至物理面板分辨率**；MediaCodec 纯超分 1× 强制采用原厂系统 Vulkan 1.1 零拷贝路径，老高通（如骁龙 870）无需 Turnip 即可直跑；同步合入 PR [#1064](https://github.com/qiin2333/moonlight-vplus/pull/1064) 设置页新增「在串流菜单中显示触控笔模式」开关（默认关闭，不清空已保存模式，同步纳入配置备份白名单）。（自定义 Turnip 驱动仍为实验性功能。）
> - **应用内更新源重定向与关于页说明（`xring.5` 新增）**：应用内更新检测（含中文环境路径）已直连本仓库 `KafuuChino657/moonlight-vplus/releases/latest`；首页左上角「关于」弹窗已追加非官方魔改分支说明与本仓库直达链接（底部上游 GitHub 按钮仍保留指向 `qiin2333/moonlight-vplus`）。
> - **独立包名双开共存**：Release 变体采用独立包名 **`com.limelight.vplus_mali.xring`**（桌面名称 **`Moonlight V+ XRing`**），可与原版 Moonlight V+ 共存安装。
>
> ---
>
> **English Summary**: Unofficial fork maintained by **KafuuChino657 (Chino Kafuu)** under **GPLv3**, rebased onto upstream **`v12.18.19-rc.4`** (`3304f35f`, which includes final PR [#1057](https://github.com/qiin2333/moonlight-vplus/pull/1057), PR [#1062](https://github.com/qiin2333/moonlight-vplus/pull/1062) with API 30 & Dolby Vision guards, and PR [#1077](https://github.com/qiin2333/moonlight-vplus/pull/1077)). Adds PR [#1064](https://github.com/qiin2333/moonlight-vplus/pull/1064) three-mode stylus mapping, PR [#1065](https://github.com/qiin2333/moonlight-vplus/pull/1065) root-free Xiaomi Focus Pen Pro slide gestures (enabled by default in this personal build), the **Arm Mali Pyrowave** texel-buffer fallback fix (`KafuuChino657/pyrowave`), (**`xring.5`**) **ZeroFG v1.3.0 `VkSwapchainKHR` zero-copy presentation** with unlocked `3×/4×` & native resolution, in-app updates redirected to `KafuuChino657/moonlight-vplus`, (**`xring.6`**) **ZeroFG static HDR10 / HLG 10-bit `A2B10G10R10` zero-copy support**, `VK_EXT_hdr_metadata` passthrough, dynamic SDR↔HDR hot-rebuild, Dolby Vision mid-stream enable guard, independent SDR/HDR Vulkan present mode settings (both default to `MAILBOX`; switch HDR to `FIFO` if a tablet hits compositor overwrites), and the `FIFO` 3×/4× batch deadlock fix, and (**`xring.7`**) PR [#1115](https://github.com/qiin2333/moonlight-vplus/pull/1115) review fixes (`da30d6a58`): external display direct-output fallback (without suppressing HDR10+/DV) and race-free `LiveDisableHandoff` late completion with re-entrancy guarding and API 35 frame-rate vote teardown, plus in-place backport of [AlkaidLab/pyrowave#5](https://github.com/AlkaidLab/pyrowave/pull/5) onto `cc91cbf` (`hotfix/xring7-pr5` / `c0ddb2f`) preventing nullptr SIGSEGV on Mali linear payload image fallback, and (**`xring.8`**) **PyroWave Vulkan ZeroFG SDR/HDR frame generation** with `raw_min_image_count`-bounded `max_in_flight` & `VK_TIMEOUT` handling (eliminating SDR swapchain recreate storms), per-stage CPU/GPU timestamp telemetry, zero-buffer `ArrivalIntervalFilter` jitter rejection (`4–150 ms`, `0.85/0.15` EMA, 3-frame rate-switch confirmation, `emaSkips`), `pacePresenterFrame()` lag re-anchoring (`max(1.5 ms, interval/4)`), `batch_tokens` deferred enqueue with anti-deadlock flushing, and PR [#1118](https://github.com/qiin2333/moonlight-vplus/pull/1118)/[#1124](https://github.com/qiin2333/moonlight-vplus/pull/1124) review hardening (safe capture re-arm on resolution change, Vulkan acquire-semaphore drain, `failedWindow` identity, strict `TRANSFER_DST` check, LSFG 2× menu cap, adaptive-only 4× cap, non-persisting default quality highlight, and overlay margin/layout alignment), preserving all `xring.7` and PR #5 fixes, PR [#1064](https://github.com/qiin2333/moonlight-vplus/pull/1064) reconnect sync & dual-window stylus focus release hotfixes (`5098082354` / `5098082362`), and native-input OSD `1%Low` accounting, and (**`xring.11`**) **global spatial upscaling (Snapdragon GSR 1 single-pass BSD-3-Clause + AMD FSR 1 EASU/RCAS)** behind an explicit opt-in switch (`checkbox_framegen_global_upscale_enabled`, default off) covering **MediaCodec & PyroWave 1× pure upscaling** (uncapped 90/120/144 fps, native-resolution/Dolby Vision/native Vivid auto-bypass, no false OSD `FG FPS`, stock system Vulkan 1.1 zero-copy without Turnip on older Adreno devices like Snapdragon 870) and **ZeroFG real/interpolated frame parity upscaling** directly to physical swapchain resolution, plus PR [#1064](https://github.com/qiin2333/moonlight-vplus/pull/1064)'s opt-in "Show stylus mode in stream menu" toggle (default off) with backup allowlist coverage (custom Turnip driver remains experimental). Built as **`com.limelight.vplus_mali.xring`** (**Moonlight V+ XRing**).

#### 玄戒 O3 实测解码与零拷贝插帧对照 / XRing O3 Decode & Zero-Copy Framegen Benchmarks

测试条件：分辨率 `3408 × 2272`（玄戒 XRing O3 实机串流）

| 串流档位 / Stream Profile | 优化前 / Before | 优化后 / After | 降幅 / Improvement |
|---|---:|---:|---:|
| `3408 × 2272 @ 30 FPS` | `20 ms` | **`8 ms`** | `-12 ms (-60%)` |
| `3408 × 2272 @ 60 Hz` | `11 ms` | **`6 ms`** | `-5 ms (-45%)` |

| ZeroFG 4× 插帧测试 / Benchmark (`xring.4` → `xring.5`) | `xring.4`（CPU 双拷贝） | `xring.5`（`VkSwapchainKHR` 零拷贝） |
|---|---|---|
| 平板 4× 帧率 / 分发耗时 / 丢帧 | `86.4 fps / 46 ms / 56 drop` | **`120 fps / 3–5 ms / 0 drop`** |
| 原生 `1440p` 4× 整机功耗 | — | **`7.08 W`** |
| 原生 `3408 × 2272` 4× 整机功耗 | — | **`9.36 W`** |

<div align="center">
  <img src="./app/src/main/res/drawable/vplus.webp" width="100" alt="Moonlight V+ Logo">

  # Moonlight V+

  [![GitHub Release](https://img.shields.io/github/v/release/qiin2333/moonlight-vplus?label=latest&style=flat-square)](https://github.com/qiin2333/moonlight-vplus/releases/latest)
  [![Android](https://img.shields.io/badge/Android-5.0+-34A853?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/about/versions)
  [![License](https://img.shields.io/badge/license-GPL%20v3-EF9421?style=flat-square)](LICENSE.txt)
  [![GitHub Stars](https://img.shields.io/github/stars/qiin2333/moonlight-vplus?style=flat-square)](https://github.com/qiin2333/moonlight-vplus/stargazers)
  [![Downloads](https://img.shields.io/github/downloads/qiin2333/moonlight-vplus/total?style=flat-square&color=blue)](https://github.com/qiin2333/moonlight-vplus/releases)

  **基于 [Moonlight](https://github.com/moonlight-stream/moonlight-android) 的增强版 Android 游戏串流客户端**

  [English](README_EN.md) | 中文

  <a href="./assets/readme/moonlight-vplus-promo.mp4">
    <img src="./assets/readme/moonlight-vplus-promo.gif" width="800" alt="Moonlight V+：启动应用、浏览游戏库与游戏画面预览">
  </a>
  <br/>
  <sub>启动 → 游戏库 → 连接 → 游戏画面预览 · 点击观看清晰版视频</sub>
  <br/>
  <sub>界面为真机录屏，游戏画面由《无人深空》官方预告片合成。<a href="./assets/readme/README.md">素材说明</a></sub>
</div>

---

## 与上游 Moonlight 的区别

Moonlight V+ 在 [moonlight-android](https://github.com/moonlight-stream/moonlight-android) 的基础上增加了大量实用功能，同时保持与原版串流协议的完全兼容。

| 类别 | 功能 | 说明 | 起始版本 |
|------|------|------|:--------:|
| **串流** | 超高刷新率 | 解锁 144 / 165 Hz，最高 800 Mbps 码率 | |
| | HDR / HLG | 自动加载设备专属 HDR 校准文件，支持 HLG | `12.6.6` |
| | 自定义分辨率 | 任意分辨率、宽高比、不对称分辨率 | |
| | 多场景预设 | 一键保存/切换不同游戏串流配置 | `12.3` |
| **输入** | 自定义按键 | 拖动/缩放/隐藏，支持组合键、连发、手柄瞄准 | `12.3.3` |
| | 多配置档案 | 按键布局支持多配置实时切换 | |
| | 轮盘按键 | 轮盘分区自定义按键绑定 | `12.3.7` |
| | 增强触控 | 触控笔、手写笔、多点触控、触控板模式 | `12.3.10` |
| | 体感辅助 | 陀螺仪体感瞄准 / 视角，灵敏度可调 | `12.3.3` |
| | 多手柄 | Xbox / PS / Switch / 国产手柄自动识别 | `12.5.3` |
| **界面** | 应用桌面美化 | 缩略图背景同步、自定义排序 | |
| | 功能卡片 | 自定义快捷操作、快捷指令、性能面板 | |
| | 实时码率调节 | 菜单内直接调节码率，无需断开连接 | `12.3.10` |
| | 悬浮球 | 手势动作配置，快捷交互入口 | `12.7.3` |
| | QR 配对 | 扫码快速配对主机 | `12.7.4` |
| **串流增强** | 外接显示器 | 一键副屏通道，旋转双向同步 | `12.6.5` |
| | 不断开连接 | 切换应用无需重新建立串流 | `12.6.6` |
| | 多屏幕选择 | 选择主机屏幕进行串流 | `12.5.0` |
| **监控** | 性能覆盖层 | 帧率、1% Low 帧、码率、延迟、丢包等 | `12.4.1` |
| **音频** | 麦克风重定向 | 远程语音通话（需配合 Foundation Sunshine） | `12.3.12` |
| | 7.1.4 环绕声 | Atmos 空间音频支持 | `12.7.4` |
| | 音频震动 | 实时低频能量驱动触觉反馈（设备 / 手柄 / 双路） | `12.7.0` |
| | | 三种场景模式：游戏（持续低频）、音乐（节拍脉冲）、自动识别 | |

想按使用场景上手？请看 [Moonlight V+ 特色功能指引](docs/VPLUS_FEATURES.md)，从王冠配置、Foundation Sunshine 联动、显示器、触觉与插帧中选择适合自己的入口。

## 快速开始

### 系统要求

- Android 5.0+ (API 22)
- 支持 HEVC / AV1 硬解的设备（推荐）
- 局域网 5 GHz Wi-Fi 或有线连接
- 推荐运行 [Foundation Sunshine](https://github.com/AlkaidLab/foundation-sunshine) 的主机；标准串流也兼容 [Sunshine](https://github.com/LizardByte/Sunshine)，旧版 NVIDIA GameStream 可供已有设备尝试

### 安装

从 [Releases](https://github.com/qiin2333/moonlight-vplus/releases/latest) 下载最新 APK，安装后按应用内引导完成配对即可。

也可以选择[用 Obtainium 添加本应用](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/qiin2333/moonlight-vplus)来安装和跟踪更新；应用自带的更新提示仍会保留，所以你可能会在两边都收到提醒。

首次串流建议从 1080p、60 FPS、H.264 或自动编码、关闭 HDR、10–20 Mbps 开始，主机尽量使用有线网络。确认稳定后，再逐项提高分辨率、帧率、码率并启用 HEVC / AV1、HDR 等功能。

### 选择主机端

- **Foundation Sunshine（首推）**：与 Moonlight V+ 配套，提供标准串流及其支持的 V+ 扩展功能，例如麦克风重定向和主机显示控制；具体功能取决于主机端版本。
- **Sunshine**：可用于标准 Moonlight 串流；部分 V+ 扩展功能需要 Foundation Sunshine。
- **NVIDIA GameStream**：供仍在使用旧主机的用户尝试兼容；新安装建议选择 Foundation Sunshine。

### 遇到问题

- 黑屏或解码崩溃：先切换 H.264、关闭 HDR、降低分辨率与帧率，再重新连接。
- 卡顿或提示连接慢：先降低码率，再查看性能覆盖层的丢包与延迟波动，并检查 Wi-Fi。
- Android TV / 盒子：先验证 1080p60 H.264，再尝试 HEVC、AV1、HDR 或高刷新率。
- 外网或虚拟局域网：先确认本地局域网串流正常，再排查 EasyTier、Tailscale 等网络路径。

更多步骤见 [常见问题](FAQ.md) 和 [功能使用指南](docs/USER_GUIDE.md)。

从头安装请看 [Foundation Sunshine 首次连接教程](docs/GETTING_STARTED.md)；需要确认某项增强功能的主机端条件，请看 [兼容矩阵](docs/COMPATIBILITY.md)。

### 从源码编译

先安装 JDK 17、Android SDK 36、Build Tools 36.0.0、NDK 28.2.13676358 和 CMake 3.22.1。项目还需要两个 Git 子模块及单独的 [audio-haptics SDK](https://github.com/AlkaidLab/moonlight-audio-haptics)；其版本以 [CI 配置](.github/workflows/android-ci.yml) 为准。

```bash
git clone --recurse-submodules https://github.com/qiin2333/moonlight-vplus.git
cd moonlight-vplus
git clone https://github.com/AlkaidLab/moonlight-audio-haptics.git ../moonlight-audio-haptics
git -C ../moonlight-audio-haptics checkout b3f97c3bb7500ea7b1985aea568e5c7b40308d3b
./gradlew :app:assembleNonRootDebug -PaudioHapticsSdkDir="$PWD/../moonlight-audio-haptics"
```

Windows PowerShell 请将最后一行改为 `.\gradlew.bat :app:assembleNonRootDebug -PaudioHapticsSdkDir="$PWD/../moonlight-audio-haptics"`。正式发布还需签名配置；缺少 `app/google-services.json` 时 Firebase 服务不会正常上报，普通本地构建不需要把该文件提交到仓库。

## Foundation Sunshine 增强功能

以下功能需要搭配 **[Foundation Sunshine](https://github.com/AlkaidLab/foundation-sunshine)** 使用：

| 功能 | 说明 | 主机端要求 |
|------|------|----------|
| 麦克风重定向 | 设备麦克风音频实时传输至主机 | Foundation Sunshine 2025.0720+ |
| 实时码率调整 | 串流中动态调节码率，网络波动自动适应 | — |
| 超级菜单指令 | 从串流菜单向主机发送高级控制指令 | — |
| 应用桌面美化 | 自动同步主机应用图标，自定义排序与分组 | — |
| 主机自动优化 | 自动协商分辨率/DPI、适配触屏键盘、状态记忆 | — |

未列出最低版本的功能仍需核定最早可用的发布包；版本依据与核验方法见 [兼容矩阵](docs/COMPATIBILITY.md)。备份、恢复及配置分享的边界见 [备份与迁移指南](docs/BACKUP_AND_MIGRATION.md)。

## 贡献

欢迎提交 Issue 和 Pull Request！

提交问题前请先阅读 [常见问题](FAQ.md)；有关统计和崩溃报告的数据处理见 [隐私说明](PRIVACY_POLICY.md)。

### 贡献者

| 贡献者 | 方向 |
|--------|------|
| [@cjcxj](https://github.com/cjcxj) | 按键自定义、触控菜单、无障碍 |
| [@alonsojr1980](https://github.com/alonsojr1980) | SoC 解码优化 |
| [@Xmqor](https://github.com/Xmqor) | 手柄瞄准 |
| [@TrueZhuangJia](https://github.com/TrueZhuangJia) | 增强多点触控 |
| [@WACrown](https://github.com/WACrown) | 自定义按键系统 |

## 致谢

- [Moonlight Android](https://github.com/moonlight-stream/moonlight-android) — 上游项目
- [Sunshine](https://github.com/LizardByte/Sunshine) — 开源串流主机端

## 许可证

本项目基于 [GPL v3](LICENSE.txt) 许可证开源。

---

<div align="center">
  <sub>觉得有用？给个 ⭐ 支持一下吧！</sub>
</div>
