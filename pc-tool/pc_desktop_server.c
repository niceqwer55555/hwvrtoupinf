/*
 * PULSAR Home - PC 局域网桌面串流服务端 (PHPC)  [C 版本]
 * ==========================================================
 * 与 VR 端 PcDesktopClient.java 配套。抓取本机桌面 -> H.264(Annex-B)
 * 编码 -> 按 PHPC 协议推送给 VR 头显，并接收 VR 回传的指针事件控制鼠标。
 *
 * PHPC 协议（与 PcDesktopClient.java 完全一致）：
 *   TCP 建立后 PC -> VR:
 *     [4B] "PHPC" (50 48 50 43)
 *     [2B] width  (big-endian u16)
 *     [2B] height (big-endian u16)
 *   随后循环发送视频帧 PC -> VR:
 *     [4B] 帧长度 (big-endian s32, 0 < len <= 8388608)
 *     [NB] H.264 Annex-B 数据（一个访问单元）
 *   指针事件 VR -> PC，每条 13 字节:
 *     [1B] type  1=移动光标 2=点击
 *     [4B] x     float big-endian, 0.0~1.0
 *     [4B] y     float big-endian, 0.0~1.0
 *     [4B] button int big-endian, 1=左键(点击时有效)
 *
 * 抓屏策略：直接交给 ffmpeg 平台设备，C 层只处理协议/管道/切帧/鼠标：
 *   Windows : -f gdigrab
 *   Linux   : -f x11grab
 *   macOS   : -f avfoundation
 *   自测    : -f lavfi -i testsrc2  (无需显示器)
 *
 * 编译：
 *   Linux/macOS : make            (或 gcc -O2 -Wall -o pc_desktop_server pc_desktop_server.c -lpthread)
 *   Windows     : gcc -O2 -o pc_desktop_server.exe pc_desktop_server.c -lws2_32
 *
 * 运行：
 *   ./pc_desktop_server                                   # 0.0.0.0:19090, 1280x720, 30fps
 *   ./pc_desktop_server --port 19090 --width 1600 --height 900 --fps 30
 *   ./pc_desktop_server --bitrate 5M --encoder libx264
 *   ./pc_desktop_server --test-pattern --once             # 无显示器自测
 *   ./pc_desktop_server --no-input                        # 只推流不接收鼠标控制
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <stdint.h>
#include <stdarg.h>
#include <time.h>

/* ---------------- 平台抽象层 ---------------- */
#ifdef _WIN32
  #include <winsock2.h>
  #include <ws2tcpip.h>
  #include <windows.h>
  #include <io.h>
  #include <fcntl.h>
  typedef SOCKET sock_t;
  typedef HANDLE thread_t;
  #define CLOSESOCK(s)      closesocket(s)
  #define POPEN(cmd, mode)  _popen((cmd), "r")
  #define PCLOSE(fp)        _pclose(fp)
  #define THREAD_RET        DWORD WINAPI
  #define INVALID_SOCK      INVALID_SOCKET
#else
  #include <sys/types.h>
  #include <sys/socket.h>
  #include <netinet/in.h>
  #include <arpa/inet.h>
  #include <unistd.h>
  #include <pthread.h>
  #include <signal.h>
  typedef int sock_t;
  typedef pthread_t thread_t;
  #define CLOSESOCK(s)      close(s)
  #define POPEN(cmd, mode)  popen((cmd), "r")
  #define PCLOSE(fp)        pclose(fp)
  #define THREAD_RET        void *
  #define INVALID_SOCK      (-1)
#endif

#define MAGIC "PHPC"
#define MAX_FRAME 8388608   /* 与客户端读取上限一致 */

/* ---------------- 全局配置 ---------------- */
typedef struct {
    const char *host;
    int port;
    int width, height, fps;
    const char *bitrate;
    const char *preset;
    const char *ffmpeg;
    const char *encoder;   /* NULL = 自动探测 */
    int no_input;
    int once;
    int test_pattern;
} Options;

