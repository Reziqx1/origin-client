package ai.antigem.data.platform

import android.app.Activity
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Display

/**
 * Keeps the app's requested frame rate at the active display mode's refresh rate (144/120/90/60 Hz).
 * Compose renders on display vsync, so matching the display mode caps rendering at that screen's rate.
 */
class DisplayRefreshRate(private val activity: Activity) : DisplayManager.DisplayListener {
    private val displayManager = activity.getSystemService(DisplayManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private var started = false

    fun start() {
        if (started || displayManager == null) {
            Log.i("OriginFrameRate", "start skipped started=$started displayManager=${displayManager != null}")
            return
        }
        displayManager.registerDisplayListener(this, handler)
        started = true
        Log.i("OriginFrameRate", "listening on display=${currentDisplay()?.displayId}")
        apply()
    }

    fun stop() {
        if (!started) return
        displayManager?.unregisterDisplayListener(this)
        started = false
    }

    override fun onDisplayAdded(displayId: Int) = Unit
    override fun onDisplayRemoved(displayId: Int) = Unit

    override fun onDisplayChanged(displayId: Int) {
        if (displayId == currentDisplay()?.displayId) apply()
    }

    @Suppress("DEPRECATION")
    private fun currentDisplay(): Display? =
        activity.window?.decorView?.display
            ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) activity.display
            else activity.windowManager.defaultDisplay

    private fun apply() {
        val display = currentDisplay() ?: return
        val rate = (display.mode?.refreshRate ?: display.refreshRate)
            .takeIf { it > 0f && it.isFinite() } ?: return
        val attrs = activity.window.attributes
        if (attrs.preferredRefreshRate != rate) {
            attrs.preferredRefreshRate = rate
            activity.window.attributes = attrs
        }
        Log.i("OriginFrameRate", "matched rate=${"%.2f".format(rate)}Hz mode=${display.mode?.modeId} display=${display.displayId}")
    }
}
