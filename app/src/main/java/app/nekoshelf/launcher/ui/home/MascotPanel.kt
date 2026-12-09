package app.nekoshelf.launcher.ui.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.nekoshelf.launcher.R
import app.nekoshelf.launcher.domain.Mood
import app.nekoshelf.launcher.domain.formatLeft
import app.nekoshelf.launcher.ui.stats.russianPlural

private val BubbleShape = RoundedCornerShape(18.dp)
private val BUBBLE_BORDER = 2.5.dp

@DrawableRes
fun moodPicture(m: Mood): Int = when (m) {
    Mood.NORMAL -> R.drawable.mascot_normal
    Mood.STREAK -> R.drawable.mascot_streak
    Mood.NIGHT -> R.drawable.mascot_night
    Mood.BATTERY -> R.drawable.mascot_battery
    Mood.FINISHED -> R.drawable.mascot_finished
    Mood.MISSING -> R.drawable.mascot_missing
}

/** The mascot's line for [m]; [streak] fills «N дней подряд!». */
@Composable
fun moodLine(m: Mood, streak: Int): String = when (m) {
    Mood.NORMAL -> stringResource(R.string.mood_normal)
    Mood.STREAK -> stringResource(russianPlural(streak, R.string.mood_streak_one, R.string.mood_streak_few, R.string.mood_streak_many), streak)
    Mood.NIGHT -> stringResource(R.string.mood_night)
    Mood.BATTERY -> stringResource(R.string.mood_battery)
    Mood.FINISHED -> stringResource(R.string.mood_finished)
    Mood.MISSING -> stringResource(R.string.mood_missing)
}

/** A speech bubble with [title] and an optional [subtitle], its tail pointing down at [tailX]. */
@Composable
fun SpeechBubble(title: String, subtitle: String?, tailX: Dp, modifier: Modifier = Modifier, titleSize: Float = 14f) {
    Column(modifier) {
        Column(
            Modifier.fillMaxWidth().clip(BubbleShape).background(Color.White).border(BUBBLE_BORDER, Color.Black, BubbleShape)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(title, style = serif(titleSize, bold = true), maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (subtitle != null) Text(subtitle, style = serif(11f), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        Canvas(Modifier.offset(x = tailX, y = -BUBBLE_BORDER).size(20.dp, 14.dp)) {
            val path = Path().apply {
                moveTo(0f, 0f); lineTo(size.width * 0.55f, size.height); lineTo(size.width, 0f)
            }
            drawPath(path, Color.White)
            drawPath(path, Color.Black, style = Stroke(width = BUBBLE_BORDER.toPx(), join = StrokeJoin.Round))
            // Open the tail into the bubble: cover the bubble's border between the tail's sides.
            drawRect(Color.White, Offset(BUBBLE_BORDER.toPx(), 0f), androidx.compose.ui.geometry.Size(size.width - 2 * BUBBLE_BORDER.toPx(), BUBBLE_BORDER.toPx()))
        }
    }
}

/**
 * The mascot in the pose for [mood], standing on a line, with her bubble above. The subtitle is
 * the backup failure when [backupFailing], else the time left of the book for the normal mood,
 * the charge for the battery mood. Tap: [onTap] (the stats); long press: [onLongPress] (about).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MascotPanel(
    mood: Mood,
    streak: Int,
    secondsLeft: Long?,
    batteryPercent: Int?,
    backupFailing: Boolean,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val line = moodLine(mood, streak)
    val subtitle = when {
        backupFailing -> stringResource(R.string.mood_backup_failing)
        mood == Mood.NORMAL && secondsLeft != null -> stringResource(R.string.mood_time_left, formatLeft(secondsLeft))
        mood == Mood.BATTERY && batteryPercent != null -> stringResource(R.string.mood_charge, batteryPercent)
        else -> null
    }
    Box(
        modifier.combinedClickable(
            onClick = onTap,
            onLongClickLabel = stringResource(R.string.about_title),
            onLongClick = onLongPress,
        ),
    ) {
        Image(
            painterResource(moodPicture(mood)), contentDescription = line,
            contentScale = ContentScale.Fit,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp).height(200.dp),
        )
        Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp).fillMaxWidth().height(2.dp).background(Color.Black))
        SpeechBubble(line, subtitle, tailX = 108.dp, modifier = Modifier.fillMaxWidth())
    }
}