typedef struct {
    sock_t conn;
    const Options *opt;
    volatile int stop;
} ClientCtx;

/* ---------------- 工具函数 ---------------- */
static void plog(const char *fmt, ...) {
    va_list ap;
    va_start(ap, fmt);
    printf("[PHPC] ");
    vprintf(fmt, ap);
    printf("\n");
    fflush(stdout);
    va_end(ap);
}

static char *xstrdup(const char *s) {
    size_t n = strlen(s) + 1;
    char *p = (char *)malloc(n);
    if (p) memcpy(p, s, n);
    return p;
}

/* big-endian 读取 */
static int32_t read_be32(const unsigned char *p) {
    return ((int32_t)p[0] << 24) | ((int32_t)p[1] << 16) |
           ((int32_t)p[2] << 8)  | ((int32_t)p[3]);
}
static float read_be_float(const unsigned char *p) {
    uint32_t u = ((uint32_t)p[0] << 24) | ((uint32_t)p[1] << 16) |
                 ((uint32_t)p[2] << 8)  | ((uint32_t)p[3]);
    float f;
    memcpy(&f, &u, 4);
    return f;
}

static int send_all(sock_t s, const void *buf, size_t len) {
    const char *p = (const char *)buf;
    while (len > 0) {
        int n = send(s, p, (int)(len > 65536 ? 65536 : len), 0);
        if (n <= 0) return -1;
        p += n;
        len -= (size_t)n;
    }
    return 0;
}

static int recv_all(sock_t s, void *buf, size_t len) {
    char *p = (char *)buf;
    while (len > 0) {
        int n = recv(s, p, (int)len, 0);
        if (n <= 0) return -1;
        p += n;
        len -= (size_t)n;
    }
    return 0;
}

/* ---------------- 鼠标控制（跨平台） ---------------- */
static void mouse_move(int x, int y) {
#ifdef _WIN32
    SetCursorPos(x, y);
#elif defined(__APPLE__)
    char cmd[160];
    snprintf(cmd, sizeof(cmd), "cliclick m:%d,%d >/dev/null 2>&1", x, y);
    if (system(cmd) != 0) { /* 忽略 */ }
#else
    char cmd[160];
    snprintf(cmd, sizeof(cmd), "xdotool mousemove %d %d >/dev/null 2>&1", x, y);
    if (system(cmd) != 0) { /* 忽略 */ }
#endif
}

static void mouse_click(int button) {
#ifdef _WIN32
    if (button == 1) {
        mouse_event(MOUSEEVENTF_LEFTDOWN, 0, 0, 0, 0);
        mouse_event(MOUSEEVENTF_LEFTUP, 0, 0, 0, 0);
    } else {
        mouse_event(MOUSEEVENTF_RIGHTDOWN, 0, 0, 0, 0);
        mouse_event(MOUSEEVENTF_RIGHTUP, 0, 0, 0, 0);
    }
#elif defined(__APPLE__)
    if (system("cliclick c:. >/dev/null 2>&1") != 0) { /* 忽略 */ }
#else
    char cmd[96];
    snprintf(cmd, sizeof(cmd), "xdotool click %d >/dev/null 2>&1", button);
    if (system(cmd) != 0) { /* 忽略 */ }
#endif
}

/* ---------------- Annex-B 帧分割器 ----------------
 * 把 ffmpeg 输出的 H.264 Annex-B 字节流按访问单元切成一帧一帧。
 * 以下一个 VCL NALU(type 1/5) 的出现作为新帧边界，关键帧前 SPS/PPS 归入同帧。 */
typedef struct {
    unsigned char *buf;      size_t len, cap;
    unsigned char *pending;  size_t plen, pcap;
    int has_vcl;
} Splitter;

static void sbuf_reserve(unsigned char **buf, size_t *cap, size_t need) {
    if (*cap >= need) return;
    size_t nc = *cap ? *cap * 2 : 65536;
    while (nc < need) nc *= 2;
    *buf = (unsigned char *)realloc(*buf, nc);
    *cap = nc;
}

