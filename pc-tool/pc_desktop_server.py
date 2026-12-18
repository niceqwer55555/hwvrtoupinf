#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
PULSAR Home — PC 局域网电脑桌面串流服务端
================================================

与 VR 端 PcDesktopClient.java 配套的电脑端工具。抓取本机桌面，
用 ffmpeg 编码为 H.264 (Annex-B)，按自定义 PHPC 协议推送给 VR 头显，
并接收 VR 端回传的指针事件（移动/点击）来控制电脑鼠标。

PHPC 协议（与 PcDesktopClient.java 完全一致）：
  TCP 连接建立后：
    [4 bytes] 协议头 "PHPC"  = 50 48 50 43
    [2 bytes] width  (big-endian unsigned short)
    [2 bytes] height (big-endian unsigned short)
  随后循环发送视频帧：
    [4 bytes] 帧长度 (big-endian signed int, 0 < len <= 8388608)
    [N bytes] H.264 Annex-B 数据（一个访问单元/关键帧片段）
  接收指针事件（VR -> PC），每条 13 字节：
    [1 byte ] type   1=移动光标, 2=点击
    [4 bytes] x      float big-endian, 归一化 0.0~1.0
    [4 bytes] y      float big-endian, 归一化 0.0~1.0
    [4 bytes] button int big-endian, 1=左键(点击时有效)

用法：
  python pc_desktop_server.py                    # 默认 0.0.0.0:19090, 1280x720, 30fps
  python pc_desktop_server.py --port 19090 --width 1600 --height 900 --fps 30
  python pc_desktop_server.py --bitrate 4M --preset ultrafast
  python pc_desktop_server.py --no-input         # 只推流，不接收鼠标控制

依赖：
  pip install Pillow
  ffmpeg 需在 PATH 中（或 --ffmpeg 指定路径）
