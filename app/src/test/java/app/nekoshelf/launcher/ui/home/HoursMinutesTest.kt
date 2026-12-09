package app.nekoshelf.launcher.ui.home

import android.content.res.Resources
import androidx.test.core.app.ApplicationProvider
import android.content.Context
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** The units come from strings.xml, not from the code. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class HoursMinutesTest {
    private val res: Resources = ApplicationProvider.getApplicationContext<Context>().resources

    @Test fun hoursAndMinutes() = assertEquals("1 ч 12 мин", hoursMinutes(4320, res))
    @Test fun minutesOnly() = assertEquals("10 мин", hoursMinutes(600, res))
    @Test fun wholeHour() = assertEquals("1 ч", hoursMinutes(3600, res))
    @Test fun nothing() = assertEquals("0 мин", hoursMinutes(0, res))
    @Test fun secondsAreDropped() = assertEquals("1 мин", hoursMinutes(119, res))
    @Test fun timeLeftIsApproximate() {
        assertEquals("~5 мин", formatLeft(60, res))
        assertEquals("~2 ч 40 мин", formatLeft(2 * 3600 + 38 * 60, res))
        assertEquals("~12 ч", formatLeft(12 * 3600 + 20 * 60, res))
    }
}
