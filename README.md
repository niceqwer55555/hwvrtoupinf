# PULSAR Home 逆向源代码

本目录是从 `瞎搞观影整活- PULSAR-Home.apk`（`dev.pulsar.home`, v0.1.0-arm64）静态逆向还原出的源代码。

## 目录结构

```
PULSAR-Home-源码/
├── README.md                         本说明
├── docs/
│   └── 逆向分析报告.md                完整逆向分析报告（另见 workspace 根目录同名文件）
├── app/
│   ├── build.gradle                  逆向重建的近似构建配置
│   └── src/main/
│       ├── AndroidManifest.xml       应用清单（反编译还原）
│       ├── java/dev/pulsar/home/     17 个 Java 源文件（jadx 反编译，共约 7351 行）
│       ├── jniLibs/arm64-v8a/        原始 libpulsar_home.so 二进制
│       ├── jni/                      native 逆向产物（JNI 头文件 + 符号表 + Ghidra 伪代码）
│       ├── res/values/public.xml     资源 ID 表
│       ├── res/xml/*.xml             无障碍服务 / USB 过滤配置
│       └── assets/sample-mode2.bin   6DoF 相机/设备标定数据（原始二进制）
```

## 反编译成果统计

| 层面 | 工具 | 成果 |
|------|------|------|
| Java (classes.dex) | jadx 1.4.7 | 17 个类、7351 行 Java 源码 |
| Manifest/资源 | jadx AXML 解码 | AndroidManifest.xml、XML 配置、资源 ID 表 |
| JNI 头文件 | `javac -h` (JDK 21) | 29 个 native 方法声明 + 常量定义 |
| Native 符号 | `nm`/`c++filt` | 731 个 demangle 后的 C++ 符号 |
| Native 伪代码 | Ghidra 12.2 headless (JDK 25) | 29/29 个 JNI 函数反编译成功，约 3000 行 C 伪代码 |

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
