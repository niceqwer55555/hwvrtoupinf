# PULSAR Home — PC 局域网桌面串流工具（C 版）

与 VR 端 `PcDesktopClient` 配套的电脑端服务端，**纯 C 实现**。抓取本机桌面 → 交给 ffmpeg 编码为 H.264 (Annex-B) → 按 PHPC 协议推流给 VR 头显，并接收 VR 端回传的准星移动/点击来控制电脑鼠标。

相比旧的 Python 版：无需 Python/Pillow/pyautogui 依赖，只需一个 C 编译器 + ffmpeg，性能更好、延迟更低。抓屏直接用 ffmpeg 平台设备（gdigrab / x11grab / avfoundation）。

## 1. 编译

需要：C 编译器（gcc/clang/mingw-w64）+ make + ffmpeg（含 H.264 编码器）。

```bash
# Linux / macOS
make

# Windows（mingw-w64，在 MSYS2/MinGW 终端里）
make
# 或手动：gcc -O2 -o pc_desktop_server.exe pc_desktop_server.c -lws2_32
```

编译产物：Linux/macOS 为 `pc_desktop_server`，Windows 为 `pc_desktop_server.exe`。
`make clean` 可清理产物。

> 直接用脚本启动更简单：Windows 双击 `启动串流.bat`，macOS/Linux 运行 `./start-pc-tool.sh`，两者会自动编译。

## 2. 启动服务

```bash
./pc_desktop_server                                  # 0.0.0.0:19090, 1280x720, 30fps
./pc_desktop_server --port 19090 --width 1600 --height 900 --fps 30
./pc_desktop_server --bitrate 5M --encoder libx264  # 指定编码器
```

完整参数见 `./pc_desktop_server --help`：

| 参数 | 说明 | 默认 |
| --- | --- | --- |
| `--host ADDR` | 监听地址 | `0.0.0.0` |
| `--port N` | 监听端口 | `19090` |
| `--width N` / `--height N` | 视频分辨率（自动取偶数） | 1280 / 720 |
| `--fps N` | 帧率 | 30 |
| `--bitrate STR` | H.264 码率 | 4M |
| `--preset STR` | x264 preset | ultrafast |
| `--encoder NAME` | 指定编码器（默认自动探测 libx264/libopenh264） | 自动 |
| `--no-input` | 只推流，不接收鼠标控制 | 关 |
| `--once` | 只服务一个客户端后退出 | 关 |
| `--test-pattern` | 测试图案代替抓屏（无显示器自测） | 关 |

无显示器自测：
```bash
./pc_desktop_server --test-pattern --once
```

鼠标控制依赖：
- Windows：原生 `SetCursorPos`/`mouse_event`，无需额外软件。
- macOS：需 `cliclick`（`brew install cliclick`）。
- Linux：需 `xdotool`（`sudo apt install xdotool`）。

## 3. VR 端连接

在 PULSAR Home 的「电脑桌面」页填入**此电脑的局域网 IP**和端口 `19090`（默认），点击连接。

- 电脑与 VR 头显必须在同一局域网。
- Windows 防火墙需放行 TCP 19090 入站。
- 首次运行 Linux 若无 X11 显示，用 `--test-pattern` 验证链路，或配置 `DISPLAY` 环境变量。

## 4. 协议说明（PHPC）

| 阶段 | 方向 | 数据 |
| --- | --- | --- |
| 握手 | PC → VR | `PHPC` (4B) + width (2B, BE) + height (2B, BE) |
| 视频帧 | PC → VR | length (4B, BE) + H.264 Annex-B 数据 |
| 指针 | VR → PC | type (1B) + x (4B float BE) + y (4B float BE) + button (4B int BE) |

指针 `type`：`1`=移动光标（x/y 为 0~1 归一化坐标），`2`=点击（button=1 左键）。

## 5. 注视点击

VR 端开启「头控凝视点击」后，准星对准 HUD 按钮约 1 秒即自动触发点击；准星圆环显示注视进度。手柄射线点击照常可用。
