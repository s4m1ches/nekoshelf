package app.nekoshelf.launcher.ui.stats

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ScreentoneTest {
    /** Share of a dot cell in ink: dots of ink on white paper, or white dots on black paper. */
    private fun darkness(t: Tone): Float {
        val dot = (Math.PI * t.radiusDp * t.radiusDp / (TONE_PITCH.value * TONE_PITCH.value)).toFloat()
        val inkPaper = if (t.paper == Color.Black) 1f else 0f
        return if (t.ink == null) inkPaper else if (inkPaper == 1f) 1f - dot else dot
    }

    @Test fun levelsGoFromWhiteToBlack() {
        assertEquals(0f, darkness(heatTone(0)))
        assertEquals(1f, darkness(heatTone(4)))
    }

    @Test fun everyLevelIsDarkerThanTheOneBefore() {
        val d = (0..4).map { darkness(heatTone(it)) }
        assertEquals(d.sorted(), d)
        assertEquals(5, d.toSet().size)
    }

    @Test fun outOfRangeLevelsClamp() {
        assertEquals(heatTone(0), heatTone(-1))
        assertEquals(heatTone(4), heatTone(9))
    }

    @Test fun mangaIsTheMidTone() {
        assertEquals(heatTone(2), MangaTone)
    }
}
