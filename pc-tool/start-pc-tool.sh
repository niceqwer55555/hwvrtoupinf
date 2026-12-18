#!/usr/bin/env bash
# PULSAR Home - PC 桌面串流服务端启动脚本 (macOS / Linux) —— C 版
set -e
cd "$(dirname "$0")"

echo "============================================"
echo "  PULSAR Home  PC 桌面串流服务端 (C)"
echo "============================================"
echo

if ! command -v cc >/dev/null 2>&1 && ! command -v gcc >/dev/null 2>&1 && ! command -v clang >/dev/null 2>&1; then
    echo "[错误] 未找到 C 编译器，请先安装："
    echo "  Ubuntu:  sudo apt install build-essential"
    echo "  macOS:   xcode-select --install"
    exit 1
fi

if ! command -v make >/dev/null 2>&1; then
    echo "[错误] 未找到 make，请先安装"
    exit 1
fi

if ! command -v ffmpeg >/dev/null 2>&1; then
    echo "[警告] 未找到 ffmpeg，请先安装："
    echo "  macOS:   brew install ffmpeg"
    echo "  Ubuntu:  sudo apt install ffmpeg"
    exit 1
fi

echo "正在编译..."
make

if [ ! -x ./pc_desktop_server ]; then
    echo "[错误] 编译失败，未生成 pc_desktop_server"
    exit 1
fi

echo
echo "服务即将启动，默认端口 19090"
echo "在 VR 端「电脑桌面」页填写本机局域网 IP 即可连接"
echo "按 Ctrl+C 停止服务"
echo
exec ./pc_desktop_server "$@"
