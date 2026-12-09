package app.nekoshelf.launcher.ui.home

import android.content.Context
import android.content.Intent
import android.os.BatteryManager
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import android.os.Looper
import org.robolectric.annotation.Config

/** Plugging the charger in changes the mascot at once, not at the next minute tick. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BatteryWatchTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    private fun battery(level: Int, plugged: Int) = Intent(Intent.ACTION_BATTERY_CHANGED)
        .putExtra(BatteryManager.EXTRA_LEVEL, level).putExtra(BatteryManager.EXTRA_SCALE, 100)
        .putExtra(BatteryManager.EXTRA_PLUGGED, plugged)

    @Test fun reportsEveryChangeUntilStopped() {
        val seen = mutableListOf<BatteryState>()
        val stop = watchBattery(context) { seen += it }
        context.sendBroadcast(battery(15, 0))
        context.sendBroadcast(battery(15, BatteryManager.BATTERY_PLUGGED_USB))
        shadowOf(Looper.getMainLooper()).idle()
        stop()
        context.sendBroadcast(battery(16, 0))
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(listOf(BatteryState(15, false), BatteryState(15, true)), seen.takeLast(2))
        assertEquals(BatteryState(15, true), seen.last())
    }
}
