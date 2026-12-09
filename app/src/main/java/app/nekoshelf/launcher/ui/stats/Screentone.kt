package app.nekoshelf.launcher.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * A manga screentone: [paper] covered with round [ink] dots of radius [radiusDp] on a square
 * grid ([TONE_PITCH] apart). No [ink]: plain [paper]. Drawn at the screen's own resolution, so
 * the e-ink panel shows real dots instead of a grey that downscaling would turn into moiré.
 */
data class Tone(val paper: Color, val ink: Color?, val radiusDp: Float)

/** Dot spacing of every tone. */
val TONE_PITCH: Dp = 3.dp

/** The five heatmap levels, lightest (no reading) to darkest (the year's longest day). */
fun heatTone(level: Int): Tone = when (level.coerceIn(0, 4)) {
    0 -> Tone(Color.White, null, 0f)
    1 -> Tone(Color.White, Color.Black, 0.6f)
    2 -> Tone(Color.White, Color.Black, 0.9f)
    3 -> Tone(Color.Black, Color.White, 0.6f)
    else -> Tone(Color.Black, null, 0f)
}

/** Manga's part of the stacked bars. */
val MangaTone: Tone = heatTone(2)

/** Fills the rectangle [topLeft]–[size] with [tone]; dots are aligned to the canvas, not the rectangle. */
fun DrawScope.screentone(tone: Tone, topLeft: Offset, size: Size) {
    drawRect(tone.paper, topLeft, size)
    val ink = tone.ink ?: return
    val pitch = TONE_PITCH.toPx()
    val r = tone.radiusDp.dp.toPx()
    clipRect(topLeft.x, topLeft.y, topLeft.x + size.width, topLeft.y + size.height) {
        var y = (kotlin.math.floor(topLeft.y / pitch) * pitch) + pitch / 2
        while (y < topLeft.y + size.height + r) {
            var x = (kotlin.math.floor(topLeft.x / pitch) * pitch) + pitch / 2
            while (x < topLeft.x + size.width + r) {
                drawCircle(ink, r, Offset(x, y))
                x += pitch
            }
            y += pitch
        }
    }
}

/** A [size] square swatch of [tone] with a thin outline (legends). */
@Composable
fun ToneSwatch(tone: Tone, size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size).border(1.dp, Color(0xFF969696))) { screentone(tone, Offset.Zero, this.size) }
}