static void sbuf_append(unsigned char **buf, size_t *len, size_t *cap,
                        const unsigned char *data, size_t n) {
    sbuf_reserve(buf, cap, *len + n);
    memcpy(*buf + *len, data, n);
    *len += n;
}

typedef void (*emit_fn)(const unsigned char *frame, size_t len, void *ud);

static void splitter_feed(Splitter *sp, const unsigned char *data, size_t n,
                          emit_fn emit, void *ud) {
    sbuf_append(&sp->buf, &sp->len, &sp->cap, data, n);
    for (;;) {
        size_t j = 3, pos = 0, start_len = 0;
        int found = 0;
        while (j + 2 < sp->len) {
            if (sp->buf[j] == 0 && sp->buf[j + 1] == 0 && sp->buf[j + 2] == 1) {
                if (j >= 1 && sp->buf[j - 1] == 0) { pos = j - 1; start_len = 4; }
                else                               { pos = j;     start_len = 3; }
                found = 1;
                break;
            }
            j++;
        }
        if (!found) break;

        const unsigned char *nal = sp->buf + start_len;
        size_t nal_len = pos - start_len;
        int ntype = nal_len > 0 ? (nal[0] & 0x1F) : -1;
        int is_vcl = (ntype == 1 || ntype == 5);

        if (is_vcl && sp->has_vcl) {
            if (sp->plen > 0) emit(sp->pending, sp->plen, ud);
            sp->plen = 0;
            sp->has_vcl = 0;
        }
        sbuf_append(&sp->pending, &sp->plen, &sp->pcap, sp->buf, pos);
        if (is_vcl) sp->has_vcl = 1;

        memmove(sp->buf, sp->buf + pos, sp->len - pos);
        sp->len -= pos;
    }
}

static void splitter_free(Splitter *sp) {
    free(sp->buf);
    free(sp->pending);
}

/* ---------------- 帧发送 ---------------- */
static void emit_frame(const unsigned char *frame, size_t len, void *ud) {
    ClientCtx *ctx = (ClientCtx *)ud;
    unsigned char hdr[4];
    if (ctx->stop) return;
    if (len == 0 || len > MAX_FRAME) return;
    hdr[0] = (unsigned char)((len >> 24) & 0xFF);
    hdr[1] = (unsigned char)((len >> 16) & 0xFF);
    hdr[2] = (unsigned char)((len >> 8) & 0xFF);
    hdr[3] = (unsigned char)(len & 0xFF);
    if (send_all(ctx->conn, hdr, 4) < 0 ||
        send_all(ctx->conn, frame, len) < 0) {
        ctx->stop = 1;
    }
}

/* ---------------- 输入接收线程：解析 VR 回传指针事件 ---------------- */
static void input_loop(ClientCtx *ctx) {
    unsigned char pkt[13];
    while (!ctx->stop) {
        if (recv_all(ctx->conn, pkt, sizeof(pkt)) < 0) break;
        unsigned char type = pkt[0];
        float x = read_be_float(pkt + 1);
        float y = read_be_float(pkt + 5);
        int32_t button = read_be32(pkt + 9);
        if (ctx->opt->no_input) continue;
        if (type == 1) {
            if (x < 0.0f) x = 0.0f;
            if (x > 1.0f) x = 1.0f;
            if (y < 0.0f) y = 0.0f;
            if (y > 1.0f) y = 1.0f;
            mouse_move((int)(x * ctx->opt->width), (int)(y * ctx->opt->height));
        } else if (type == 2) {
            mouse_click((int)button);
        }
    }
}

