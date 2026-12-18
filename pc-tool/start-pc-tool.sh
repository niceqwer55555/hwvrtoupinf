#!/usr/bin/env bash
# PULSAR Home - PC 桌面串流服务端启动脚本 (macOS / Linux)
set -e
cd "$(dirname "$0")"

echo "============================================"
echo "  PULSAR Home  PC 桌面串流服务端"
echo "============================================"
echo

if ! command -v python3 >/dev/null 2>&1; then
    echo "[错误] 未找到 python3，请先安装 Python 3.8+"
    exit 1
fi

if ! python3 -c "import PIL" >/dev/null 2>&1; then
    echo "正在安装 Pillow..."
    python3 -m pip install Pillow
fi

if ! command -v ffmpeg >/dev/null 2>&1; then
    echo "[警告] 未找到 ffmpeg，请先安装："
    echo "  macOS:   brew install ffmpeg"
    echo "  Ubuntu:  sudo apt install ffmpeg"
    exit 1
fi

echo "服务即将启动，默认端口 19090"
echo "在 VR 端「电脑桌面」页填写本机局域网 IP 即可连接"
echo "按 Ctrl+C 停止服务"
echo
python3 pc_desktop_server.py "$@"
