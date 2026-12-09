package app.nekoshelf.launcher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.time.LocalDate

class MoodTest {
    private val today = LocalDate.of(2026, 12, 9)
    private val nowMs = 1_765_270_800_000L // any fixed instant
    private val hour = 3600L

    private fun input(
        hour: Int = 12,
        battery: Int? = 80,
        charging: Boolean = false,
        nowBook: Book? = null,
        streak: Int = 0,
        lastReadingDay: LocalDate? = today,
        allDays: Boolean = true,
    ) = MoodInput(hour, battery, charging, nowBook, nowMs, streak, lastReadingDay, today, allDays)

    private fun book(status: String?, openedSecondsAgo: Long?) = Book(
        file = File("/books/a.epub"), title = "A", authors = null, series = null, seriesIndex = null,
        percent = 1.0, status = status, lastOpened = openedSecondsAgo?.let { nowMs / 1000 - it }, addedAt = 0,
    )

    @Test fun lowBatteryWinsOverEverything() {
        val i = input(hour = 2, battery = 19, streak = 10, nowBook = book("complete", hour), lastReadingDay = today.minusDays(5))
        assertEquals(Mood.BATTERY, pickMood(i))
    }

    @Test fun chargingIsNotLowBattery() {
        assertEquals(Mood.NORMAL, pickMood(input(battery = 5, charging = true)))
    }

    @Test fun twentyPercentIsNotLow() {
        assertEquals(Mood.NORMAL, pickMood(input(battery = 20)))
    }

    @Test fun unknownBatteryIsNotLow() {
        assertEquals(Mood.NORMAL, pickMood(input(battery = null)))
    }

    @Test fun nightIsMidnightToFive() {
        assertEquals(Mood.NIGHT, pickMood(input(hour = 0)))
        assertEquals(Mood.NIGHT, pickMood(input(hour = 4)))
        assertEquals(Mood.NORMAL, pickMood(input(hour = 5)))
        assertEquals(Mood.NORMAL, pickMood(input(hour = 23)))
    }

    @Test fun nightWinsOverFinished() {
        assertEquals(Mood.NIGHT, pickMood(input(hour = 1, nowBook = book("complete", hour))))
    }

    @Test fun finishedWithinADay() {
        assertEquals(Mood.FINISHED, pickMood(input(nowBook = book("complete", 23 * hour))))
        assertEquals(Mood.NORMAL, pickMood(input(nowBook = book("complete", 25 * hour))))
        assertEquals(Mood.NORMAL, pickMood(input(nowBook = book("reading", hour))))
        assertEquals(Mood.NORMAL, pickMood(input(nowBook = book("complete", null))))
    }

    @Test fun finishedWinsOverMissingAndStreak() {
        val i = input(nowBook = book("complete", hour), streak = 5, lastReadingDay = today.minusDays(4))
        assertEquals(Mood.FINISHED, pickMood(i))
    }

    @Test fun missingAfterThreeDays() {
        assertEquals(Mood.MISSING, pickMood(input(lastReadingDay = today.minusDays(3))))
        assertEquals(Mood.NORMAL, pickMood(input(lastReadingDay = today.minusDays(2))))
        assertEquals(Mood.NORMAL, pickMood(input(lastReadingDay = null)))
    }

    @Test fun missingWinsOverStreak() {
        assertEquals(Mood.MISSING, pickMood(input(streak = 4, lastReadingDay = today.minusDays(3))))
    }

    @Test fun streakFromThreeDays() {
        assertEquals(Mood.STREAK, pickMood(input(streak = 3)))
        assertEquals(Mood.NORMAL, pickMood(input(streak = 2)))
    }

    @Test fun lastReadingDayIgnoresZeroSeconds() {
        val books = listOf(DayStat(today.minusDays(5), 10, 600), DayStat(today.minusDays(1), 3, 0))
        val manga = listOf(DayStat(today.minusDays(2), 0, 120), DayStat(today, 0, 0))
        assertEquals(today.minusDays(2), lastReadingDay(books, manga))
    }

    @Test fun lastReadingDayWithoutHistoryIsNull() {
        assertNull(lastReadingDay(emptyList(), listOf(DayStat(today, 0, 0))))
    }

    @Test fun withoutAllDaysNoMissingOrStreak() {
        // Manga days not loaded yet: a pause or a streak from books alone may be wrong.
        assertEquals(Mood.NORMAL, pickMood(input(lastReadingDay = today.minusDays(5), allDays = false)))
        assertEquals(Mood.NORMAL, pickMood(input(streak = 7, allDays = false)))
        assertEquals(Mood.NIGHT, pickMood(input(hour = 1, allDays = false)))
    }
}
