@echo off
chcp 65001 >nul
title PULSAR Home - PC 桌面串流服务端
cd /d "%~dp0"

echo ============================================
echo   PULSAR Home  PC 桌面串流服务端
echo ============================================
echo.

where python >nul 2>nul
if errorlevel 1 (
    echo [错误] 未找到 Python，请先安装 Python 3.8+ 并勾选 "Add to PATH"
    pause
    exit /b 1
)

echo 正在检查依赖...
python -c "import PIL" >nul 2>nul
if errorlevel 1 (
    echo 正在安装 Pillow...
    python -m pip install Pillow
)

where ffmpeg >nul 2>nul
if errorlevel 1 (
    echo [警告] 未找到 ffmpeg，请先安装并将 ffmpeg.exe 放入本目录或加入 PATH
    echo         下载地址: https://www.gyan.dev/ffmpeg/builds/
    pause
)

echo.
echo 服务即将启动，默认端口 19090
echo 在 VR 端「电脑桌面」页填写本机局域网 IP 即可连接
echo 按 Ctrl+C 停止服务
echo.
python pc_desktop_server.py %*
pause
