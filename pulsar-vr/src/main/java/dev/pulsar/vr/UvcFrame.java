package dev.pulsar.vr;

import java.io.IOException;
/* loaded from: classes.dex */
final class UvcFrame {
    private final boolean bridge;
    int dropped;
    int used;
    final byte[] data = new byte[615680];
    private int fid = -1;

    /* JADX INFO: Access modifiers changed from: package-private */
    public UvcFrame(boolean z) {
        this.bridge = z;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean append(byte[] bArr, int i, int i2, int i3) throws IOException {
        int i4 = i3 & 1;
        boolean z = (this.fid < 0 || i4 == this.fid || this.used == 0) ? false : true;
        if (z) {
            if (this.bridge && this.used != this.data.length) {
                this.dropped++;
                this.used = 0;
            } else {
                throw new IOException("缺少帧结束标记 " + this.used);
            }
        }
        this.fid = i4;
        if ((this.used + i2) - i > this.data.length) {
            throw new IOException("帧过长 " + this.used + " + " + (i2 - i));
        }
        int i5 = i2 - i;
        System.arraycopy(bArr, i, this.data, this.used, i5);
        this.used += i5;
        return z;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void end() throws IOException {
        if (this.used != this.data.length) {
            throw new IOException("帧长 " + this.used);
        }
        this.used = 0;
    }
}
