package ai.antigem.debug;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.PixelCopy;
import android.view.View;
import android.view.Window;

import java.io.File;
import java.io.FileOutputStream;

import ai.antigem.MainActivity;

/** Debug-only: captures the current MainActivity window to files/<name>.png via PixelCopy. */
public class DebugScreenshotReceiver extends BroadcastReceiver {
    private static final String TAG = "DebugScreenshot";

    @Override
    public void onReceive(Context context, Intent intent) {
        MainActivity activity = MainActivity.Companion.getCurrentInstance();
        if (activity == null) {
            Log.w(TAG, "no MainActivity instance");
            return;
        }
        String rawName = intent.getStringExtra("name");
        final String name = (rawName == null || rawName.isEmpty() ? "screenshot" : rawName)
                .replaceAll("[^A-Za-z0-9_-]", "_") + ".png";
        final PendingResult pending = goAsync();
        final Context app = context.getApplicationContext();
        new Handler(Looper.getMainLooper()).post(() -> {
            Window window = activity.getWindow();
            if (window == null) {
                pending.finish();
                return;
            }
            View decor = window.getDecorView();
            int w = decor.getWidth();
            int h = decor.getHeight();
            if (!decor.isAttachedToWindow() || w <= 0 || h <= 0) {
                Log.w(TAG, "window not ready " + w + "x" + h);
                pending.finish();
                return;
            }
            Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            try {
                PixelCopy.request(window, bmp, result -> {
                    if (result != PixelCopy.SUCCESS) {
                        Log.w(TAG, "PixelCopy failed " + result);
                        bmp.recycle();
                        pending.finish();
                        return;
                    }
                    new Thread(() -> {
                        File out = new File(app.getFilesDir(), name);
                        try (FileOutputStream fos = new FileOutputStream(out)) {
                            bmp.compress(Bitmap.CompressFormat.PNG, 100, fos);
                            Log.i(TAG, "saved " + out.getAbsolutePath() + " " + w + "x" + h);
                        } catch (Exception e) {
                            Log.e(TAG, "write failed", e);
                        }
                        bmp.recycle();
                        pending.finish();
                    }, "screenshot-write").start();
                }, new Handler(Looper.getMainLooper()));
            } catch (RuntimeException e) {
                Log.w(TAG, "PixelCopy threw", e);
                bmp.recycle();
                pending.finish();
            }
        });
    }
}
