package app.nekoshelf.launcher.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HoursMinutesTest {
    @Test fun hoursAndMinutes() = assertEquals("1 ч 12 мин", hoursMinutes(4320))
    @Test fun minutesOnly() = assertEquals("10 мин", hoursMinutes(600))
    @Test fun wholeHour() = assertEquals("1 ч", hoursMinutes(3600))
    @Test fun nothing() = assertEquals("0 мин", hoursMinutes(0))
    @Test fun secondsAreDropped() = assertEquals("1 мин", hoursMinutes(119))
}
