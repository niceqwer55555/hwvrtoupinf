# Native 层（libpulsar_home.so）逆向产物

本目录包含 native 库 `lib/arm64-v8a/libpulsar_home.so` 的逆向成果。

## 文件清单

| 文件 | 说明 |
|------|------|
| `../jniLibs/arm64-v8a/libpulsar_home.so` | 原始 native 二进制（ARM64，720 KB，未 strip） |
| `dev_pulsar_home_VrEngineNative.h` | 由 JNI 方法签名自动生成的 C/C++ 头文件（`javac -h`） |
| `symbols.txt` | 从 ELF 导出的 731 个动态符号（demangle 后的 C++ 名字） |
| `pseudocode/all_decompiled.c` | Ghidra 反编译的全部关键函数伪代码（汇总，约 3000 行） |
| `pseudocode/*.c` | 每个函数单独的伪代码文件（29 个 JNI 函数） |

## 反编译说明

- 工具：**Ghidra 12.2** headless（Java 25）+ DecompInterface
- 目标函数：29 个 `Java_dev_pulsar_home_VrEngineNative_*` JNI 导出函数
- 原库编译参数：clang 18.0.3 + LTO + bolt + PGO（Android NDK r522817c）
- 伪代码因编译器优化与 C++ 名字修饰，变量名/控制流为 Ghidra 推断，不等同于原始源码，
  但**准确反映程序结构与逻辑**。

## 关键结构（从伪代码还原）

```cpp
// 全局单例引擎
ph::VrEngine* ph::gEngine;          // 0x2e70 字节的大对象
ph::Pulsar6DofRuntime runtime;       // 位于 gEngine + 0x1a8

// JNI 函数本质是对单例引擎的方法调用，例如：
create()          -> new ph::VrEngine() 并保存到 gEngine
configureWindow() -> 加锁后写 gEngine+窗口槽位(0x5c 字节/slot, 共5槽)的字段
load6DofRuntime() -> 读取传入路径字符串 -> runtime.loadLibraries(path)
start6DofSlam()   -> 校验 byte[] 长度为 0x27e0(10208) -> runtime.startSlam(buf, 10208)
renderFrame()     -> 触发 TimeWarp/双目合成渲染
feedImu()/feedExternalHead6Dof()/... -> 喂入追踪数据到引擎
```

## 与 Java 层的对应

- Java 的 `VrEngineNative`（`../java/dev/pulsar/home/VrEngineNative.java`）声明 29 个 native 方法，
  与本头文件一一对应。
- `sample-mode2.bin`（10208 字节 = 0x27e0）作为 `start6DofSlam(byte[])` 的入参，伪代码中校验了这一长度。
- `load6DofRuntime(String)` 接收 `Runtime82Importer` 导入的 `runtime82/` 目录路径，
  调用 `loadLibraries()` 动态 `dlopen` 华为 SLAM 库。

## 安全复核

对全部 29 个函数及 so 的导入符号复核：仅涉及 `dlopen/dlsym`、`opengl es 3.0`、
`memcpy/strlen` 等常规操作，**无 socket、无 execve、无文件加密、无反调试**。