鼠标控制：优先 pyautogui，未安装时用各平台原生命令回退。
"""

import argparse
import os
import socket
import struct
import subprocess
import sys
import threading
import time

MAGIC = b"PHPC"
MAX_FRAME = 8388608  # 与客户端读取上限一致

# ---------------- 日志 ----------------
def log(msg):
    print("[PHPC] " + str(msg), flush=True)

# ---------------- 鼠标控制 ----------------
class MouseController:
    """跨平台鼠标：优先 pyautogui，否则用平台原生命令回退。"""

    def __init__(self, enabled=True):
        self.enabled = enabled
        self.pyautogui = None
        if enabled:
            try:
                import pyautogui
                pyautogui.FAILSAFE = False
                self.pyautogui = pyautogui
                log("鼠标控制: pyautogui")
            except Exception:
                self.platform = sys.platform
                log("鼠标控制: 平台回退 (%s)，建议 pip install pyautogui" % sys.platform)

    def move(self, nx, ny, width, height):
        if not self.enabled:
            return
        x = int(max(0.0, min(1.0, nx)) * width)
        y = int(max(0.0, min(1.0, ny)) * height)
        try:
            if self.pyautogui:
                self.pyautogui.moveTo(x, y, duration=0)
            elif sys.platform == "win32":
                import ctypes
                ctypes.windll.user32.SetCursorPos(x, y)
            elif sys.platform == "darwin":
                subprocess.run(["cliclick", "m:%d,%d" % (x, y)],
                               stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
            else:
                subprocess.run(["xdotool", "mousemove", str(x), str(y)],
                               stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        except Exception as e:
            log("move 失败: %s" % e)

    def click(self, button=1):
        if not self.enabled:
            return
        try:
            if self.pyautogui:
                self.pyautogui.click(button="left" if button == 1 else "right")
            elif sys.platform == "win32":
                import ctypes
                down = 0x0002 if button == 1 else 0x0008
                up = 0x0004 if button == 1 else 0x0010
                ctypes.windll.user32.mouse_event(down, 0, 0, 0, 0)
                ctypes.windll.user32.mouse_event(up, 0, 0, 0, 0)
            elif sys.platform == "darwin":
                subprocess.run(["cliclick", "c:."], stdout=subprocess.DEVNULL,
                               stderr=subprocess.DEVNULL)
            else:
                subprocess.run(["xdotool", "click", str(button)],
                               stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        except Exception as e:
            log("click 失败: %s" % e)

# ---------------- 帧分割器 ----------------
class AnnexBFrameSplitter:
    """把 ffmpeg 输出的 H.264 Annex-B 字节流按访问单元(VCL)切成一帧一帧。
       以下一个 VCL NALU (type 1/5) 的出现作为新帧边界，关键帧前的 SPS/PPS 归入同帧。"""

    START3 = b"\x00\x00\x01"
    START4 = b"\x00\x00\x00\x01"

    def __init__(self):
        self.buf = bytearray()
        self.pending = bytearray()  # 当前帧累积（含 SPS/PPS/SEI）
        self.has_vcl = False

    @staticmethod
    def _nal_type(nal):
        # nal 不含起始码，首字节低 5 位为 type
        if not nal:
            return -1
        return nal[0] & 0x1F

    def feed(self, data):
        """喂入任意字节，返回切好的帧列表（bytes）。"""
        self.buf.extend(data)
        frames = []
        while True:
            # 找到下一个起始码位置（从索引 3 开始，保留前面 NALU 的起始码）
            pos = -1
            start_len = 0
            i = 3
            n = len(self.buf)
            while i + 2 < n:
                if self.buf[i] == 0 and self.buf[i + 1] == 0 and self.buf[i + 2] == 1:
                    if i >= 1 and self.buf[i - 1] == 0:
                        pos = i - 1
                        start_len = 4
                    else:
                        pos = i
                        start_len = 3
                    break
                i += 1
            if pos < 0:
                break
            nal = bytes(self.buf[start_len:pos])
            # 过滤 AUD(type9)/SEI(type6) 不计为 VCL，但保留到 pending
            ntype = self._nal_type(nal)
            is_vcl = ntype in (1, 5)
            if is_vcl and self.has_vcl:
                # 遇到新的 VCL，上一帧完成
                if self.pending:
                    frames.append(bytes(self.pending))
                self.pending = bytearray()
                self.has_vcl = False
            self.pending.extend(bytes(self.buf[:pos]))
            if is_vcl:
                self.has_vcl = True
            del self.buf[:pos]
        return frames

    def flush(self):
        if self.pending:
            out = bytes(self.pending)
            self.pending = bytearray()
            self.has_vcl = False
            return [out]
        return []

# ---------------- 抓屏 ----------------
class ScreenGrabber:
    """用 PIL.ImageGrab 抓屏，输出 RGB raw bytes 给 ffmpeg。"""

    def __init__(self, width, height, fps, rotate=0, test_pattern=False):
        self.width = width
        self.height = height
        self.fps = fps
        self.rotate = rotate
        self.test_pattern = test_pattern
        if test_pattern:
            log("抓屏: 测试图案模式（用于无显示器环境自测）")
            return
        try:
            from PIL import ImageGrab
            self.ImageGrab = ImageGrab
        except Exception:
            log("缺少 Pillow！请 pip install Pillow")
            raise

    def grab_raw(self):
        from PIL import Image
        if self.test_pattern:
            # 生成一个带移动色块的渐变图案，便于验证编码/传输链路
            import math
            t = int(time.time() * 1000) / 1000.0
            img = Image.new("RGB", (self.width, self.height))
            px = img.load()
            w, h = self.width, self.height
            cx = int((0.5 + 0.4 * math.sin(t)) * w)
            cy = int((0.5 + 0.4 * math.cos(t * 0.7)) * h)
            for y in range(0, h, 2):
                for x in range(0, w, 2):
                    c = (x * 255 // w, y * 255 // h, 128)
                    for dy in range(2):
                        for dx in range(2):
                            if x + dx < w and y + dy < h:
                                px[x + dx, y + dy] = c
            # 画一个移动方块
            for y in range(cy - 20, cy + 20):
                for x in range(cx - 20, cx + 20):
                    if 0 <= x < w and 0 <= y < h:
                        px[x, y] = (255, 60, 60)
            return img.tobytes()
        img = self.ImageGrab.grab()
        if self.rotate:
            img = img.rotate(self.rotate, expand=False)
        img = img.resize((self.width, self.height))
        return img.convert("RGB").tobytes()

# ---------------- ffmpeg 编码器 ----------------
def detect_encoder(ffmpeg_bin, preferred=None):
    """探测可用的 H.264 编码器：优先 libx264，回退 libopenh264（无需硬件）。"""
    try:
        out = subprocess.run([ffmpeg_bin, "-hide_banner", "-encoders"],
                             stdout=subprocess.PIPE, stderr=subprocess.STDOUT,
                             timeout=10).stdout.decode("utf-8", "ignore")
    except Exception:
        out = ""
    candidates = []
    if preferred:
        candidates.append(preferred)
    candidates += ["libx264", "libopenh264"]
    for enc in candidates:
        if enc in out:
            return enc
    return "libx264"  # 默认，让 ffmpeg 自己报错

def start_ffmpeg(ffmpeg_bin, width, height, fps, bitrate, preset, tune="zerolatency", encoder=None):
    enc = detect_encoder(ffmpeg_bin, encoder)
    log("H.264 编码器: " + enc)
    # 注意：h264 muxer 直接输出 Annex-B，无需 h264_mp4toannexb（该 bsf 仅针对 mp4 封装）
    cmd = [
        ffmpeg_bin, "-y",
        "-f", "rawvideo",
        "-pix_fmt", "rgb24",
        "-s", "%dx%d" % (width, height),
        "-r", str(fps),
        "-i", "pipe:0",
        "-an",
        "-c:v", enc,
    ]
    if enc == "libx264":
        cmd += ["-preset", preset, "-tune", tune]
    elif enc == "libopenh264":
        cmd += ["-profile:v", "high", "-coder", "1"]
    cmd += [
        "-b:v", bitrate,
        "-pix_fmt", "yuv420p",
        "-f", "h264",
        "pipe:1",
    ]
    log("ffmpeg: " + " ".join(cmd))
    return subprocess.Popen(cmd, stdin=subprocess.PIPE, stdout=subprocess.PIPE,
                            stderr=subprocess.PIPE, bufsize=0)

# ---------------- 客户端会话 ----------------
def handle_client(conn, args, grabber, mouse):
    log("客户端已连接: %s" % (conn.getpeername(),))
    splitter = AnnexBFrameSplitter()
    ffmpeg = None
    stop = threading.Event()

    def input_reader():
        """接收 VR 回传的指针事件（13 字节/条）。"""
        try:
            conn.settimeout(None)
            while not stop.is_set():
                head = conn.recv(1)
                if not head:
                    break
                payload = b""
                while len(payload) < 12:
                    chunk = conn.recv(12 - len(payload))
                    if not chunk:
                        return
                    payload += chunk
                typ = head[0]
                x, y = struct.unpack(">ff", payload[:8])
                button = struct.unpack(">i", payload[8:12])[0]
                if typ == 1:
                    mouse.move(x, y, args.width, args.height)
                elif typ == 2:
                    mouse.click(button)
        except Exception as e:
            if not stop.is_set():
                log("输入通道结束: %s" % e)

    try:
        # 1) 协议握手
        conn.sendall(MAGIC + struct.pack(">HH", args.width, args.height))
        log("已发送协议头 PHPC %dx%d" % (args.width, args.height))

        # 2) 启动输入接收线程
        threading.Thread(target=input_reader, daemon=True).start()

        # 3) 启动 ffmpeg
        ffmpeg = start_ffmpeg(args.ffmpeg, args.width, args.height, args.fps,
                              args.bitrate, args.preset, encoder=args.encoder)

        # 消费 ffmpeg stderr，防止管道写满导致编码器阻塞
        def drain_stderr():
            try:
                for line in ffmpeg.stderr:
                    pass
            except Exception:
                pass
        threading.Thread(target=drain_stderr, daemon=True).start()

        frame_interval = 1.0 / args.fps
        next_frame = time.time()

        while True:
            now = time.time()
            if now < next_frame:
                time.sleep(min(next_frame - now, frame_interval))
            next_frame += frame_interval
            raw = grabber.grab_raw()
            ffmpeg.stdin.write(raw)
            # 读取编码器可用输出（非阻塞循环）
            while True:
                # 通过 select 判断 stdout 是否有数据
                import select
                ready, _, _ = select.select([ffmpeg.stdout], [], [], 0)
                if not ready:
                    break
                chunk = ffmpeg.stdout.read(65536)
                if not chunk:
                    break
                for frame in splitter.feed(chunk):
                    send_frame(conn, frame)
        # 理论不到达
        for frame in splitter.flush():
            send_frame(conn, frame)
    except (BrokenPipeError, ConnectionResetError):
        log("客户端断开")
    except Exception as e:
        log("会话异常: %s" % e)
    finally:
        stop.set()
        if ffmpeg:
            try:
                ffmpeg.stdin.close()
            except Exception:
                pass
            try:
                ffmpeg.terminate()
            except Exception:
                pass
        conn.close()
        log("会话结束")

def send_frame(conn, frame):
    if not frame or len(frame) > MAX_FRAME:
        return
    conn.sendall(struct.pack(">i", len(frame)) + frame)

# ---------------- 主程序 ----------------
def main():
    ap = argparse.ArgumentParser(description="PULSAR Home PC 桌面串流服务端 (PHPC)")
    ap.add_argument("--host", default="0.0.0.0", help="监听地址 (默认 0.0.0.0)")
    ap.add_argument("--port", type=int, default=19090, help="监听端口 (默认 19090)")
    ap.add_argument("--width", type=int, default=1280, help="视频宽度 (默认 1280)")
    ap.add_argument("--height", type=int, default=720, help="视频高度 (默认 720)")
    ap.add_argument("--fps", type=int, default=30, help="帧率 (默认 30)")
    ap.add_argument("--bitrate", default="4M", help="H.264 码率 (默认 4M)")
    ap.add_argument("--preset", default="ultrafast", help="x264 preset (默认 ultrafast)")
    ap.add_argument("--ffmpeg", default="ffmpeg", help="ffmpeg 可执行路径")
    ap.add_argument("--rotate", type=int, default=0, choices=[0, 90, 180, 270],
                    help="画面旋转角度 (默认 0)")
    ap.add_argument("--no-input", action="store_true", help="不接收鼠标控制")
    ap.add_argument("--once", action="store_true", help="只服务一个客户端后退出")
    ap.add_argument("--test-pattern", action="store_true", help="用测试图案代替真实抓屏（自测用）")
    ap.add_argument("--encoder", default=None, help="指定 H.264 编码器（默认自动探测 libx264/libopenh264）")
    args = ap.parse_args()

    # 偶数的宽高（H.264 yuv420p 要求）
    args.width -= args.width % 2
    args.height -= args.height % 2

    mouse = MouseController(enabled=not (args.no_input or args.test_pattern))
    grabber = ScreenGrabber(args.width, args.height, args.fps, args.rotate,
                            test_pattern=args.test_pattern)

    srv = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    srv.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    srv.bind((args.host, args.port))
    srv.listen(1)
    log("监听 %s:%d，等待 VR 连接...（VR 端填此电脑的 IP 和端口 %d）" %
        (args.host, args.port, args.port))
    log("提示：确保电脑与 VR 在同一局域网，且防火墙放行 TCP %d" % args.port)
    try:
        while True:
            conn, addr = srv.accept()
            handle_client(conn, args, grabber, mouse)
            if args.once:
                break
    except KeyboardInterrupt:
        log("退出")
    finally:
        srv.close()

if __name__ == "__main__":
    main()
