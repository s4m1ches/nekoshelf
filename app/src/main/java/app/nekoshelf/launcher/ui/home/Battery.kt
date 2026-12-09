package app.nekoshelf.launcher.ui.home

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat

/** Charge in percent and whether the reader is on the charger. */
data class BatteryState(val percent: Int, val charging: Boolean)

/** The sticky battery broadcast, read without registering a receiver; null if unavailable. */
fun readBattery(context: Context): BatteryState? {
    val intent = try {
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    } catch (_: Exception) {
        null
    } ?: return null
    return batteryState(intent)
}

/**
 * Calls [onChange] with every battery broadcast (plugging the charger in, each percent) until
 * the returned function is called: the mascot reacts at once, not at the next minute tick.
 */
fun watchBattery(context: Context, onChange: (BatteryState) -> Unit): () -> Unit {
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, intent: Intent) {
            batteryState(intent)?.let(onChange)
        }
    }
    // A protected system broadcast: delivered whatever the export flag; EXPORTED keeps it so.
    ContextCompat.registerReceiver(context, receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_EXPORTED)
    return { runCatching { context.unregisterReceiver(receiver) } }
}

private fun batteryState(intent: Intent): BatteryState? {
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
    if (level < 0 || scale <= 0) return null
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)
    val charging = plugged != 0 || status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
    return BatteryState(level * 100 / scale, charging)
}
