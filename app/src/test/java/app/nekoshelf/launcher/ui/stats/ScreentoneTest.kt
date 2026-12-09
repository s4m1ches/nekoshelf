package app.nekoshelf.launcher.ui.stats

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test

class ScreentoneTest {
    @Test fun levelsGetDarkerDotByDot() {
        assertEquals(Tone(Color.White, null, 0f), heatTone(0))
        assertEquals(Tone(Color.White, Color.Black, 0.6f), heatTone(1))
        assertEquals(Tone(Color.White, Color.Black, 0.9f), heatTone(2))
        assertEquals(Tone(Color.Black, Color.White, 0.6f), heatTone(3))
        assertEquals(Tone(Color.Black, null, 0f), heatTone(4))
    }

    @Test fun outOfRangeLevelsClamp() {
        assertEquals(heatTone(0), heatTone(-1))
        assertEquals(heatTone(4), heatTone(9))
    }

    @Test fun mangaIsTheMidTone() {
        assertEquals(heatTone(2), MangaTone)
    }
}
