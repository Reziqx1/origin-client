package origin.clt.app

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ai.antigem.data.receiver.TermuxOpenReceiver as CoreOpenReceiver

/** Termux script target: `<package>/<package>.app.TermuxOpenReceiver`. */
class TermuxOpenReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent == null) return
        CoreOpenReceiver.handleOpen(context, intent)
    }
}
