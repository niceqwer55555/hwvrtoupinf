package dev.pulsar.vr;

import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbInterface;
import android.hardware.usb.UsbManager;
import android.hardware.usb.UsbRequest;
import android.util.Base64;
import android.util.Log;
import dev.pulsar.vr.Inputs;
import java.io.Closeable;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class KitStream {
    /* JADX INFO: Access modifiers changed from: package-private */
    public static native int blobs(byte[] bArr, long j, int i, float[] fArr);

    KitStream() {
    }

    private static int bright(byte[] bArr) {
        int i = 0;
        for (byte b : bArr) {
            if ((b & 255) > 180) {
                i++;
            }
        }
        return i;
    }

    static void control(UsbDeviceConnection usbDeviceConnection, int i, int i2, byte[] bArr) throws IOException {
        int controlTransfer = usbDeviceConnection.controlTransfer(i == 1 ? 33 : 161, i, i2 << 8, 1, bArr, bArr.length, 1500);
        if (controlTransfer != bArr.length) {
            throw new IOException("UVC request=" + i + " selector=" + i2 + " rc=" + controlTransfer);
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    /* JADX WARN: Code restructure failed: missing block: B:119:0x02c1, code lost:
        throw new java.io.IOException("UVC 头异常 " + r3 + " flags=" + r5);
     */
    /* JADX WARN: Code restructure failed: missing block: B:173:0x03fd, code lost:
        r8 = 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:175:0x0400, code lost:
        if (r8 >= 8) goto L231;
     */
    /* JADX WARN: Code restructure failed: missing block: B:176:0x0402, code lost:
        r2 = r20[r8];
     */
    /* JADX WARN: Code restructure failed: missing block: B:177:0x0404, code lost:
        if (r2 == null) goto L230;
     */
    /* JADX WARN: Code restructure failed: missing block: B:178:0x0406, code lost:
        r2.cancel();
        r2.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:179:0x040c, code lost:
        r8 = r8 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:180:0x040f, code lost:
        if (r1 == null) goto L234;
     */
    /* JADX WARN: Code restructure failed: missing block: B:181:0x0411, code lost:
        r34.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:182:0x0414, code lost:
        r23.join();
     */
    /* JADX WARN: Code restructure failed: missing block: B:183:0x0417, code lost:
        if (r1 == null) goto L237;
     */
    /* JADX WARN: Code restructure failed: missing block: B:184:0x0419, code lost:
        r1.result.get();
     */
    /* JADX WARN: Code restructure failed: missing block: B:185:0x041e, code lost:
        if (r1 == null) goto L254;
     */
    /* JADX WARN: Code restructure failed: missing block: B:186:0x0420, code lost:
        r2 = new java.lang.StringBuilder();
     */
    /* JADX WARN: Code restructure failed: missing block: B:187:0x0427, code lost:
        if (r1.calibrated == false) goto L253;
     */
    /* JADX WARN: Code restructure failed: missing block: B:188:0x0429, code lost:
        r3 = "本机头显标定 ";
     */
    /* JADX WARN: Code restructure failed: missing block: B:189:0x042c, code lost:
        r3 = "样例标定 A 帧实验 ";
     */
    /* JADX WARN: Code restructure failed: missing block: B:190:0x042e, code lost:
        r1 = r2.append(r3).append(r1.result.get()).append(r18);
     */
    /* JADX WARN: Code restructure failed: missing block: B:191:0x0448, code lost:
        if (r26.isDone() == false) goto L252;
     */
    /* JADX WARN: Code restructure failed: missing block: B:192:0x044a, code lost:
        r2 = (java.lang.String) r26.get();
     */
    /* JADX WARN: Code restructure failed: missing block: B:193:0x0451, code lost:
        r2 = "未启动 HID";
     */
    /* JADX WARN: Code restructure failed: missing block: B:194:0x0453, code lost:
        r1 = r1.append(r2);
     */
    /* JADX WARN: Code restructure failed: missing block: B:195:0x0457, code lost:
        if (r37 == false) goto L251;
     */
    /* JADX WARN: Code restructure failed: missing block: B:196:0x0459, code lost:
        r0 = " UVC dropped=" + r0.dropped;
     */
    /* JADX WARN: Code restructure failed: missing block: B:197:0x046f, code lost:
        r0 = "";
     */
    /* JADX WARN: Code restructure failed: missing block: B:198:0x0471, code lost:
        r0 = r1.append(r0).toString();
     */
    /* JADX WARN: Code restructure failed: missing block: B:199:0x0479, code lost:
        r17.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:200:0x047c, code lost:
        r25.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:201:0x047f, code lost:
        return r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:202:0x0480, code lost:
        r2 = r18;
     */
    /* JADX WARN: Code restructure failed: missing block: B:203:0x0482, code lost:
        if (r35 == false) goto L293;
     */
    /* JADX WARN: Code restructure failed: missing block: B:204:0x0484, code lost:
        r0 = (java.lang.String) r26.get();
     */
    /* JADX WARN: Code restructure failed: missing block: B:205:0x048a, code lost:
        if (r21 == null) goto L291;
     */
    /* JADX WARN: Code restructure failed: missing block: B:206:0x048c, code lost:
        r12.decode(r21);
        r1 = new byte[307200];
        r3 = new int[]{160, 320, 480};
        r8 = 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:208:0x04a2, code lost:
        if (r8 >= 3) goto L276;
     */
    /* JADX WARN: Code restructure failed: missing block: B:209:0x04a4, code lost:
        r4 = r3[r8];
        r6 = -4;
     */
    /* JADX WARN: Code restructure failed: missing block: B:210:0x04a8, code lost:
        r7 = 4;
     */
    /* JADX WARN: Code restructure failed: missing block: B:211:0x04a9, code lost:
        if (r6 > 4) goto L274;
     */
    /* JADX WARN: Code restructure failed: missing block: B:212:0x04ab, code lost:
        r9 = -4;
     */
    /* JADX WARN: Code restructure failed: missing block: B:213:0x04ac, code lost:
        if (r9 > r7) goto L272;
     */
    /* JADX WARN: Code restructure failed: missing block: B:215:0x04b5, code lost:
        if (((r9 * r9) + (r6 * r6)) > 16) goto L271;
     */
    /* JADX WARN: Code restructure failed: missing block: B:216:0x04b7, code lost:
        r1[(((r6 + 240) * 640) + r4) + r9] = -1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:217:0x04c0, code lost:
        r9 = r9 + 1;
        r7 = 4;
     */
    /* JADX WARN: Code restructure failed: missing block: B:218:0x04c4, code lost:
        r6 = r6 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:219:0x04c7, code lost:
        r8 = r8 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:220:0x04ca, code lost:
        r1 = blobs(r1, 0, -1, null);
     */
    /* JADX WARN: Code restructure failed: missing block: B:221:0x04d3, code lost:
        if (r1 != 3) goto L289;
     */
    /* JADX WARN: Code restructure failed: missing block: B:222:0x04d5, code lost:
        r1 = blobs(r12.left, r12.timeNs, 0, null);
        r3 = blobs(r12.right, r12.timeNs, 1, null);
     */
    /* JADX WARN: Code restructure failed: missing block: B:224:0x04e9, code lost:
        if (r1 < 0) goto L287;
     */
    /* JADX WARN: Code restructure failed: missing block: B:225:0x04eb, code lost:
        if (r3 < 0) goto L287;
     */
    /* JADX WARN: Code restructure failed: missing block: B:226:0x04ed, code lost:
        r0 = "B frame " + r12.timeNs + " control=3/3 FindBlob L/R=" + r1 + "/" + r3 + " pixels>180=" + bright(r12.left) + "/" + bright(r12.right) + r2 + r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:227:0x053a, code lost:
        r17.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:228:0x053d, code lost:
        r25.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:229:0x0540, code lost:
        return r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:231:0x0561, code lost:
        throw new java.io.IOException("FindBlob " + r1 + "/" + r3);
     */
    /* JADX WARN: Code restructure failed: missing block: B:233:0x0580, code lost:
        throw new java.io.IOException("FindBlob 合成对照 " + r1 + "/3");
     */
    /* JADX WARN: Code restructure failed: missing block: B:235:0x0588, code lost:
        throw new java.io.IOException("未收到双目 B 帧");
     */
    /* JADX WARN: Code restructure failed: missing block: B:236:0x0589, code lost:
        r0 = "USB 零长度包 " + r10 + " 双目帧 " + r11 + "  " + ((java.lang.String) r26.get());
     */
    /* JADX WARN: Code restructure failed: missing block: B:237:0x05b6, code lost:
        r17.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:238:0x05b9, code lost:
        r25.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:239:0x05bc, code lost:
        return r0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:68:0x0186, code lost:
        if (r8.isDone() != false) goto L90;
     */
    /* JADX WARN: Code restructure failed: missing block: B:71:0x01a7, code lost:
        throw new java.io.IOException("HID 提前结束 " + ((java.lang.String) r8.get()));
     */
    /* JADX WARN: Removed duplicated region for block: B:307:0x03cd A[SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:74:0x01b0  */
    /* JADX WARN: Removed duplicated region for block: B:75:0x01bc A[Catch: all -> 0x05bd, TryCatch #8 {all -> 0x05bd, blocks: (B:59:0x0168, B:67:0x0182, B:70:0x0189, B:71:0x01a7, B:72:0x01a8, B:78:0x01c4, B:80:0x01d2, B:75:0x01bc, B:64:0x0178), top: B:293:0x0168 }] */
    /* JADX WARN: Removed duplicated region for block: B:78:0x01c4 A[Catch: all -> 0x05bd, TryCatch #8 {all -> 0x05bd, blocks: (B:59:0x0168, B:67:0x0182, B:70:0x0189, B:71:0x01a7, B:72:0x01a8, B:78:0x01c4, B:80:0x01d2, B:75:0x01bc, B:64:0x0178), top: B:293:0x0168 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static String run(final UsbManager usbManager, final Capture capture, Trace trace, Live live, boolean z, HandRun handRun, boolean z2) throws Exception {
        Closeable closeable;
        Throwable th = null;
        String str = null;
        UsbRequest[] usbRequestArr;
        Thread thread;
        Live live2;
        UsbDeviceConnection usbDeviceConnection;
        FutureTask futureTask;
        Live live3;
        long nanoTime;
        long j;
        long j2 = 0;
        int i;
        int i2;
        int i3;
        Trace trace2 = trace;
        Live live4 = live;
        UsbDevice usbDevice = capture.device;
        final UsbInterface usbInterface = usbDevice.getInterface(1);
        UsbEndpoint endpoint = usbInterface.getEndpoint(0);
        if (usbDevice.getVendorId() != 4817 || usbDevice.getProductId() != 14857 || usbInterface.getId() != 1 || usbInterface.getInterfaceClass() != 14 || usbInterface.getInterfaceSubclass() != 2 || endpoint.getAddress() != 129 || endpoint.getType() != 2) {
            throw new IOException("UVC 接口不匹配");
        }
        UsbDeviceConnection openDevice = usbManager.openDevice(usbDevice);
        if (openDevice == null) {
            throw new IOException("打开套件失败");
        }
        try {
            try {
                if (!openDevice.claimInterface(usbInterface, true)) {
                    throw new IOException("接管视频接口失败");
                }
                final UsbDeviceConnection openDeviceF = openDevice;
                Closeable closeable2 = new Closeable() { // from class: dev.pulsar.vr.KitStream$$ExternalSyntheticLambda0
                    @Override // java.io.Closeable, java.lang.AutoCloseable
                    public final void close() {
                        try {
                            KitStream.lambda$run$0(openDeviceF, usbInterface);
                        } catch (IOException e) {
                        }
                    }
                };
                try {
                    byte[] bArr = new byte[34];
                    ByteBuffer order = ByteBuffer.wrap(bArr).order(ByteOrder.LITTLE_ENDIAN);
                    order.putShort((short) 1).put((byte) 1).put((byte) 1).putInt(222222);
                    control(openDevice, 1, 1, bArr);
                    control(openDevice, 129, 1, bArr);
                    int i4 = order.getInt(22);
                    Log.i("Pulsar", "UVC probe " + Base64.encodeToString(bArr, 2));
                    try {
                        if (bArr[2] == 1 && bArr[3] == 1 && order.getInt(4) == 222222 && order.getInt(18) == 615680 && i4 >= 2 && i4 <= 615935) {
                            control(openDevice, 1, 2, bArr);
                            final Trace trace2F = trace2;
                            FutureTask futureTask2 = new FutureTask(new Callable() { // from class: dev.pulsar.vr.KitStream$$ExternalSyntheticLambda1
                                @Override // java.util.concurrent.Callable
                                public final Object call() throws Exception {
                                    return KitStream.lambda$run$1(live, capture, usbManager, trace2F);
                                }
                            });
                            Thread thread2 = new Thread(futureTask2, "KitHID");
                            UsbRequest[] usbRequestArr2 = new UsbRequest[8];
                            UvcFrame uvcFrame = new UvcFrame(z2);
                            byte[] bArr2 = new byte[i4];
                            byte[] bArr3 = uvcFrame.data;
                            closeable = closeable2;
                            try {
                                Inputs.Stereo stereo = new Inputs.Stereo();
                                if (live4 != null) {
                                    try {
                                        str = " ";
                                        new Thread(live4.result, "KitSLAM").start();
                                    } catch (Throwable th2) {
                                        th = th2;
                                        closeable.close();
                                        throw th;
                                    }
                                } else {
                                    str = " ";
                                }
                                for (int i5 = 0; i5 < 8; i5++) {
                                    try {
                                        UsbRequest usbRequest = new UsbRequest();
                                        usbRequestArr2[i5] = usbRequest;
                                        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(i4);
                                        usbRequest.setClientData(allocateDirect);
                                        if (!usbRequest.initialize(openDevice, endpoint) || !usbRequest.queue(allocateDirect)) {
                                            throw new IOException("UVC queue " + i5);
                                        }
                                    } catch (Throwable th3) {
                                        th = th3;
                                        thread = thread2;
                                        live3 = live4;
                                        usbRequestArr = usbRequestArr2;
                                    }
                                }
                                long nanoTime2 = System.nanoTime();
                                usbRequestArr = usbRequestArr2;
                                int i6 = 0;
                                int i7 = 0;
                                boolean z3 = false;
                                int i8 = 0;
                                int i9 = 0;
                                byte[] bArr4 = null;
                                int i10 = 0;
                                while (true) {
                                    thread = thread2;
                                    if (live4 == null) {
                                        try {
                                            if (futureTask2.isDone() && i7 >= 10) {
                                                live2 = live4;
                                                usbDeviceConnection = openDevice;
                                                futureTask = futureTask2;
                                                break;
                                            }
                                            nanoTime = System.nanoTime() - nanoTime2;
                                            if (live4 != null) {
                                                long j3 = nanoTime2;
                                                j2 = 3000000000L;
                                                j = j3;
                                            } else {
                                                j = nanoTime2;
                                                j2 = live4.deadlineNs;
                                            }
                                            if (nanoTime <= j2) {
                                                throw new IOException("UVC 超时 frames=" + i7 + " bytes=" + uvcFrame.used);
                                            }
                                            int min = Math.min(i4, i4 - i8);
                                            UsbRequest requestWait = openDevice.requestWait(1000L);
                                            if (requestWait == null) {
                                                throw new IOException("UVC requestWait");
                                            }
                                            ByteBuffer byteBuffer = (ByteBuffer) requestWait.getClientData();
                                            UsbDeviceConnection usbDeviceConnection2 = openDevice;
                                            try {
                                                int position = byteBuffer.position();
                                                byteBuffer.flip();
                                                FutureTask futureTask3 = futureTask2;
                                                byteBuffer.get(bArr2, 0, position);
                                                byteBuffer.clear();
                                                if (!requestWait.queue(byteBuffer)) {
                                                    throw new IOException("UVC requeue");
                                                }
                                                if (trace2 != null) {
                                                    try {
                                                        trace2.usb.next(System.nanoTime()).putInt(position).putInt(uvcFrame.used).putInt(position >= 2 ? bArr2[1] & 255 : -1);
                                                    } catch (Throwable th4) {
                                                        th = th4;
                                                        live3 = live;
                                                    }
                                                }
                                                if (!z3) {
                                                    int i11 = i10 + 1;
                                                    if (position >= 12 && bArr2[0] == 12) {
                                                        if ((bArr2[1] & 255) == 14 || (bArr2[1] & 255) == 15) {
                                                            Log.i("Pulsar", "UVC 首个帧尾，启动包数 " + i11);
                                                            trace2 = trace;
                                                            live4 = live;
                                                            i10 = i11;
                                                            thread2 = thread;
                                                            openDevice = usbDeviceConnection2;
                                                            futureTask2 = futureTask3;
                                                            nanoTime2 = j;
                                                            z3 = true;
                                                        }
                                                    }
                                                    trace2 = trace;
                                                    live4 = live;
                                                    i10 = i11;
                                                    thread2 = thread;
                                                    openDevice = usbDeviceConnection2;
                                                    futureTask2 = futureTask3;
                                                    nanoTime2 = j;
                                                } else if (position == 0 && i8 == 0) {
                                                    i6++;
                                                    trace2 = trace;
                                                    live4 = live;
                                                    thread2 = thread;
                                                    openDevice = usbDeviceConnection2;
                                                    futureTask2 = futureTask3;
                                                    nanoTime2 = j;
                                                } else {
                                                    if (i8 == 0) {
                                                        if (position >= 2) {
                                                            i2 = bArr2[0] & 255;
                                                            i = bArr2[1] & 255;
                                                            if (i2 < 2 || i2 > position || (i & 64) != 0) {
                                                                break;
                                                            }
                                                        } else {
                                                            throw new IOException("UVC 头过短 " + position);
                                                        }
                                                    } else {
                                                        i = i9;
                                                        i2 = 0;
                                                    }
                                                    int i12 = uvcFrame.used;
                                                    if (uvcFrame.append(bArr2, i2, position, i)) {
                                                        Log.w("Pulsar", "UVC 残帧 bytes=" + i12 + " nextFID=" + (i & 1) + " dropped=" + uvcFrame.dropped);
                                                    }
                                                    int i13 = i8 + position;
                                                    if (position >= min && i13 != i4) {
                                                        live3 = live;
                                                        i8 = i13;
                                                        i3 = i;
                                                        trace2 = trace;
                                                        live4 = live3;
                                                        i9 = i3;
                                                        thread2 = thread;
                                                        openDevice = usbDeviceConnection2;
                                                        futureTask2 = futureTask3;
                                                        nanoTime2 = j;
                                                    }
                                                    if ((i & 2) != 0) {
                                                        uvcFrame.end();
                                                        stereo.decode(bArr3);
                                                        i7++;
                                                        if (i7 == 10) {
                                                            thread.start();
                                                        }
                                                        live3 = live;
                                                        if (live3 != null) {
                                                            try {
                                                                live3.image(stereo);
                                                            } catch (Throwable th5) {
                                                                th = th5;
                                                            }
                                                        }
                                                        if (handRun != null && stereo.flag == 1 && i7 > 10) {
                                                            handRun.submit(stereo);
                                                        }
                                                        if (z && stereo.flag == 1 && i7 > 10) {
                                                            byte[] bArr5 = bArr4 == null ? new byte[615680] : bArr4;
                                                            System.arraycopy(bArr3, 0, bArr5, 0, bArr3.length);
                                                            bArr4 = bArr5;
                                                        }
                                                        if (trace != null) {
                                                            i3 = i;
                                                            trace.frames.next(System.nanoTime()).putLong(stereo.timeNs).putInt(stereo.rawIndex).putInt(stereo.flag).putInt(stereo.exposureUs).putInt(bArr3.length).putInt(i6);
                                                        } else {
                                                            i3 = i;
                                                        }
                                                        i8 = 0;
                                                    } else {
                                                        live3 = live;
                                                        i3 = i;
                                                        i8 = 0;
                                                    }
                                                    trace2 = trace;
                                                    live4 = live3;
                                                    i9 = i3;
                                                    thread2 = thread;
                                                    openDevice = usbDeviceConnection2;
                                                    futureTask2 = futureTask3;
                                                    nanoTime2 = j;
                                                }
                                            } catch (Throwable th6) {
                                                th = th6;
                                                live3 = live4;
                                            }
                                        } catch (Throwable th7) {
                                            th = th7;
                                            live3 = live4;
                                        }
                                    } else {
                                        if (live4.result.isDone()) {
                                            live2 = live4;
                                            usbDeviceConnection = openDevice;
                                            futureTask = futureTask2;
                                            break;
                                        }
                                        nanoTime = System.nanoTime() - nanoTime2;
                                        if (live4 != null) {
                                        }
                                        if (nanoTime <= j2) {
                                        }
                                    }
                                    live3 = live4;
                                    for (int i14 = 0; i14 < 8; i14++) {
                                        UsbRequest usbRequest2 = usbRequestArr[i14];
                                        if (usbRequest2 != null) {
                                            usbRequest2.cancel();
                                            usbRequest2.close();
                                        }
                                    }
                                    if (live3 != null) {
                                        live.close();
                                    }
                                    thread.join();
                                    if (live3 != null) {
                                        live3.result.get();
                                    }
                                    throw th;
                                }
                            } catch (Throwable th8) {
                                th = th8;
                                th = th;
                                closeable.close();
                                throw th;
                            }
                        }
                        throw new IOException("UVC 格式不符 " + order.getInt(4) + " " + order.getInt(18) + " " + i4);
                    } catch (Throwable th9) {
                        th = th9;
                    }
                } catch (Throwable th10) {
                    th = th10;
                    closeable = closeable2;
                }
            } catch (Throwable th11) {
                th = th11;
                openDevice.close();
                throw th;
            }
        } catch (Throwable th12) {
            th = th12;
        }
        return str == null ? "套件流结束" : str;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ void lambda$run$0(UsbDeviceConnection usbDeviceConnection, UsbInterface usbInterface) throws IOException {
        if (!usbDeviceConnection.releaseInterface(usbInterface)) {
            throw new IOException("释放视频接口失败");
        }
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static /* synthetic */ String lambda$run$1(Live live, Capture capture, UsbManager usbManager, Trace trace) throws Exception {
        if (live == null) {
            return capture.measure(usbManager, trace);
        }
        capture.collect(usbManager, false, trace, live);
        return "HID 完成";
    }
}
