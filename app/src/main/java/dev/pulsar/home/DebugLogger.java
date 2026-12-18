package dev.pulsar.home;

import android.content.Context;
import android.hardware.display.DisplayManager;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.provider.Settings;
import android.util.Log;
import android.view.Display;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FilenameFilter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Supplier;
/* loaded from: classes.dex */
public final class DebugLogger {
    private static final long MAX_FILE_BYTES = 8388608;
    private static final int MAX_LOG_FILES = 6;
    private static final String TAG = "PulsarDebug";
    private static long bytesWritten;
    private static File currentFile;
    private static File latestFile;
    private static BufferedWriter latestWriter;
    private static File logDir;
    private static int markerSeq;
    private static BufferedWriter writer;
    private static volatile boolean enabled = false;
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(new ThreadFactory() { // from class: dev.pulsar.home.DebugLogger$$ExternalSyntheticLambda7
        @Override // java.util.concurrent.ThreadFactory
        public final Thread newThread(Runnable runnable) {
            return DebugLogger.lambda$static$0(runnable);
        }
    });
    private static final int RING_CAPACITY = 240;
    private static final ArrayDeque<String> RING = new ArrayDeque<>((int) RING_CAPACITY);
    private static final ThreadLocal<SimpleDateFormat> LINE_FMT = ThreadLocal.withInitial(new Supplier() { // from class: dev.pulsar.home.DebugLogger$$ExternalSyntheticLambda8
        @Override // java.util.function.Supplier
        public final Object get() {
            return DebugLogger.lambda$static$1();
        }
    });
    private static final ThreadLocal<SimpleDateFormat> FILE_FMT = ThreadLocal.withInitial(new Supplier() { // from class: dev.pulsar.home.DebugLogger$$ExternalSyntheticLambda9
        @Override // java.util.function.Supplier
        public final Object get() {
            return DebugLogger.lambda$static$2();
        }
    });

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ Thread lambda$static$0(Runnable runnable) {
        Thread thread = new Thread(runnable, "PulsarDebugIO");
        thread.setDaemon(true);
        return thread;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ SimpleDateFormat lambda$static$1() {
        return new SimpleDateFormat("HH:mm:ss.SSS", Locale.ROOT);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ SimpleDateFormat lambda$static$2() {
        return new SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT);
    }

    private static String formatNowLine() {
        SimpleDateFormat simpleDateFormat = LINE_FMT.get();
        return simpleDateFormat != null ? simpleDateFormat.format(new Date()) : HomePrefs.DEF_CINEMA_URL;
    }

    private static String formatNowFile() {
        SimpleDateFormat simpleDateFormat = FILE_FMT.get();
        return simpleDateFormat != null ? simpleDateFormat.format(new Date()) : HomePrefs.DEF_CINEMA_URL;
    }

    private DebugLogger() {
    }

    public static synchronized void init(Context context) {
        synchronized (DebugLogger.class) {
            if (logDir != null) {
                return;
            }
            File externalFilesDir = context.getApplicationContext().getExternalFilesDir("debug_logs");
            if (externalFilesDir == null) {
                externalFilesDir = new File(context.getApplicationContext().getFilesDir(), "debug_logs");
            }
            if (!externalFilesDir.exists()) {
                externalFilesDir.mkdirs();
            }
            logDir = externalFilesDir;
            latestFile = new File(logDir, "latest.log");
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static String getLogDirPath() {
        return logDir != null ? logDir.getAbsolutePath() : "/sdcard/Android/data/dev.pulsar.home/files/debug_logs";
    }

    public static String getCurrentFileName() {
        return currentFile != null ? currentFile.getName() : "未开启记录";
    }

    public static synchronized void setEnabled(final Context context, boolean z, final String str) {
        synchronized (DebugLogger.class) {
            init(context);
            if (enabled == z) {
                return;
            }
            enabled = z;
            if (z) {
                markerSeq = 0;
                IO.execute(new Runnable() { // from class: dev.pulsar.home.DebugLogger$$ExternalSyntheticLambda5
                    @Override // java.lang.Runnable
                    public final void run() {
                        DebugLogger.openNewSessionFile(context.getApplicationContext(), str);
                    }
                });
            } else {
                appendInternal("DEBUG", "调试日志记录已关闭");
                IO.execute(new Runnable() { // from class: dev.pulsar.home.DebugLogger$$ExternalSyntheticLambda6
                    @Override // java.lang.Runnable
                    public final void run() {
                        DebugLogger.closeWriter();
                    }
                });
            }
        }
    }

    public static void log(String str, String str2) {
        if (enabled) {
            appendInternal(str, str2);
        }
    }

    public static void logf(String str, String str2, Object... objArr) {
        if (enabled) {
            appendInternal(str, String.format(Locale.ROOT, str2, objArr));
        }
    }

    public static void markAnomaly(Context context, String str, String str2) {
        init(context);
        if (!enabled) {
            setEnabled(context, true, str2);
        }
        int i = markerSeq + 1;
        markerSeq = i;
        StringBuilder append = new StringBuilder().append("\n================ [USER ANOMALY MARKER #").append(i).append("] ================\nNote: ").append((str == null || str.isEmpty()) ? "(user tapped mark)" : "(user tapped mark)").append("\n");
        if (str2 == null) {
            str2 = HomePrefs.DEF_CINEMA_URL;
        }
        appendInternal("MARKER", append.append(str2).append("\n==================================================================").toString());
        IO.execute(new Runnable() { // from class: dev.pulsar.home.DebugLogger$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                DebugLogger.flushWriter();
            }
        });
    }

    public static String captureFullSnapshot(Context context, String str) {
        Display[] displays;
        Display.Mode[] supportedModes;
        init(context);
        String formatNowFile = formatNowFile();
        File file = new File(logDir, "snapshot-" + formatNowFile + ".txt");
        File file2 = new File(logDir, "latest_snapshot.txt");
        StringBuilder sb = new StringBuilder(16384);
        sb.append("=== PULSAR-Home Diagnostic Snapshot ===\n");
        sb.append("Time: ").append(formatNowFile).append('\n');
        sb.append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append(" (").append(Build.DEVICE).append(")\n");
        sb.append("Android: ").append(Build.VERSION.RELEASE).append(" (SDK ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("ABIs: ").append(Arrays.toString(Build.SUPPORTED_ABIS)).append('\n');
        sb.append("OverlayPerm: ").append(Settings.canDrawOverlays(context)).append('\n');
        sb.append("AccessibilityConnected: ").append(VrAccessibilityService.isConnected()).append('\n');
        sb.append("PulsarInstalled: ").append(PulsarPoseClient.isPulsarInstalled(context)).append('\n');
        sb.append("DebugLoggingActive: ").append(enabled).append('\n');
        sb.append("\n--- Live VR Service State ---\n");
        sb.append(str != null ? str : "(unavailable)").append('\n');
        sb.append("\n--- Displays & Supported Modes ---\n");
        try {
            DisplayManager displayManager = (DisplayManager) context.getSystemService("display");
            if (displayManager != null) {
                for (Display display : displayManager.getDisplays()) {
                    Display.Mode mode = display.getMode();
                    sb.append(String.format(Locale.ROOT, "Display #%d: name='%s' cur=%dx%d@%.2fHz state=%d\n", Integer.valueOf(display.getDisplayId()), display.getName(), Integer.valueOf(mode.getPhysicalWidth()), Integer.valueOf(mode.getPhysicalHeight()), Float.valueOf(mode.getRefreshRate()), Integer.valueOf(display.getState())));
                    for (Display.Mode mode2 : display.getSupportedModes()) {
                        sb.append(String.format(Locale.ROOT, "   modeId=%d  %dx%d @ %.2f Hz\n", Integer.valueOf(mode2.getModeId()), Integer.valueOf(mode2.getPhysicalWidth()), Integer.valueOf(mode2.getPhysicalHeight()), Float.valueOf(mode2.getRefreshRate())));
                    }
                }
            }
        } catch (Throwable th) {
            sb.append("Display query error: ").append(th).append('\n');
        }
        sb.append("\n--- USB Devices ---\n");
        try {
            UsbManager usbManager = (UsbManager) context.getSystemService("usb");
            if (usbManager != null) {
                sb.append("Total USB devices: ").append(usbManager.getDeviceList().size()).append('\n');
                for (UsbDevice usbDevice : usbManager.getDeviceList().values()) {
                    sb.append(String.format(Locale.ROOT, "USB %04x:%04x id=%d perm=%s product='%s' ifaces=%d\n", Integer.valueOf(usbDevice.getVendorId()), Integer.valueOf(usbDevice.getProductId()), Integer.valueOf(usbDevice.getDeviceId()), Boolean.valueOf(usbManager.hasPermission(usbDevice)), usbDevice.getProductName(), Integer.valueOf(usbDevice.getInterfaceCount())));
                    for (int i = 0; i < usbDevice.getInterfaceCount(); i++) {
                        UsbInterface usbInterface = usbDevice.getInterface(i);
                        sb.append(String.format(Locale.ROOT, "   if %d/%d class=%d.%d eps=%d\n", Integer.valueOf(usbInterface.getId()), Integer.valueOf(usbInterface.getAlternateSetting()), Integer.valueOf(usbInterface.getInterfaceClass()), Integer.valueOf(usbInterface.getInterfaceSubclass()), Integer.valueOf(usbInterface.getEndpointCount())));
                        for (int i2 = 0; i2 < usbInterface.getEndpointCount(); i2++) {
                            UsbEndpoint endpoint = usbInterface.getEndpoint(i2);
                            sb.append(String.format(Locale.ROOT, "      ep 0x%02x dir=%d type=%d maxPkt=%d\n", Integer.valueOf(endpoint.getAddress()), Integer.valueOf(endpoint.getDirection()), Integer.valueOf(endpoint.getType()), Integer.valueOf(endpoint.getMaxPacketSize())));
                        }
                    }
                }
            }
        } catch (Throwable th2) {
            sb.append("USB query error: ").append(th2).append('\n');
        }
        sb.append("\n--- Recent In-Memory Events ---\n");
        synchronized (RING) {
            Iterator<String> it = RING.iterator();
            while (it.hasNext()) {
                sb.append(it.next()).append('\n');
            }
        }
        sb.append("\n--- App Logcat Tail (last 350 lines) ---\n");
        try {
            Process start = new ProcessBuilder("logcat", "-d", "-t", "350", "-v", "time", "PulsarHome:V", "PulsarHostSvc:V", "PulsarHomeUSB:V", "PulsarUsb:V", "PulsarPoseClient:V", "PulsarCinema:V", "PulsarPcDesk:V", "PulsarAcc:V", "PulsarDebug:V", "Pulsar:V", "AndroidRuntime:E", "*:S").redirectErrorStream(true).start();
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(start.getInputStream(), StandardCharsets.UTF_8));
            while (true) {
                String readLine = bufferedReader.readLine();
                if (readLine == null) {
                    break;
                }
                sb.append(readLine).append('\n');
            }
            bufferedReader.close();
            start.waitFor();
        } catch (Throwable th3) {
            sb.append("logcat capture error: ").append(th3).append('\n');
        }
        String sb2 = sb.toString();
        writeStringFile(file, sb2);
        writeStringFile(file2, sb2);
        pruneOldFiles();
        if (enabled) {
            appendInternal("SNAPSHOT", "已导出诊断快照: " + file.getName());
        }
        return file.getAbsolutePath();
    }

    public static String readTail(int i) {
        String str;
        synchronized (RING) {
            if (RING.isEmpty()) {
                if (enabled) {
                    str = "(已开启记录，等待事件...)";
                } else {
                    str = "(调试日志默认关闭；打开上方开关后开始记录，或点击「抓取诊断快照」)";
                }
                return str;
            }
            StringBuilder sb = new StringBuilder();
            int size = RING.size() - i;
            int i2 = 0;
            int max = Math.max(0, size);
            Iterator<String> it = RING.iterator();
            while (it.hasNext()) {
                String next = it.next();
                int i3 = i2 + 1;
                if (i2 >= max) {
                    sb.append(next).append('\n');
                }
                i2 = i3;
            }
            return sb.toString();
        }
    }

    public static String listLogFilesSummary() {
        if (logDir == null || !logDir.exists()) {
            return "目录尚未创建";
        }
        File[] listFiles = logDir.listFiles();
        if (listFiles == null || listFiles.length == 0) {
            return "暂无日志文件";
        }
        Arrays.sort(listFiles, Comparator.comparingLong(new DebugLogger$$ExternalSyntheticLambda4()).reversed());
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(listFiles.length, 8); i++) {
            File file = listFiles[i];
            sb.append(String.format(Locale.ROOT, "• %s (%.1f KB)\n", file.getName(), Double.valueOf(file.length() / 1024.0d)));
        }
        return sb.toString().trim();
    }

    public static void clearLogs(final Context context) {
        init(context);
        synchronized (RING) {
            RING.clear();
        }
        IO.execute(new Runnable() { // from class: dev.pulsar.home.DebugLogger$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                DebugLogger.lambda$clearLogs$4(context);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$clearLogs$4(Context context) {
        closeWriter();
        File[] listFiles = logDir.listFiles();
        if (listFiles != null) {
            for (File file : listFiles) {
                file.delete();
            }
        }
        currentFile = null;
        bytesWritten = 0L;
        if (enabled) {
            openNewSessionFile(context.getApplicationContext(), "日志已清空并重新开启新会话");
        }
    }

    private static void appendInternal(String str, String str2) {
        final String str3 = formatNowLine() + " [" + str + "] " + str2;
        Log.d(TAG, str3);
        synchronized (RING) {
            if (RING.size() >= RING_CAPACITY) {
                RING.removeFirst();
            }
            RING.addLast(str3);
        }
        IO.execute(new Runnable() { // from class: dev.pulsar.home.DebugLogger$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                DebugLogger.writeLine(str3);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openNewSessionFile(Context context, String str) {
        closeWriter();
        if (logDir == null) {
            return;
        }
        pruneOldFiles();
        String formatNowFile = formatNowFile();
        currentFile = new File(logDir, "session-" + formatNowFile + ".log");
        bytesWritten = 0L;
        try {
            writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(currentFile, true), StandardCharsets.UTF_8));
            String str2 = "=== PULSAR-Home Debug Session " + formatNowFile + " ===\nDevice: " + Build.MANUFACTURER + " " + Build.MODEL + " / Android " + Build.VERSION.RELEASE + "\nADB pull path: " + logDir.getAbsolutePath() + "\n" + (str != null ? str + "\n" : HomePrefs.DEF_CINEMA_URL) + "=================================================\n";
            writer.write(str2);
            writer.flush();
            bytesWritten += str2.length();
            if (latestFile != null) {
                latestWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(latestFile, false), StandardCharsets.UTF_8));
                latestWriter.write(str2);
                latestWriter.flush();
            }
        } catch (Throwable th) {
            Log.e(TAG, "openNewSessionFile failed", th);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void writeLine(String str) {
        if (writer == null) {
            return;
        }
        if (bytesWritten >= MAX_FILE_BYTES) {
            try {
                writer.write("--- MAX FILE SIZE (8MB) REACHED, STOPPING FILE APPEND ---\n");
                writer.flush();
            } catch (Throwable th) {
            }
            closeWriter();
            return;
        }
        try {
            writer.write(str);
            writer.write(10);
            writer.flush();
            bytesWritten += str.length() + 1;
            if (latestWriter != null) {
                latestWriter.write(str);
                latestWriter.write(10);
                latestWriter.flush();
            }
        } catch (Throwable th2) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void flushWriter() {
        try {
            if (writer != null) {
                writer.flush();
            }
        } catch (Throwable th) {
        }
        try {
            if (latestWriter != null) {
                latestWriter.flush();
            }
        } catch (Throwable th2) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void closeWriter() {
        if (writer != null) {
            try {
                writer.flush();
                writer.close();
            } catch (Throwable th) {
            }
            writer = null;
        }
        if (latestWriter != null) {
            try {
                latestWriter.flush();
                latestWriter.close();
            } catch (Throwable th2) {
            }
            latestWriter = null;
        }
    }

    private static void writeStringFile(File file, String str) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(file, false);
            fileOutputStream.write(str.getBytes(StandardCharsets.UTF_8));
            fileOutputStream.close();
        } catch (Throwable th) {
        }
    }

    private static void pruneOldFiles() {
        File[] listFiles;
        if (logDir == null || (listFiles = logDir.listFiles(new FilenameFilter() { // from class: dev.pulsar.home.DebugLogger$$ExternalSyntheticLambda3
            @Override // java.io.FilenameFilter
            public final boolean accept(File file, String str) {
                return DebugLogger.lambda$pruneOldFiles$6(file, str);
            }
        })) == null || listFiles.length <= 6) {
            return;
        }
        Arrays.sort(listFiles, Comparator.comparingLong(new DebugLogger$$ExternalSyntheticLambda4()));
        for (int i = 0; i < listFiles.length - 6; i++) {
            listFiles[i].delete();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ boolean lambda$pruneOldFiles$6(File file, String str) {
        return str.startsWith("session-") || str.startsWith("snapshot-");
    }
}
