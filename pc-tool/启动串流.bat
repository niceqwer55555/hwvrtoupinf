@echo off
chcp 65001 >nul
title PULSAR Home - PC 桌面串流服务端 (C)
cd /d "%~dp0"

echo ============================================
echo   PULSAR Home  PC 桌面串流服务端 (C)
echo ============================================
echo.

where gcc >nul 2>nul
if errorlevel 1 (
    echo [错误] 未找到 gcc (mingw-w64)，请先安装并加入 PATH
    echo   MSYS2: pacman -S mingw-w64-x86_64-gcc make
    echo   或将 gcc.exe 所在目录加入系统 PATH
    pause
    exit /b 1
)

where ffmpeg >nul 2>nul
if errorlevel 1 (
    echo [警告] 未找到 ffmpeg，请先安装并将 ffmpeg.exe 放入本目录或加入 PATH
    echo         下载地址: https://www.gyan.dev/ffmpeg/builds/
    pause
)

echo 正在编译 pc_desktop_server.exe ...
gcc -O2 -Wall -o pc_desktop_server.exe pc_desktop_server.c -lws2_32
if errorlevel 1 (
    echo [错误] 编译失败
    pause
    exit /b 1
)

echo.
echo 服务即将启动，默认端口 19090
echo 在 VR 端「电脑桌面」页填写本机局域网 IP 即可连接
echo 按 Ctrl+C 停止服务
echo.
pc_desktop_server.exe %*
pause
