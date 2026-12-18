package dev.pulsar.home;

import android.content.Context;
import android.content.res.AssetManager;
import android.net.Uri;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
/* loaded from: classes.dex */
public final class Runtime82Importer {
    public static final String EXPECTED_SHA256 = "e0af366239d1c9c8ad384651a3173dfdfccac9ba221768f4db6c5349101d1444";
    private static final Set<String> REQUIRED_LIBS = new HashSet(Arrays.asList("libarvr_slam.so", "libVR6Dof.so", "libctrl3dof.so", "libc++_shared.so", "libhcl.so", "libhiai.so", "libhiai_ir.so", "libhiai_hcl_model_runtime.so"));

    public static File getRuntimeDir(Context context) {
        return new File(context.getFilesDir(), "runtime82");
    }

    public static boolean isInstalled(Context context) {
        File runtimeDir = getRuntimeDir(context);
        if (!new File(runtimeDir, "libarvr_slam.so").isFile() || !new File(runtimeDir, "libc++_shared.so").isFile()) {
            installFromAssets(context);
        }
        return new File(runtimeDir, "libarvr_slam.so").isFile() && new File(runtimeDir, "libc++_shared.so").isFile();
    }

    /* 从 APK 内置 assets/arm64-v8a 自动安装 3.5.0.82 运行时库（开箱即用） */
    private static void installFromAssets(Context context) {
        File runtimeDir = getRuntimeDir(context);
        if (!runtimeDir.exists() && !runtimeDir.mkdirs()) {
            return;
        }
        AssetManager assets = context.getAssets();
        byte[] buf = new byte[65536];
        for (String lib : REQUIRED_LIBS) {
            File out = new File(runtimeDir, lib);
            if (out.isFile()) {
                continue;
            }
            InputStream in = null;
            FileOutputStream fos = null;
            try {
                in = assets.open("arm64-v8a/" + lib);
                fos = new FileOutputStream(out);
                int r;
                while ((r = in.read(buf)) > 0) {
                    fos.write(buf, 0, r);
                }
                fos.close();
                fos = null;
                out.setReadable(true, true);
                out.setExecutable(true, true);
            } catch (IOException e) {
                // 单个库解压失败时忽略，由后续 isInstalled 校验决定结果
            } finally {
                if (fos != null) {
                    try {
                        fos.close();
                    } catch (IOException ignored) {
                    }
                }
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException ignored) {
                    }
                }
            }
        }
    }

    public static String importFromUri(Context context, Uri uri) throws Exception {
        MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
        byte[] bArr = new byte[65536];
        InputStream openInputStream = context.getContentResolver().openInputStream(uri);
        try {
            if (openInputStream == null) {
                throw new IOException("无法读取所选文件");
            }
            while (true) {
                int read = openInputStream.read(bArr);
                if (read <= 0) {
                    break;
                }
                messageDigest.update(bArr, 0, read);
            }
            if (openInputStream != null) {
                openInputStream.close();
            }
            StringBuilder sb = new StringBuilder();
            for (byte b : messageDigest.digest()) {
                sb.append(String.format("%02x", Integer.valueOf(b & 255)));
            }
            if (!EXPECTED_SHA256.equals(sb.toString())) {
                throw new IOException("APK SHA-256 不匹配 3.5.0.82 原版 (" + sb.substring(0, 12) + ")");
            }
            File runtimeDir = getRuntimeDir(context);
            if (runtimeDir.exists() || runtimeDir.mkdirs()) {
                openInputStream = context.getContentResolver().openInputStream(uri);
                try {
                    ZipInputStream zipInputStream = new ZipInputStream(new BufferedInputStream(openInputStream));
                    int i = 0;
                    while (true) {
                        ZipEntry nextEntry = zipInputStream.getNextEntry();
                        if (nextEntry == null) {
                            break;
                        }
                        String name = nextEntry.getName();
                        if (name.startsWith("assets/arm64-v8a/")) {
                            String substring = name.substring("assets/arm64-v8a/".length());
                            if (REQUIRED_LIBS.contains(substring)) {
                                File file = new File(runtimeDir, substring);
                                FileOutputStream fileOutputStream = new FileOutputStream(file);
                                while (true) {
                                    int read2 = zipInputStream.read(bArr);
                                    if (read2 <= 0) {
                                        break;
                                    }
                                    fileOutputStream.write(bArr, 0, read2);
                                }
                                fileOutputStream.close();
                                file.setReadable(true, true);
                                i++;
                            }
                        }
                    }
                    zipInputStream.close();
                    if (openInputStream != null) {
                        openInputStream.close();
                    }
                    if (i < 2) {
                        throw new IOException("未找到完整的 arm64-v8a 核心库 (" + i + ")");
                    }
                    return VrEngineNative.load6DofRuntime(runtimeDir.getAbsolutePath());
                } finally {
                }
            }
            throw new IOException("创建运行目录失败");
        } finally {
        }
    }

    public static byte[] loadDeviceConfig(Context context) throws IOException {
        File externalFilesDir = context.getExternalFilesDir(null);
        if (externalFilesDir != null) {
            File file = new File(externalFilesDir, "helmet.bin");
            if (file.isFile() && file.length() == 10208) {
                return readFully(new FileInputStream(file), 10208);
            }
        }
        return readFully(context.getAssets().open("sample-mode2.bin"), 10208);
    }

    private static byte[] readFully(InputStream inputStream, int i) throws IOException {
        byte[] bArr = new byte[i];
        int i2 = 0;
        while (i2 < i) {
            try {
                int read = inputStream.read(bArr, i2, i - i2);
                if (read <= 0) {
                    throw new IOException("配置文件长度不足: " + i2);
                }
                i2 += read;
            } catch (Throwable th) {
                if (inputStream != null) {
                    try {
                        inputStream.close();
                    } catch (Throwable th2) {
                        th.addSuppressed(th2);
                    }
                }
                throw th;
            }
        }
        if (inputStream != null) {
            inputStream.close();
        }
        return bArr;
    }
}
