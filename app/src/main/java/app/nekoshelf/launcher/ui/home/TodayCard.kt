package app.nekoshelf.launcher.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nekoshelf.launcher.R
import app.nekoshelf.launcher.data.HomeData
import java.time.DayOfWeek
import java.time.temporal.TemporalAdjusters

private val BAR_MAX = 46.dp
private val BAR_W = 11.dp
/** The week's seven bars and their gaps: fixed, so a long text line cannot squeeze them. */
private val WEEK_W = 112.dp

/**
 * «Сегодня»: today's reading time (books + manga) large, books and manga lines under it, and the
 * week's minutes as seven bars Monday first (today's outlined). Opens the stats ([onOpen]).
 * Before the first load only the caption shows.
 */
@Composable
fun TodayCard(data: HomeData, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.outlinedCard().noTapAfterSlop().clickable(role = Role.Button, onClick = onOpen)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // The text gives way (ellipsis) before the week's bars do.
        Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Center) {
            Text(stringResource(R.string.today_caption), style = serif(10f, bold = true).copy(letterSpacing = 1.sp))
            if (data.loaded) {
                val books = data.bookStats
                val manga = if (data.mangaAvailable) data.mangaStats else null
                val total = (books?.secondsToday ?: 0) + (manga?.secondsToday ?: 0)
                Text(hoursMinutes(total.toLong()), style = serif(19f, bold = true), maxLines = 1, overflow = TextOverflow.Ellipsis)
                val bookSeconds = (books?.secondsToday ?: 0).toLong()
                val bookPages = (books?.pagesToday ?: 0).toLong()
                Text(
                    if (showsPages(bookPages, bookSeconds)) stringResource(R.string.today_books, hoursMinutes(bookSeconds), groupDigits(bookPages))
                    else stringResource(R.string.today_books_time, hoursMinutes(bookSeconds)),
                    style = serif(10f), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
                val mangaLine = when {
                    !data.mangaLoaded -> null
                    data.mangaFailed -> stringResource(R.string.today_manga_failed)
                    manga != null -> stringResource(R.string.today_manga, hoursMinutes(manga.secondsToday.toLong()))
                    data.mangaInstalled -> stringResource(R.string.today_manga_no_access)
                    else -> stringResource(R.string.today_manga_missing)
                }
                if (mangaLine != null) {
                    Text(mangaLine, style = serif(10f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        WeekBars(data, Modifier.width(WEEK_W).fillMaxHeight())
    }
}

@Composable
private fun WeekBars(data: HomeData, modifier: Modifier) {
    val labels = stringArrayResource(R.array.weekdays_short)
    val days = data.week.ifEmpty {
        val monday = data.today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        (0L..6L).map { monday.plusDays(it) to 0 }
    }
    val max = days.maxOf { it.second }.coerceAtLeast(1)
    Row(modifier, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
        days.forEachIndexed { i, (day, minutes) ->
            val today = day == data.today
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val h = if (minutes <= 0) 3.dp else (BAR_MAX * (minutes.toFloat() / max)).coerceAtLeast(5.dp)
                Box(
                    Modifier.width(BAR_W).height(h)
                        .background(if (today || minutes <= 0) Color.White else Color.Black)
                        .border(1.5.dp, Color.Black),
                )
                Text(labels.getOrElse(i) { "" }, style = serif(8f, bold = today), maxLines = 1, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }
}
