# PULSAR 逆向源代码（v2 · 双应用）

本目录从两批样本静态逆向还原：初版 `瞎搞观影整活- PULSAR-Home.apk`，以及更新批次 `要复制的.7z`（含 `dev.pulsar.home` 新版 + 全新 `dev.pulsar.vr` 追踪器）。两个 module 均已修复 jadx bug 并**编译通过**。

> **v2 更新要点**：Home 官方内置凝视点选（准星停留约 1 秒点击）、手柄控制器模型（mesh/贴图/按钮/摇杆/抓取 JNI）、HUD 命中下沉 native、交互追踪；新增 `dev.pulsar.vr` 追踪器，经本机 UDP `127.0.0.1:28082` 向 Home 推送 6DoF 头/手位姿。PC 串流协议 (`PHPC`/`>Bffi`) 未变。

## 目录结构

```
PULSAR-Home-源码/
├── README.md                         本说明
├── docs/逆向分析报告.md               完整逆向分析报告（含第九章版本更新）
├── .github/workflows/build-apk.yml    编译 + 时间戳 tag release 工作流（含 VR APK + C 版 PC 工具 + 源码包）
├── pc-tool/                          PC 局域网桌面串流服务端（纯 C，含 Makefile/跨平台启动脚本）
├── app/                              ── dev.pulsar.home 0.1.0-arm64（VR 显示端）
│   └── src/main/
│       ├── java/dev/pulsar/home/     19 个 Java 源文件（jadx，约 9900 行）
│       ├── jniLibs/arm64-v8a/        libpulsar_home.so（新版，46 个 JNI）
│       ├── jni/                      JNI 头文件(46) + 符号表 + 47 个 Ghidra 伪代码
│       ├── res/xml/*.xml             无障碍 / USB 过滤配置
│       └── assets/
│           ├── arm64-v8a/*.so         内置 8 个华为 6DoF 运行时库（开箱即用）
│           ├── models/*.pvm,*.jpg    手柄控制器 3D 模型与贴图（新版）
│           └── sample-mode2.bin      相机/设备标定数据
└── pulsar-vr/                        ── dev.pulsar.vr 0.9（6DoF 追踪器，全新）
    └── src/main/
        ├── java/dev/pulsar/vr/       18 个 Java 类（PoseBridge/KitStream/HandRun/...）
        ├── jniLibs/arm64-v8a/        9 个 so（libpulsar.so + 华为 SLAM 栈）
        └── assets/                   HiAI 模型 + 标定数据
```

## 反编译成果统计（v2）

| 层面 | 工具 | 成果 |
|------|------|------|
| Java · Home | jadx 1.4.7 | 19 个类、约 9900 行（修复 jadx bug 后编译通过） |
| Java · VR | jadx 1.4.7 | 18 个类、约 4800 行（修复 jadx bug 后编译通过） |
| JNI 头文件 | `javac -h` | 46 个 native 方法声明 + 常量（含 CLICK_*/控制器模型） |
| Native 符号 | `nm`/`c++filt` | 790 个 demangle 后的 C++ 符号 |
| Native 伪代码 | Ghidra 12.2 headless | 46/46 个 JNI 函数，约 2700 行 C 伪代码 |

## 编译产物

| 模块 | 包名 | 版本 | 产物 |
|------|------|------|------|
| app | `dev.pulsar.home` | 0.1.0-arm64 | `PULSAR-Home-debug.apk`（约 11 MB） |
| pulsar-vr | `dev.pulsar.vr` | 0.9 | `PULSAR-VR-Tracker-debug.apk`（约 23 MB） |

编译命令：`GRADLE_USER_HOME=<cache> ANDROID_HOME=<sdk> JAVA_HOME=<jdk20> ./gradlew assembleDebug`
（工作流用 JDK 21 + runner 预装 SDK，触发后自动按北京时间时间戳打 tag 并上传 release。）

## Java 源码清单

| 文件 | 行数 | 说明 |
|------|------|------|
| `MainActivity.java` | 2288 | 主界面与六大功能 Tab、权限申请、USB 广播 |
| `VrHostService.java` | 1399 | 核心前台服务：屏幕采集、渲染调度、事件分发 |
| `VrHudOverlay.java` | 1210 | VR 悬浮指针/HUD 覆盖层 |
| `Cv10UsbDriver.java` | 701 | 华为 CV10/6DoF Kit USB HID + IMU 驱动 |
| `DebugLogger.java` | 434 | 本地调试日志、诊断快照、logcat 抓取 |
| `PulsarPoseClient.java` | 393 | 接收头显 6DoF 位姿（UDP 28082） |
| `PcDesktopClient.java` | 181 | PC 桌面串流（TCP 19090，H.264 解码） |
| `HomePrefs.java` | 151 | SharedPreferences 参数持久化 |
| `CinemaPlayer.java` | 147 | MediaPlayer 本地 3D 影院播放 |
| `Runtime82Importer.java` | 139 | 校验并导入华为 6DoF 运行时库 |
| `VrAccessibilityService.java` | 80 | 通过手势注入实现 VR 射线交互 |
| `VrEngineNative.java` | 85 | JNI 接口声明（30+ native 方法） |
| `TouchpadView.java` | 99 | 触摸板视图 |
| `R.java` | 10 | 资源引用 |
| `*ExternalSyntheticLambda*.java` | — | 编译器生成的 lambda 回调类 |

## native 层

`lib/arm64-v8a/libpulsar_home.so`（ARM64，未 strip）的原始 JNI 导出函数与 C++ 符号已保留。
`app/src/main/jni/` 目录包含：

- `VrEngineNative.h` —— 由 JNI 方法签名生成的 C/C++ 头文件声明
- `symbols.txt` —— 从 ELF 提取的完整符号表
- `pseudocode/` —— Ghidra 反编译的关键函数伪 C 代码（若生成成功）

> 说明：native 库是 GLES3 渲染 + 外部 SLAM 适配层，内部函数以 C++ 名字修饰形式保留，
> Ghidra 反编译结果可供阅读，但因编译器优化（clang LTO/bolt）与内联，伪代码不等同于原始源码。

## 还原方法

- **Java**: `jadx 1.4.7` 反编译 `classes.dex`（`--show-bad-code`）
- **Manifest/资源**: jadx 内置 AXML 解码 + `resources.arsc` 解析
- **native**: `objdump/readelf/nm` 静态分析 + `Ghidra` headless 反编译导出伪 C
- **协议**: 由 Java 字节码中的 Socket/DatagramSocket 数据流逆向推导

## 重要提示

1. 这些是**反编译产物**，不是原始工程源码：变量名可能为 `i`/`bArr` 等、控制流经过优化、
   lambda 类由编译器生成、注释仅保留 jadx 推断信息。
2. 代码**不保证可直接编译**：`R.java` 依赖完整资源、部分内部类与匿名类需人工整理，
   构建配置（Gradle）为逆向重建的近似版本。
3. 本应用为个人自签名 VR 观影/串流工具，静态分析未发现恶意行为；请自备华为 6DoF
   运行时库（3.5.0.82 原版 APK）方可使用 6DoF 功能。
