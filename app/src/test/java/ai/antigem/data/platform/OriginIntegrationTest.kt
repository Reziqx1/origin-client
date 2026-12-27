package ai.antigem.data.platform

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OriginIntegrationTest {
    @Test fun vivoIqooAndroid17IsReleaseTarget() {
        val profile = OriginDeviceProfile("vivo", "iQOO", 37, debugBuild = false)
        assertTrue(profile.isVivoDevice)
        assertTrue(profile.isOriginTarget)
        assertTrue(profile.isSupportedBuildTarget)
    }

    @Test fun nonVivoReleaseIsNotSupportedButDebugFallbackIs() {
        val release = OriginDeviceProfile("Google", "google", 37, debugBuild = false)
        assertFalse(release.isOriginTarget)
        assertFalse(release.isSupportedBuildTarget)

        val debug = release.copy(debugBuild = true)
        assertTrue(debug.isSupportedBuildTarget)
    }

    @Test fun vivoBelowAndroid17IsNotOriginTarget() {
        val profile = OriginDeviceProfile("vivo", "vivo", 36, debugBuild = false)
        assertTrue(profile.isVivoDevice)
        assertFalse(profile.isOriginTarget)
        assertFalse(profile.isSupportedBuildTarget)
    }

    @Test fun settingsPackagesAreAllowlisted() {
        assertTrue(RunProtection.isSettingsPackage("com.android.settings"))
        assertTrue(RunProtection.isSettingsPackage("com.iqoo.powersaving"))
        assertTrue(RunProtection.isSettingsPackage("com.vivo.appfilter"))
        assertFalse(RunProtection.isSettingsPackage("com.example.settings"))
        assertFalse(RunProtection.isSettingsPackage("origin.dbg"))
    }

    @Test fun statusCountsOnlyApplicableChecks() {
        val android16 = RunProtection.Status(
            notificationsGranted = true,
            batteryUnrestricted = false,
            localNetworkApplicable = false,
            localNetworkGranted = true,
        )
        assertEquals(2, android16.totalCount)
        assertEquals(1, android16.readyCount)

        val android17 = android16.copy(localNetworkApplicable = true, localNetworkGranted = false)
        assertEquals(3, android17.totalCount)
        assertEquals(1, android17.readyCount)

        val ready = android17.copy(batteryUnrestricted = true, localNetworkGranted = true)
        assertEquals(3, ready.readyCount)
    }
}
