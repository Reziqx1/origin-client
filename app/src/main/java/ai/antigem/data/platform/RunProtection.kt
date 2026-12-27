package ai.antigem.data.platform

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Public, checked navigation for OriginOS/Android 17 run protection. No hidden settings writes. */
object RunProtection {
    const val HIGH_BACKGROUND_POWER_ACTION = "com.iqoo.powersaving.battery.high.power.jump"
    private const val HIGH_BACKGROUND_POWER_PACKAGE = "com.iqoo.powersaving"
    private const val LOCAL_NETWORK_API = 37

    data class Status(
        val notificationsGranted: Boolean,
        val batteryUnrestricted: Boolean,
        val localNetworkApplicable: Boolean,
        val localNetworkGranted: Boolean,
    ) {
        val totalCount: Int get() = if (localNetworkApplicable) 3 else 2
        val readyCount: Int get() =
            (if (notificationsGranted) 1 else 0) +
                (if (batteryUnrestricted) 1 else 0) +
                (if (localNetworkApplicable && localNetworkGranted) 1 else 0)
    }

    fun status(context: Context): Status {
        val power = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val localApplicable = Build.VERSION.SDK_INT >= LOCAL_NETWORK_API
        val notificationGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
        val localGranted = !localApplicable || ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_LOCAL_NETWORK
        ) == PackageManager.PERMISSION_GRANTED
        return Status(
            notificationsGranted = notificationGranted,
            batteryUnrestricted = power?.isIgnoringBatteryOptimizations(context.packageName) == true,
            localNetworkApplicable = localApplicable,
            localNetworkGranted = localGranted,
        )
    }

    fun openNotificationSettings(context: Context): Boolean {
        return try {
            context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            true
        } catch (_: RuntimeException) {
            openAppDetails(context)
        }
    }

    fun openBatteryOptimization(context: Context): Boolean {
        val request = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (startResolved(context, request) { isSettingsPackage(it) }) return true
        val list = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startResolved(context, list) { isSettingsPackage(it) } || openAppDetails(context)
    }

    /** Exported OriginOS background-power page verified on iQOO I2221; falls back to app info if absent. */
    fun openHighBackgroundPower(context: Context): Boolean {
        val intent = Intent(HIGH_BACKGROUND_POWER_ACTION).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startResolved(context, intent) {
            it == HIGH_BACKGROUND_POWER_PACKAGE || it.startsWith("com.vivo.")
        } || openAppDetails(context)
    }

    /** No exported autostart entry exists on the verified build, so app info is the safe public entry. */
    fun openAutostart(context: Context): Boolean = openAppDetails(context)

    fun openAppDetails(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return startResolved(context, intent) { isSettingsPackage(it) }
    }

    private fun startResolved(context: Context, intent: Intent, allowedPackage: (String) -> Boolean): Boolean {
        return try {
            val resolved = intent.resolveActivity(context.packageManager) ?: return false
            if (!allowedPackage(resolved.packageName.orEmpty())) return false
            context.startActivity(intent)
            true
        } catch (_: RuntimeException) {
            false
        }
    }

    internal fun isSettingsPackage(packageName: String): Boolean =
        packageName == "com.android.settings" || packageName.startsWith("com.android.") ||
            packageName.startsWith("com.vivo.") || packageName.startsWith("com.iqoo.")
}