#ifdef _WIN32
static THREAD_RET input_thread(void *p) { input_loop((ClientCtx *)p); return 0; }
static thread_t spawn_thread(ClientCtx *ctx) {
    return CreateThread(NULL, 0, input_thread, ctx, 0, NULL);
}
#else
static THREAD_RET input_thread(void *p) { input_loop((ClientCtx *)p); return NULL; }
static thread_t spawn_thread(ClientCtx *ctx) {
    thread_t t;
    pthread_create(&t, NULL, input_thread, ctx);
    return t;
}
#endif

/* ---------------- 编码器探测 ---------------- */
static char *detect_encoder(const char *ffmpeg, const char *preferred) {
    char cmd[600];
    char out[65536];
    size_t got = 0;
    const char *cands[3];
    int i;

    snprintf(cmd, sizeof(cmd), "\"%s\" -hide_banner -encoders 2>&1", ffmpeg);
    FILE *fp = POPEN(cmd, "r");
    if (fp) {
        got = fread(out, 1, sizeof(out) - 1, fp);
        out[got] = '\0';
        PCLOSE(fp);
    } else {
        out[0] = '\0';
    }
    cands[0] = preferred;
    cands[1] = "libx264";
    cands[2] = "libopenh264";
    for (i = 0; i < 3; i++) {
        if (cands[i] && strstr(out, cands[i])) return xstrdup(cands[i]);
    }
    return xstrdup("libx264");
}

/* ---------------- 构造 ffmpeg 命令 ---------------- */
static char *build_ffmpeg_cmd(const Options *opt, char *enc_out, size_t enc_out_sz) {
    char *enc = detect_encoder(opt->ffmpeg, opt->encoder);
    char input[600], extra[160], cmd[2400];

    snprintf(enc_out, enc_out_sz, "%s", enc);

    if (opt->test_pattern) {
        snprintf(input, sizeof(input),
                 "-f lavfi -i \"testsrc2=size=%dx%d:rate=%d\"",
                 opt->width, opt->height, opt->fps);
    } else {
#ifdef _WIN32
        snprintf(input, sizeof(input),
                 "-f gdigrab -framerate %d -offset_x 0 -offset_y 0 -video_size %dx%d -i desktop",
                 opt->fps, opt->width, opt->height);
#elif defined(__APPLE__)
        snprintf(input, sizeof(input),
                 "-f avfoundation -framerate %d -i 0", opt->fps);
#else
        const char *disp = getenv("DISPLAY");
        if (!disp || !*disp) disp = ":0";
        snprintf(input, sizeof(input),
                 "-f x11grab -framerate %d -video_size %dx%d -i %s",
                 opt->fps, opt->width, opt->height, disp);
#endif
    }

    if (strstr(enc, "x264")) {
        snprintf(extra, sizeof(extra), "-preset %s -tune zerolatency", opt->preset);
    } else {
        snprintf(extra, sizeof(extra), "-profile:v high -coder 1");
    }

    /* h264 muxer 直接输出 Annex-B，无需 h264_mp4toannexb（该 bsf 仅针对 mp4 封装） */
    snprintf(cmd, sizeof(cmd),
             "\"%s\" -y -hide_banner -loglevel error %s "
             "-vf \"scale=%d:%d,format=yuv420p\" -an -c:v %s %s "
             "-b:v %s -f h264 pipe:1",
             opt->ffmpeg, input, opt->width, opt->height, enc, extra, opt->bitrate);

    free(enc);
    return xstrdup(cmd);
}

