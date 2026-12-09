package app.nekoshelf.launcher.ui.home

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nekoshelf.launcher.domain.roundLeft
import androidx.compose.ui.platform.LocalContext
import android.content.res.Resources
import app.nekoshelf.launcher.R
import app.nekoshelf.launcher.ui.theme.Literata

/** Shared look of the home screen: outlined rounded cards and bold serif, as on the stock home. */
internal val CardShape = RoundedCornerShape(12.dp)
internal val CardBorder = 2.dp
internal val ScreenPadding = 12.dp
internal val Grey = Color(0xFF555555)

/** A card in the hand-drawn ink frame (see [inkFrame]). */
internal fun Modifier.outlinedCard(): Modifier = inkFrame(FrameKind.CARD)

/** The plain code-drawn card, for small things repeated many times (the all-apps grid cells). */
internal fun Modifier.plainCard(shape: RoundedCornerShape = CardShape): Modifier =
    this.clip(shape).background(Color.White).border(CardBorder, Color.Black, shape)

internal fun serif(sizeSp: Float, bold: Boolean = false, color: Color = Color.Black): TextStyle = TextStyle(
    fontFamily = Literata,
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    fontSize = sizeSp.sp,
    lineHeight = (sizeSp * 1.18f).sp,
    color = color,
)

/**
 * The empty-state text where «Манга» data would be: not installed, or installed but the BRIDGE
 * permission is not granted (ruling R14).
 */
@StringRes
internal fun mangaUnavailableText(installed: Boolean): Int =
    if (installed) R.string.manga_no_access else R.string.empty_manga

/** "3 140": digit groups separated by a narrow no-break space. */
internal fun groupDigits(n: Long): String {
    val s = n.toString()
    val neg = s.startsWith("-")
    val digits = if (neg) s.drop(1) else s
    val out = StringBuilder()
    digits.forEachIndexed { i, c ->
        if (i > 0 && (digits.length - i) % 3 == 0) out.append(' ')
        out.append(c)
    }
    return (if (neg) "-" else "") + out
}

/**
 * Whether a stats line shows its page count. Time logged without pages (manga history imported
 * from Komikku records only time) shows the time alone instead of a misleading "0 стр.".
 */
internal fun showsPages(pages: Long, seconds: Long): Boolean = pages > 0 || seconds == 0L

/** "42 мин" under an hour, otherwise whole hours "52 ч". */
@Composable
internal fun durationText(seconds: Long): String =
    if (seconds < 3600) stringResource(R.string.minutes, (seconds / 60).toInt())
    else stringResource(R.string.hours, (seconds / 3600).toInt())

/** «1 ч 12 мин», «10 мин», «1 ч»: whole minutes, hours shown once there is one. */
internal fun hoursMinutes(seconds: Long, res: Resources): String {
    val m = seconds.coerceAtLeast(0) / 60
    return hm(m / 60, m % 60, res)
}

@Composable
internal fun hoursMinutes(seconds: Long): String = hoursMinutes(seconds, LocalContext.current.resources)

/** «~2 ч 40 мин»: the time left of a book, rounded ([roundLeft]). */
internal fun formatLeft(seconds: Long, res: Resources): String {
    val (h, m) = roundLeft(seconds)
    return res.getString(R.string.time_about, hm(h, m, res))
}

@Composable
internal fun formatLeft(seconds: Long): String = formatLeft(seconds, LocalContext.current.resources)

private fun hm(h: Long, m: Long, res: Resources): String = when {
    h == 0L -> res.getString(R.string.time_m, m)
    m == 0L -> res.getString(R.string.time_h, h)
    else -> res.getString(R.string.time_hm, h, m)
}

/** Thin outlined progress bar, filled black up to [fraction]. */
@Composable
internal fun ProgressBar(fraction: Float, modifier: Modifier = Modifier, height: Dp = 6.dp) {
    val shape = RoundedCornerShape(height / 2)
    Box(modifier.fillMaxWidth().height(height).clip(shape).background(Color.White).border(1.dp, Color.Black, shape)) {
        val f = fraction.coerceIn(0f, 1f)
        if (f > 0f) Box(Modifier.fillMaxWidth(f).fillMaxHeight().background(Color.Black))
    }
}

/** [withPages] ("… N стр. · T") or [timeOnly] ("… T"), see [showsPages]. */
@Composable
internal fun statsLine(@StringRes withPages: Int, @StringRes timeOnly: Int, pages: Long, seconds: Long): String =
    if (showsPages(pages, seconds)) stringResource(withPages, groupDigits(pages), durationText(seconds))
    else stringResource(timeOnly, durationText(seconds))
