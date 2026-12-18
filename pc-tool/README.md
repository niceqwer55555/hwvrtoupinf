# PULSAR Home — PC 局域网桌面串流工具

与 VR 端 `PcDesktopClient` 配套的电脑端服务端。抓取本机桌面 → H.264 编码 → 按 PHPC 协议推流给 VR 头显，并接收 VR 端的准星移动/点击来操作电脑鼠标。

## 快速开始

### 1. 准备环境
- Python 3.8+
- ffmpeg（需包含 H.264 编码器，脚本自动探测 `libx264` / `libopenh264`）
- 安装抓屏依赖：

```bash
pip install Pillow
# 可选：让鼠标控制更顺畅（不装则用系统命令回退）
pip install pyautogui
```

- Windows 用户可直接双击 `启动串流.bat`（会自动尝试安装依赖）。
- macOS / Linux 用户运行 `./start-pc-tool.sh`。

### 2. 启动服务

```bash
python pc_desktop_server.py
```

默认监听 `0.0.0.0:19090`，1280x720，30fps。常用参数：

```bash
# 自定义分辨率/帧率/码率
python pc_desktop_server.py --width 1600 --height 900 --fps 30 --bitrate 5M

# 竖屏（手机/竖屏桌面）旋转
python pc_desktop_server.py --rotate 90

# 只推流，不允许 VR 控制鼠标
python pc_desktop_server.py --no-input

# 无显示器环境自测（生成测试图案）
python pc_desktop_server.py --test-pattern --once
```

完整参数见 `python pc_desktop_server.py --help`。

### 3. VR 端连接
在 PULSAR Home 的「电脑桌面」页填入**此电脑的局域网 IP**和端口 `19090`（默认），点击连接。

- 电脑与 VR 头显必须在同一局域网。
- Windows 防火墙需放行 TCP 19090 入站。

## 协议说明（PHPC）

| 阶段 | 方向 | 数据 |
| --- | --- | --- |
| 握手 | PC → VR | `PHPC` (4B) + width (2B, BE) + height (2B, BE) |
| 视频帧 | PC → VR | length (4B, BE) + H.264 Annex-B 数据 |
| 指针 | VR → PC | type (1B) + x (4B float BE) + y (4B float BE) + button (4B int BE) |

指针 `type`：`1`=移动光标（x/y 为 0~1 归一化坐标），`2`=点击（button=1 左键）。

## 注视点击

VR 端开启「头控凝视点击」后，准星对准 HUD 按钮约 0.85 秒即自动触发点击；准星圆环会显示注视进度。手柄射线点击照常可用。
