package dev.pulsar.vr;

import dev.pulsar.vr.Inputs;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
/* JADX INFO: Access modifiers changed from: package-private */
/* loaded from: classes.dex */
public final class StereoReplay {
    final byte[] config = new byte[10208];
    final ByteBuffer[] frames;
    final byte[] imu;

    /* JADX INFO: Access modifiers changed from: package-private */
    public StereoReplay(DataInputStream dataInputStream) throws IOException {
        if (dataInputStream.readInt() != 1347834423) {
            throw new IOException("需要 PVR7 双目回放文件");
        }
        dataInputStream.readFully(this.config);
        ByteBuffer order = ByteBuffer.wrap(this.config).order(ByteOrder.LITTLE_ENDIAN);
        if (this.config[2120] != 1 || this.config[2121] != 1 || order.getInt(1832) != 2 || order.getInt(8) != 2) {
            throw new IOException("需要已分发的双目 SLAM 模式 2 配置");
        }
        ArrayList arrayList = new ArrayList();
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[615680];
        Inputs.Stereo stereo = new Inputs.Stereo();
        long j = 0;
        while (true) {
            int read = dataInputStream.read();
            if (read != -1) {
                int readUnsignedByte = (read << 8) | dataInputStream.readUnsignedByte();
                if (readUnsignedByte == 0) {
                    throw new IOException("缺少 IMU");
                }
                for (int i = 0; i < readUnsignedByte; i++) {
                    dataInputStream.readFully(bArr, 0, 128);
                    byteArrayOutputStream.write(bArr, 0, 128);
                }
                dataInputStream.readFully(bArr);
                stereo.decode(bArr);
                if (stereo.flag != 0 || stereo.timeNs <= j || (j != 0 && stereo.timeNs - j > 10000000000L)) {
                    break;
                }
                j = stereo.timeNs;
                ByteBuffer order2 = ByteBuffer.allocateDirect(614416).order(ByteOrder.LITTLE_ENDIAN);
                order2.putLong(stereo.timeNs).putInt((byteArrayOutputStream.size() / 128) * 2).putInt(stereo.exposureUs);
                order2.put(stereo.left).put(stereo.right);
                arrayList.add(order2);
            } else if (arrayList.size() < 2) {
                throw new IOException("双目回放至少需要两帧");
            } else {
                this.imu = Replay.packets(0, new ByteArrayInputStream(byteArrayOutputStream.toByteArray()));
                this.frames = (ByteBuffer[]) arrayList.toArray(new ByteBuffer[0]);
                return;
            }
        }
        throw new IOException("需要时序正确的 A 帧，帧 " + (arrayList.size() + 1));
    }
}