/* ---------------- 客户端会话 ---------------- */
static void handle_client(sock_t conn, const Options *opt) {
    ClientCtx ctx;
    unsigned char hdr[8];
    char enc[64];
    char *cmd;
    FILE *fp;
    Splitter sp;
    unsigned char chunk[65536];
    thread_t th;
    int started_input = 0;

    plog("客户端已连接");
    ctx.conn = conn;
    ctx.opt = opt;
    ctx.stop = 0;

    /* 1) 协议握手 */
    memcpy(hdr, MAGIC, 4);
    hdr[4] = (unsigned char)((opt->width >> 8) & 0xFF);
    hdr[5] = (unsigned char)(opt->width & 0xFF);
    hdr[6] = (unsigned char)((opt->height >> 8) & 0xFF);
    hdr[7] = (unsigned char)(opt->height & 0xFF);
    if (send_all(conn, hdr, sizeof(hdr)) < 0) {
        plog("握手失败：客户端已断开");
        CLOSESOCK(conn);
        return;
    }
    plog("已发送协议头 PHPC %dx%d", opt->width, opt->height);

    /* 2) 启动输入接收线程 */
    if (!opt->no_input) {
        th = spawn_thread(&ctx);
        started_input = 1;
    }

    /* 3) 启动 ffmpeg 编码管道 */
    cmd = build_ffmpeg_cmd(opt, enc, sizeof(enc));
    plog("H.264 编码器: %s", enc);
    plog("ffmpeg: %s", cmd);
    fp = POPEN(cmd, "r");
    free(cmd);
    if (!fp) {
        plog("错误：无法启动 ffmpeg，请检查 --ffmpeg 路径");
        ctx.stop = 1;
        CLOSESOCK(conn);
        return;
    }
#ifdef _WIN32
    _setmode(_fileno(fp), _O_BINARY);   /* 管道必须二进制模式，否则 0x0A 被转换 */
#endif

    /* 4) 读 ffmpeg stdout -> 切帧 -> 发送 */
    memset(&sp, 0, sizeof(sp));
    while (!ctx.stop) {
        size_t n = fread(chunk, 1, sizeof(chunk), fp);
        if (n == 0) break;
        splitter_feed(&sp, chunk, n, emit_frame, &ctx);
    }
    if (!ctx.stop && sp.plen > 0) emit_frame(sp.pending, sp.plen, &ctx);

    /* 5) 清理 */
    PCLOSE(fp);
    ctx.stop = 1;
    if (started_input) {
#ifdef _WIN32
        WaitForSingleObject(th, 500);
#else
        pthread_join(th, NULL);
#endif
    }
    splitter_free(&sp);
    CLOSESOCK(conn);
    plog("会话结束");
}

/* ---------------- 参数解析 ---------------- */
static void usage(const char *prog) {
    printf("用法: %s [选项]\n", prog);
    printf("  --host ADDR       监听地址 (默认 0.0.0.0)\n");
    printf("  --port N          监听端口 (默认 19090)\n");
    printf("  --width N         视频宽度 (默认 1280，自动取偶数)\n");
    printf("  --height N        视频高度 (默认 720，自动取偶数)\n");
    printf("  --fps N           帧率 (默认 30)\n");
    printf("  --bitrate STR     H.264 码率 (默认 4M)\n");
    printf("  --preset STR      x264 preset (默认 ultrafast)\n");
    printf("  --ffmpeg PATH     ffmpeg 可执行路径 (默认 ffmpeg)\n");
    printf("  --encoder NAME    指定 H.264 编码器 (默认自动探测 libx264/libopenh264)\n");
    printf("  --no-input        只推流，不接收鼠标控制\n");
    printf("  --once            只服务一个客户端后退出\n");
    printf("  --test-pattern    用测试图案代替真实抓屏（无显示器自测）\n");
    printf("  -h, --help        显示帮助\n");
}

