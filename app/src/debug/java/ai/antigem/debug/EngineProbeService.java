package ai.antigem.debug;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.PowerManager;
import android.os.RemoteException;
import android.util.Log;

/** Debug-only R-15 spike: foreground service that must survive UI-process death in its own :engine process. */
public class EngineProbeService extends Service {
    private static final String TAG = "EngineProbe";
    private static final String CHANNEL = "engine_probe_channel";
    private static final int NOTIFICATION_ID = 1338;
    private static final long TICK_MS = 2000L;
    static final int MSG_STATUS = 1;

    private final Handler statusHandler = new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what != MSG_STATUS || msg.replyTo == null) return;
            Bundle data = new Bundle();
            data.putInt("enginePid", android.os.Process.myPid());
            data.putLong("bootCount", bootCount);
            data.putLong("ticks", ticks);
            data.putLong("dbEvents", db.countAll());
            data.putLong("startedAt", startedAt);
            Message reply = Message.obtain(null, MSG_STATUS);
            reply.setData(data);
            try {
                msg.replyTo.send(reply);
            } catch (RemoteException ignored) {
            }
        }
    };
    private final Messenger statusMessenger = new Messenger(statusHandler);
    private final Handler handler = new Handler(Looper.getMainLooper());
    private EngineProbeDb db;
    private PowerManager.WakeLock wakeLock;
    private long bootCount;
    private long ticks;
    private long startedAt;

    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            ticks++;
            db.record("TICK");
            handler.postDelayed(this, TICK_MS);
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        db = new EngineProbeDb(this);
        db.record("BOOT_START");
        bootCount = db.count("BOOT_START");
        startedAt = System.currentTimeMillis();
        db.record("CREATE");

        NotificationManager nm = getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL, "Engine probe", NotificationManager.IMPORTANCE_LOW);
            channel.setShowBadge(false);
            nm.createNotificationChannel(channel);
        }
        Notification.Builder builder = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? new Notification.Builder(this, CHANNEL)
                : new Notification.Builder(this);
        Notification notification = builder
                .setSmallIcon(ai.antigem.R.drawable.ic_notif_antigem)
                .setContentTitle("Engine probe running")
                .setContentText("boot " + bootCount + " · pid " + android.os.Process.myPid())
                .setOngoing(true)
                .build();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }

        PowerManager pm = getSystemService(PowerManager.class);
        if (pm != null) {
            wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "OriginEngineProbe");
            wakeLock.acquire(60 * 60 * 1000L);
        }
        handler.postDelayed(ticker, TICK_MS);
        Log.i(TAG, "service created pid=" + android.os.Process.myPid() + " boot=" + bootCount);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        db.record("START_COMMAND");
        return START_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent rootIntent) {
        db.record("TASK_REMOVED");
        Log.i(TAG, "task removed; staying alive");
        super.onTaskRemoved(rootIntent);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(ticker);
        if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
        if (db != null) {
            db.record("DESTROY");
            db.close();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        db.record("BIND");
        return statusMessenger.getBinder();
    }

    @Override
    public boolean onUnbind(Intent intent) {
        db.record("UNBIND");
        return false;
    }
}
