package dev.pulsar.vr;

import dev.pulsar.vr.PoseFrame;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class Trace {
    private Ring bridge;
    volatile long marker;
    private Ring points;
    private Ring timing;
    final Ring hid = new Ring(16384, 140);
    final Ring frames = new Ring(1024, 36);
    final Ring usb = new Ring(8192, 20);
    final ByteBuffer poses = ByteBuffer.allocateDirect(196616).order(ByteOrder.LITTLE_ENDIAN);
    final long start = System.nanoTime();

    /* loaded from: classes.dex */
    static final class Ring {
        final int capacity;
        long count;
        final ByteBuffer data;
        final int stride;

        Ring(int i, int i2) {
            this.capacity = i;
            this.stride = i2;
            this.data = ByteBuffer.allocate(i * i2).order(ByteOrder.LITTLE_ENDIAN);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public ByteBuffer next(long j) {
            ByteBuffer byteBuffer = this.data;
            long j2 = this.count;
            this.count = 1 + j2;
            byteBuffer.position(((int) (j2 % this.capacity)) * this.stride);
            return this.data.putLong(j);
        }

        void write(ZipOutputStream zipOutputStream, String str) throws IOException {
            zipOutputStream.putNextEntry(new ZipEntry(str));
            int min = (int) Math.min(this.count, this.capacity);
            int i = (int) ((this.count - min) % this.capacity);
            int min2 = Math.min(min, this.capacity - i);
            zipOutputStream.write(this.data.array(), i * this.stride, this.stride * min2);
            zipOutputStream.write(this.data.array(), 0, (min - min2) * this.stride);
            zipOutputStream.closeEntry();
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void sent(long j, int i, int i2, int i3, int i4) {
        if (this.bridge == null) {
            this.bridge = new Ring(4096, 32);
        }
        this.bridge.next(System.nanoTime()).putLong(j).putInt(i).putInt(i2).putInt(i3).putInt(i4);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void timing(PoseFrame poseFrame, long j) {
        if (this.timing == null) {
            this.timing = new Ring(512, 40);
        }
        PoseFrame.Prediction prediction = poseFrame.prediction;
        ByteBuffer putLong = this.timing.next(poseFrame.deviceNs).putLong(j).putLong(System.nanoTime()).putLong(prediction == null ? 0L : prediction.deviceNs);
        int i = 1;
        ByteBuffer putInt = putLong.putInt((prediction == null || prediction.model1 == null) ? 0 : 1);
        if (prediction == null || prediction.model2 == null) {
            i = 0;
        }
        putInt.putInt(i);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void points(long j, float[] fArr, int i, float[] fArr2, int i2) {
        if (this.points == null) {
            this.points = new Ring(512, 1040);
        }
        ByteBuffer putInt = this.points.next(j).putInt(i).putInt(i2);
        if (i > 64 || i2 > 64) {
            return;
        }
        for (int i3 = 0; i3 < i * 2; i3++) {
            putInt.putFloat(fArr[i3]);
        }
        for (int i4 = 0; i4 < i2 * 2; i4++) {
            putInt.putFloat(fArr2[i4]);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void report(long j, byte[] bArr, int i) {
        if (i > 128) {
            throw new IllegalArgumentException("HID >128");
        }
        ByteBuffer put = this.hid.next(j).putInt(i).put(bArr, 0, i);
        while (i < 128) {
            put.put((byte) 0);
            i++;
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void save(File file, String str, long j) throws IOException {
        long nanoTime = System.nanoTime();
        long j2 = this.poses.getLong(0);
        if (file == null) {
            throw new IOException("Trace 目录不可用");
        }
        File createTempFile = File.createTempFile("trace-", ".tmp", file);
        ZipOutputStream zipOutputStream = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(createTempFile)));
        try {
            zipOutputStream.setLevel(0);
            zipOutputStream.putNextEntry(new ZipEntry("session.txt"));
            zipOutputStream.write(("PTRACE2\nstart=" + this.start + "\nend=" + nanoTime + "\nmarker=" + this.marker + "\ncpu_ms=" + j + "\nhid=" + this.hid.count + "\nframes=" + this.frames.count + "\nusb=" + this.usb.count + "\nposes=" + j2 + "\n" + str).getBytes("UTF-8"));
            zipOutputStream.closeEntry();
            if (this.bridge != null) {
                this.bridge.write(zipOutputStream, "bridge.bin");
            }
            if (this.timing != null) {
                this.timing.write(zipOutputStream, "timing.bin");
            }
            if (this.points != null) {
                this.points.write(zipOutputStream, "points.bin");
            }
            this.hid.write(zipOutputStream, "hid.bin");
            this.frames.write(zipOutputStream, "frames.bin");
            this.usb.write(zipOutputStream, "usb.bin");
            zipOutputStream.putNextEntry(new ZipEntry("poses.bin"));
            byte[] bArr = new byte[96];
            for (long max = Math.max(0L, j2 - 2048); max < j2; max++) {
                this.poses.position((((int) (max % 2048)) * 96) + 8);
                this.poses.get(bArr);
                zipOutputStream.write(bArr);
            }
            zipOutputStream.closeEntry();
            zipOutputStream.close();
            if (!createTempFile.renameTo(new File(file, "trace-" + this.start + ".zip"))) {
                throw new IOException("Trace 导出失败 " + createTempFile);
            }
        } catch (Throwable th) {
            try {
                zipOutputStream.close();
            } catch (Throwable th2) {
                th.addSuppressed(th2);
            }
            throw th;
        }
    }
}
