package dev.caraalink.input

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.KeyEvent

/**
 * Receives `ACTION_MEDIA_BUTTON` broadcasts from Bluetooth AVRCP steering-wheel
 * controls and forwards them through [SteeringKeyRouter].
 */
class SteeringMediaButtonReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Intent.ACTION_MEDIA_BUTTON) return
        val event: KeyEvent? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT)
        }
        if (event == null) return
        SteeringKeyRouter.handleKeyEvent(context, event, "BT_RECEIVER")
    }
}
