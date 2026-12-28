package ai.antigem.debug;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Debug-only UI for the R-15 engine-process spike. */
public class EngineProbeActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView status;
    private EngineProbeDb db;
    private Messenger engine;
    private boolean bound;
    private String lastStatus = "waiting";

    private final Messenger replyMessenger = new Messenger(new Handler(Looper.getMainLooper()) {
        @Override
        public void handleMessage(Message msg) {
            if (msg.what == EngineProbeService.MSG_STATUS && msg.getData() != null) {
                Bundle d = msg.getData();
                lastStatus = "enginePid=" + d.getInt("enginePid")
                        + " boot=" + d.getLong("bootCount")
                        + " ticks=" + d.getLong("ticks")
                        + " dbEvents=" + d.getLong("dbEvents")
                        + " startedAt=" + d.getLong("startedAt");
                refresh();
            }
        }
    });

    private final ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            engine = new Messenger(service);
            requestStatus();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            engine = null;
            lastStatus = "disconnected";
            refresh();
        }
    };

    private final Runnable refreshTicker = new Runnable() {
        @Override
        public void run() {
            requestStatus();
            refresh();
            handler.postDelayed(this, 1000L);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = new EngineProbeDb(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(48, 48, 48, 48);
        TextView title = new TextView(this);
        title.setText("Engine process probe");
        title.setTextSize(24f);
        status = new TextView(this);
        status.setTextSize(18f);
        status.setPadding(0, 32, 0, 0);
        root.addView(title);
        root.addView(status);
        setContentView(root);

        Intent intent = new Intent(this, EngineProbeService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
        bound = bindService(intent, connection, Context.BIND_AUTO_CREATE);
        handler.post(refreshTicker);
    }

    private void requestStatus() {
        Messenger target = engine;
        if (target == null) {
            refresh();
            return;
        }
        Message msg = Message.obtain(null, EngineProbeService.MSG_STATUS);
        msg.replyTo = replyMessenger;
        try {
            target.send(msg);
        } catch (RemoteException e) {
            engine = null;
            lastStatus = "dead";
        }
    }

    private void refresh() {
        long dbEvents = db == null ? -1L : db.countAll();
        status.setText("uiPid=" + android.os.Process.myPid()
                + " bound=" + bound
                + " dbEventsFromUi=" + dbEvents
                + "\n" + lastStatus);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(refreshTicker);
        if (bound) {
            try {
                unbindService(connection);
            } catch (IllegalArgumentException ignored) {
            }
            bound = false;
        }
        if (db != null) db.close();
        super.onDestroy();
    }
}
