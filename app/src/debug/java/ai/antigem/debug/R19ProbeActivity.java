package ai.antigem.debug;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/** Debug-only R-19 probe: runs the packaged PIE executable from nativeLibraryDir inside the app process. */
public class R19ProbeActivity extends Activity {
    private static final String TAG = "R19Probe";
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        status = new TextView(this);
        status.setTextSize(16f);
        status.setPadding(32, 32, 32, 32);
        status.setGravity(Gravity.START);
        status.setText("R19 probe running...");
        setContentView(status);
        new Thread(this::runProbe, "r19-probe").start();
    }

    private void runProbe() {
        StringBuilder sb = new StringBuilder();
        File filesDir = getFilesDir();
        File exe = new File(getApplicationInfo().nativeLibraryDir, "libR19Probe.so");
        sb.append("nativeLibraryDir=").append(getApplicationInfo().nativeLibraryDir).append('\n');
        sb.append("exe=").append(exe.getAbsolutePath())
                .append(" exists=").append(exe.exists())
                .append(" canExecute=").append(exe.canExecute())
                .append(" len=").append(exe.length()).append('\n');

        File dataCopy = new File(filesDir, "r19_copy");
        copyFile(exe, dataCopy);
        dataCopy.setExecutable(true, true);
        sb.append("appDataCopy=").append(dataCopy.getAbsolutePath())
                .append(" exists=").append(dataCopy.exists())
                .append(" canExecute=").append(dataCopy.canExecute())
                .append(" len=").append(dataCopy.length()).append('\n');

        if (exe.exists()) {
            runCommand(sb, "NATIVE_LIB_EXEC",
                    exe.getAbsolutePath(),
                    new File(filesDir, "r19_fileio.txt").getAbsolutePath(),
                    dataCopy.getAbsolutePath());
        }
        if (dataCopy.exists()) {
            runCommand(sb, "APP_DATA_EXEC",
                    dataCopy.getAbsolutePath(), new File(filesDir, "r19_fileio2.txt").getAbsolutePath());
        }
        runCommand(sb, "SYSTEM_SH_EXEC", "/system/bin/sh", "-c", "echo SYSTEM_SH_OK; id -u");

        File loader = new File(getApplicationInfo().nativeLibraryDir, "libglibc_ld.so");
        sb.append("glibcLoader=").append(loader.getAbsolutePath())
                .append(" exists=").append(loader.exists())
                .append(" canExecute=").append(loader.canExecute()).append('\n');
        if (loader.exists()) {
            runCommand(sb, "GLIBC_LOADER_VERSION", loader.getAbsolutePath(), "--version");
            File glibcLib = new File(filesDir, "glibc/lib");
            File glibcTarget = new File(glibcLib, "libc.so.6");
            if (glibcTarget.exists()) {
                runCommand(sb, "GLIBC_APP_DATA_TARGET", loader.getAbsolutePath(),
                        "--library-path", glibcLib.getAbsolutePath(), glibcTarget.getAbsolutePath());
            } else {
                sb.append("GLIBC_APP_DATA_TARGET=missing ").append(glibcTarget.getAbsolutePath()).append('\n');
            }
        }

        String result = sb.toString();
        try (FileOutputStream out = new FileOutputStream(new File(filesDir, "r19_probe_result.txt"))) {
            out.write(result.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            Log.w(TAG, "write result failed", e);
        }
        Log.i(TAG, "result:\n" + result);
        status.post(() -> status.setText(result));
    }

    private void runCommand(StringBuilder sb, String label, String... command) {
        sb.append("--- ").append(label).append(" ---\n");
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            StringBuilder out = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) out.append(line).append('\n');
            }
            int code = process.waitFor();
            sb.append("exit=").append(code).append('\n').append(out);
        } catch (Exception e) {
            sb.append("error=").append(e).append('\n');
        }
    }

    private static void copyFile(File source, File target) {
        if (!source.exists()) return;
        try (FileInputStream in = new FileInputStream(source);
             FileOutputStream out = new FileOutputStream(target)) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) > 0) out.write(buffer, 0, read);
        } catch (Exception e) {
            Log.w(TAG, "copy failed", e);
        }
    }
}