static int parse_args(int argc, char **argv, Options *opt) {
    int i;
    /* 默认值 */
    opt->host = "0.0.0.0";
    opt->port = 19090;
    opt->width = 1280;
    opt->height = 720;
    opt->fps = 30;
    opt->bitrate = "4M";
    opt->preset = "ultrafast";
    opt->ffmpeg = "ffmpeg";
    opt->encoder = NULL;
    opt->no_input = 0;
    opt->once = 0;
    opt->test_pattern = 0;

    for (i = 1; i < argc; i++) {
        if (!strcmp(argv[i], "-h") || !strcmp(argv[i], "--help")) {
            usage(argv[0]);
            return 1;
        } else if (!strcmp(argv[i], "--host") && i + 1 < argc) {
            opt->host = argv[++i];
        } else if (!strcmp(argv[i], "--port") && i + 1 < argc) {
            opt->port = atoi(argv[++i]);
        } else if (!strcmp(argv[i], "--width") && i + 1 < argc) {
            opt->width = atoi(argv[++i]);
        } else if (!strcmp(argv[i], "--height") && i + 1 < argc) {
            opt->height = atoi(argv[++i]);
        } else if (!strcmp(argv[i], "--fps") && i + 1 < argc) {
            opt->fps = atoi(argv[++i]);
        } else if (!strcmp(argv[i], "--bitrate") && i + 1 < argc) {
            opt->bitrate = argv[++i];
        } else if (!strcmp(argv[i], "--preset") && i + 1 < argc) {
            opt->preset = argv[++i];
        } else if (!strcmp(argv[i], "--ffmpeg") && i + 1 < argc) {
            opt->ffmpeg = argv[++i];
        } else if (!strcmp(argv[i], "--encoder") && i + 1 < argc) {
            opt->encoder = argv[++i];
        } else if (!strcmp(argv[i], "--no-input")) {
            opt->no_input = 1;
        } else if (!strcmp(argv[i], "--once")) {
            opt->once = 1;
        } else if (!strcmp(argv[i], "--test-pattern")) {
            opt->test_pattern = 1;
        } else {
            plog("未知参数: %s", argv[i]);
        }
    }
    if (opt->width < 16) opt->width = 16;
    if (opt->height < 16) opt->height = 16;
    opt->width -= opt->width % 2;    /* yuv420p 要求偶数 */
    opt->height -= opt->height % 2;
    return 0;
}

/* ---------------- 主程序 ---------------- */
int main(int argc, char **argv) {
    Options opt;
    sock_t srv, conn;
    struct sockaddr_in addr;
    int yes = 1;

    if (parse_args(argc, argv, &opt) != 0) return 0;

#ifdef _WIN32
    {
        WSADATA wsa;
        if (WSAStartup(MAKEWORD(2, 2), &wsa) != 0) {
            plog("WSAStartup 失败");
            return 1;
        }
    }
#else
    signal(SIGPIPE, SIG_IGN);   /* 防止向断开的 socket 发送时进程被 SIGPIPE 杀死 */
#endif

    srv = socket(AF_INET, SOCK_STREAM, 0);
    if (srv == INVALID_SOCK) {
        plog("创建 socket 失败");
        return 1;
    }
    setsockopt(srv, SOL_SOCKET, SO_REUSEADDR, (const char *)&yes, sizeof(yes));

    memset(&addr, 0, sizeof(addr));
    addr.sin_family = AF_INET;
    addr.sin_port = htons((unsigned short)opt.port);
    if (strcmp(opt.host, "0.0.0.0") == 0 || strcmp(opt.host, "*") == 0) {
        addr.sin_addr.s_addr = htonl(INADDR_ANY);
    } else {
        addr.sin_addr.s_addr = inet_addr(opt.host);
    }

    if (bind(srv, (struct sockaddr *)&addr, sizeof(addr)) < 0) {
        plog("绑定 %s:%d 失败（端口被占用？）", opt.host, opt.port);
        CLOSESOCK(srv);
        return 1;
    }
    if (listen(srv, 1) < 0) {
        plog("listen 失败");
        CLOSESOCK(srv);
        return 1;
    }

    plog("监听 %s:%d，等待 VR 连接...（VR 端填此电脑的 IP 和端口 %d）",
         opt.host, opt.port, opt.port);
    plog("提示：确保电脑与 VR 在同一局域网，且防火墙放行 TCP %d", opt.port);

    for (;;) {
        conn = accept(srv, NULL, NULL);
        if (conn == INVALID_SOCK) break;
        handle_client(conn, &opt);
        if (opt.once) break;
    }

    CLOSESOCK(srv);
#ifdef _WIN32
    WSACleanup();
#endif
    return 0;
}
