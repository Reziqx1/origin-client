package ai.antigem.data.platform

import android.app.Activity
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Display
import android.view.View

/**
 * Keeps the app's requested frame rate at the active display mode's refresh rate (144/120/90/60 Hz).
 * Compose renders on display vsync, so matching the display mode caps rendering at that screen's rate.
 */
class DisplayRefreshRate(private val activity: Activity) : DisplayManager.DisplayListener {
    private val displayManager = activity.getSystemService(DisplayManager::class.java)
    private val handler = Handler(Looper.getMainLooper())
    private var started = false
    private var attachListener: View.OnAttachStateChangeListener? = null

    fun start() {
        if (started || displayManager == null) return
        displayManager.registerDisplayListener(this, handler)
        started = true
        val decor = activity.window?.decorView
        if (decor != null) {
            if (decor.isAttachedToWindow) {
                apply()
            } else {
                val listener = object : View.OnAttachStateChangeListener {
                    override fun onViewAttachedToWindow(v: View) {
                        v.removeOnAttachStateChangeListener(this)
                        if (attachListener === this) attachListener = null
                        if (started) apply()
                    }
                    override fun onViewDetachedFromWindow(v: View) = Unit
                }
                attachListener = listener
                decor.addOnAttachStateChangeListener(listener)
            }
        }
    }

    fun stop() {
        if (!started) return
        attachListener?.let { activity.window?.decorView?.removeOnAttachStateChangeListener(it) }
        attachListener = null
        displayManager?.unregisterDisplayListener(this)
        started = false
    }

    override fun onDisplayAdded(displayId: Int) = Unit
    override fun onDisplayRemoved(displayId: Int) = Unit

    override fun onDisplayChanged(displayId: Int) {
        if (displayId == currentDisplay()?.displayId) apply()
    }

    /** The display the window is actually on; before the view is attached, View.display reports the primary. */
    @Suppress("DEPRECATION")
    private fun currentDisplay(): Display? {
        val decor = activity.window?.decorView
        if (decor != null && decor.isAttachedToWindow) return decor.display
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) activity.display
        else activity.windowManager.defaultDisplay
    }

    private fun apply() {
        val decor = activity.window?.decorView
        if (decor != null && !decor.isAttachedToWindow) return
        val display = currentDisplay() ?: return
        val rate = (display.mode?.refreshRate ?: display.refreshRate)
            .takeIf { it > 0f && it.isFinite() } ?: return
        val attrs = activity.window.attributes
        val changed = attrs.preferredRefreshRate != rate
        if (changed) {
            attrs.preferredRefreshRate = rate
            activity.window.attributes = attrs
        }
        Log.i(
            "OriginFrameRate",
            "matched rate=${"%.2f".format(rate)}Hz mode=${display.mode?.modeId} display=${display.displayId} changed=$changed"
        )
    }
}
