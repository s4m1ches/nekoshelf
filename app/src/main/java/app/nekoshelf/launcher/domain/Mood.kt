package app.nekoshelf.launcher.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** The mascot's pose and line on the home and stats screens. */
enum class Mood { NORMAL, STREAK, NIGHT, BATTERY, FINISHED, MISSING }

/**
 * What the mascot reacts to. [hour] is the local hour 0..23; [batteryPercent] null when unknown;
 * [nowBook] the «Сейчас читаю» book ([Book.lastOpened] in epoch seconds); [streak] days in a row
 * with reading up to today; [lastReadingDay] the last day with any reading time.
 */
data class MoodInput(
    val hour: Int,
    val batteryPercent: Int?,
    val charging: Boolean,
    val nowBook: Book?,
    val nowMs: Long,
    val streak: Int,
    val lastReadingDay: LocalDate?,
    val today: LocalDate,
    /** Both books' and manga's days are known; without them a pause or streak may be wrong. */
    val allDays: Boolean = true,
)

private const val LOW_BATTERY = 20
private const val NIGHT_END_HOUR = 5
private const val FINISHED_WITHIN_S = 24L * 60 * 60
private const val MISSING_DAYS = 3L
private const val STREAK_DAYS = 3

/** The first that applies: low battery, night, a book just finished, a long pause, a streak; else normal. */
fun pickMood(i: MoodInput): Mood {
    val battery = i.batteryPercent
    return when {
        battery != null && battery < LOW_BATTERY && !i.charging -> Mood.BATTERY
        i.hour in 0 until NIGHT_END_HOUR -> Mood.NIGHT
        finishedRecently(i) -> Mood.FINISHED
        i.allDays && i.lastReadingDay != null && ChronoUnit.DAYS.between(i.lastReadingDay, i.today) >= MISSING_DAYS -> Mood.MISSING
        i.allDays && i.streak >= STREAK_DAYS -> Mood.STREAK
        else -> Mood.NORMAL
    }
}

private fun finishedRecently(i: MoodInput): Boolean {
    val b = i.nowBook ?: return false
    val opened = b.lastOpened ?: return false
    return b.status == "complete" && i.nowMs / 1000 - opened <= FINISHED_WITHIN_S
}

/** The latest day with reading time in [books] or [manga]; null without any. */
fun lastReadingDay(books: List<DayStat>, manga: List<DayStat>): LocalDate? =
    (books.asSequence() + manga.asSequence()).filter { it.seconds > 0 }.maxOfOrNull { it.day }
