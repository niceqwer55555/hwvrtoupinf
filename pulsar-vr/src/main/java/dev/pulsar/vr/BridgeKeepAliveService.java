package dev.pulsar.vr;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
/* loaded from: classes.dex */
public final class BridgeKeepAliveService extends Service {
    private static final String CH_ID = "pulsar_6dof_bridge";

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void start(Context context) {
        context.getApplicationContext().startForegroundService(new Intent(context.getApplicationContext(), BridgeKeepAliveService.class));
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public static void stop(Context context) {
        try {
            context.getApplicationContext().stopService(new Intent(context.getApplicationContext(), BridgeKeepAliveService.class));
        } catch (RuntimeException e) {
            Log.e("Pulsar", "停止联动服务失败", e);
        }
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
        if (notificationManager != null) {
            notificationManager.createNotificationChannel(new NotificationChannel(CH_ID, "PULSAR 6DoF 联动服务", 2));
        }
        Notification build = new Notification.Builder(this, CH_ID).setContentTitle("PULSAR 6DoF 追踪运行中").setContentText("正在向 PULSAR-Home 推送头显与双手柄 6DoF 位姿").setSmallIcon(17301561).build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(2001, build, 1073741824);
        } else {
            startForeground(2001, build);
        }
        return 2;
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        return null;
    }
}
