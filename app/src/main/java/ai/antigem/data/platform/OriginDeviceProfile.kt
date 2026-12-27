package ai.antigem.data.platform

import ai.antigem.BuildConfig
import android.os.Build

/**
 * Device facts from public Android APIs. OriginOS exposes no public version property, so the release target is
 * identified as a vivo/iQOO device on Android 17+ (ADR-003); feature rows still check their own intents.
 */
data class OriginDeviceProfile(
    val manufacturer: String,
    val brand: String,
    val sdkInt: Int,
    val debugBuild: Boolean,
) {
    val isVivoDevice: Boolean
        get() {
            val m = manufacturer.trim()
            val b = brand.trim()
            return m.equals("vivo", ignoreCase = true) || m.equals("iqoo", ignoreCase = true) ||
                b.equals("vivo", ignoreCase = true) || b.equals("iqoo", ignoreCase = true)
        }

    val isAndroid17OrNewer: Boolean get() = sdkInt >= 37

    /** vivo/iQOO on Android 17+: the OriginOS 7 release target. */
    val isOriginTarget: Boolean get() = isVivoDevice && isAndroid17OrNewer

    /** ADR-003: neutral fallback is allowed only in debug/test builds. */
    val isSupportedBuildTarget: Boolean get() = isOriginTarget || debugBuild

    companion object {
        fun detect(): OriginDeviceProfile = OriginDeviceProfile(
            manufacturer = Build.MANUFACTURER.orEmpty(),
            brand = Build.BRAND.orEmpty(),
            sdkInt = Build.VERSION.SDK_INT,
            debugBuild = BuildConfig.DEBUG,
        )
    }
}
